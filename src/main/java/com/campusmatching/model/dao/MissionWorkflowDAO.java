package com.campusmatching.model.dao;

import java.sql.ResultSet;
import java.sql.SQLException;

public class MissionWorkflowDAO {
    public boolean assign(long projectId, long missionId, long targetMemberId) throws SQLException {
        return transaction(jdbc -> {
            String status = lockMission(jdbc, projectId, missionId);
            if (status == null || "C".equals(status) || "P".equals(status)) return false;
            if (!isActiveMember(jdbc, projectId, targetMemberId)) return false;
            if (existsAssignment(jdbc, missionId, targetMemberId)) return false;
            int inserted = update(jdbc, "INSERT INTO mission_assignment (mission_id, project_member_id, status) "
                    + "VALUES (?, ?, 'T')", missionId, targetMemberId);
            if (inserted != 1) return false;
            update(jdbc, "UPDATE mission SET status = 'I' "
                    + "WHERE mission_id = ? AND project_id = ? AND status = 'T'", missionId, projectId);
            return true;
        });
    }

    public boolean markDone(long projectId, long missionId, long myMemberId) throws SQLException {
        return transaction(jdbc -> {
            String status = lockMission(jdbc, projectId, missionId);
            if (status == null || "P".equals(status) || "C".equals(status)) return false;
            int count = update(jdbc, "UPDATE mission_assignment SET status = 'D', completed_at = SYSDATE "
                    + "WHERE mission_id = ? AND project_member_id = ? "
                    + "AND status IN ('T', 'I', 'R') "
                    + "AND EXISTS (SELECT 1 FROM project_member pm WHERE pm.project_member_id = ? "
                    + "AND pm.project_id = ? AND pm.status = 'A')",
                    missionId, myMemberId, myMemberId, projectId);
            if (count != 1) return false;
            int[] totals = assignmentCounts(jdbc, projectId, missionId);
            if (totals[0] > 0 && totals[0] == totals[1]) {
                if (update(jdbc, "UPDATE mission SET status = 'P', "
                        + "approved_at = NULL, approved_member_id = NULL "
                        + "WHERE mission_id = ? AND project_id = ? AND status IN ('T', 'I')",
                        missionId, projectId) != 1) return false;
            } else {
                update(jdbc, "UPDATE mission SET status = 'I' "
                        + "WHERE mission_id = ? AND project_id = ? AND status = 'T'", missionId, projectId);
            }
            return true;
        });
    }

    public boolean requestApproval(long projectId, long missionId, long requesterMemberId) throws SQLException {
        return transaction(jdbc -> {
            String status = lockMission(jdbc, projectId, missionId);
            if (!"I".equals(status)) return false;
            if (!existsAssignment(jdbc, missionId, requesterMemberId)
                    || !isActiveMember(jdbc, projectId, requesterMemberId)) return false;
            int[] totals = assignmentCounts(jdbc, projectId, missionId);
            if (totals[0] == 0 || totals[0] != totals[1]) return false;
            return update(jdbc, "UPDATE mission SET status = 'P', "
                    + "approved_at = NULL, approved_member_id = NULL "
                    + "WHERE mission_id = ? AND project_id = ? AND status = 'I'", missionId, projectId) == 1;
        });
    }

    public boolean approve(long projectId, long missionId, long leaderMemberId) throws SQLException {
        return transaction(jdbc -> {
            String status = lockMission(jdbc, projectId, missionId);
            if (!"P".equals(status) || !isActiveMember(jdbc, projectId, leaderMemberId)) return false;
            return update(jdbc, "UPDATE mission SET status = 'C', "
                    + "approved_member_id = ?, approved_at = SYSDATE "
                    + "WHERE mission_id = ? AND project_id = ? AND status = 'P'",
                    leaderMemberId, missionId, projectId) == 1;
        });
    }

    public boolean reject(long projectId, long missionId) throws SQLException {
        return transaction(jdbc -> {
            if (!"P".equals(lockMission(jdbc, projectId, missionId))) return false;
            update(jdbc, "UPDATE mission_assignment SET status = 'R', completed_at = NULL "
                    + "WHERE mission_id = ? AND status = 'D'", missionId);
            return update(jdbc, "UPDATE mission SET status = 'I', "
                    + "approved_member_id = NULL, approved_at = NULL "
                    + "WHERE mission_id = ? AND project_id = ? AND status = 'P'", missionId, projectId) == 1;
        });
    }

    private String lockMission(JDBCUtil jdbc, long projectId, long missionId) throws SQLException {
        jdbc.setSqlAndParameters("SELECT status FROM mission WHERE mission_id = ? AND project_id = ? FOR UPDATE",
                new Object[]{missionId, projectId});
        ResultSet rs = jdbc.executeQuery();
        return rs.next() ? rs.getString(1) : null;
    }

    private boolean isActiveMember(JDBCUtil jdbc, long projectId, long memberId) throws SQLException {
        jdbc.setSqlAndParameters("SELECT COUNT(*) FROM project_member WHERE project_member_id = ? "
                + "AND project_id = ? AND status = 'A'", new Object[]{memberId, projectId});
        ResultSet rs = jdbc.executeQuery();
        return rs.next() && rs.getInt(1) > 0;
    }

    private boolean existsAssignment(JDBCUtil jdbc, long missionId, long memberId) throws SQLException {
        jdbc.setSqlAndParameters("SELECT COUNT(*) FROM mission_assignment WHERE mission_id = ? AND project_member_id = ?",
                new Object[]{missionId, memberId});
        ResultSet rs = jdbc.executeQuery();
        return rs.next() && rs.getInt(1) > 0;
    }

    private int[] assignmentCounts(JDBCUtil jdbc, long projectId, long missionId) throws SQLException {
        jdbc.setSqlAndParameters("SELECT COUNT(*), NVL(SUM(CASE WHEN ma.status = 'D' THEN 1 ELSE 0 END), 0) "
                + "FROM mission_assignment ma JOIN project_member pm "
                + "ON ma.project_member_id = pm.project_member_id "
                + "WHERE ma.mission_id = ? AND pm.project_id = ? AND pm.status = 'A'",
                new Object[]{missionId, projectId});
        ResultSet rs = jdbc.executeQuery();
        return rs.next() ? new int[]{rs.getInt(1), rs.getInt(2)} : new int[]{0, 0};
    }

    private int update(JDBCUtil jdbc, String sql, Object... args) throws SQLException {
        jdbc.setSqlAndParameters(sql, args);
        return jdbc.executeUpdate();
    }

    private interface Work { boolean run(JDBCUtil jdbc) throws SQLException; }

    private boolean transaction(Work work) throws SQLException {
        JDBCUtil jdbc = new JDBCUtil();
        try {
            boolean result = work.run(jdbc);
            if (result) jdbc.commit(); else jdbc.rollback();
            return result;
        } catch (SQLException | RuntimeException e) {
            try { jdbc.rollback(); } catch (SQLException rb) { e.addSuppressed(rb); }
            throw e;
        } finally { jdbc.close(); }
    }
}
