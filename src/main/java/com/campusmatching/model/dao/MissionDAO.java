package com.campusmatching.model.dao;

import java.sql.Date;
import java.sql.Connection;
import java.sql.PreparedStatement;
import com.campusmatching.model.service.ConnectionManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import com.campusmatching.model.domain.Mission;

/** 프로젝트 공통 미션: 상태 전이는 DB의 CHECK 제약조건 확인 후 구현. */
public class MissionDAO {
    public List<Mission> findByProjectId(long projectId) throws SQLException {
        String sql = "SELECT mission_id, project_id, title, description, due_date, status, "
                   + "approved_at, approved_member_id FROM mission "
                   + "WHERE project_id = ? ORDER BY due_date ASC NULLS LAST, mission_id DESC";
        JDBCUtil jdbc = new JDBCUtil();
        try {
            jdbc.setSqlAndParameters(sql, new Object[]{projectId});
            ResultSet rs = jdbc.executeQuery();
            List<Mission> out = new ArrayList<>();
            while (rs.next()) {
                Date due = rs.getDate("due_date");
                long rawApprover = rs.getLong("approved_member_id");
                Long approver = rs.wasNull() ? null : rawApprover;
                out.add(new Mission(rs.getLong("mission_id"), rs.getLong("project_id"),
                        rs.getString("title"), rs.getString("description"),
                        due == null ? null : due.toLocalDate(), rs.getString("status"),
                        rs.getTimestamp("approved_at") == null ? null : rs.getTimestamp("approved_at").toLocalDateTime(),
                        approver));
            }
            return out;
        } finally { jdbc.close(); }
    }

    public int create(long projectId, String title, String description, LocalDate dueDate) throws SQLException {
        validate(title);
        // status는 테이블 DEFAULT 'T' 사용
        return dml("INSERT INTO mission (project_id, title, description, due_date) VALUES (?, ?, ?, ?)",
                new Object[]{projectId, title.trim(), description, asDate(dueDate)});
    }

    public int update(long projectId, long missionId, String title, String description, LocalDate dueDate) throws SQLException {
        validate(title);
        // 승인 완료 전에는 배정 여부 및 마감일 경과와 관계없이 수정 허용.
        // 현재 편집 폼에 설명 필드가 없으므로 기존 설명을 덮어쓰지 않는다.
        return dml("UPDATE mission SET title = ?, due_date = ? "
                + "WHERE mission_id = ? AND project_id = ? AND status IN ('T', 'I', 'P')",
                new Object[]{title.trim(), asDate(dueDate), missionId, projectId});
    }

    public int delete(long projectId, long missionId) throws SQLException {
        // 이미 배정된 미션도 삭제할 수 있도록, 관련 행을 동일 트랜잭션으로 정리한다.
        // TODO는 개인 작성 기록이므로 삭제하지 않고 미션 연결만 해제한다.
        ConnectionManager manager = new ConnectionManager();
        try (Connection con = manager.getConnection()) {
            con.setAutoCommit(false);
            try {
                String status;
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT status FROM mission WHERE mission_id = ? AND project_id = ? FOR UPDATE")) {
                    ps.setLong(1, missionId);
                    ps.setLong(2, projectId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) { con.rollback(); return 0; }
                        status = rs.getString(1);
                    }
                }
                if ("C".equals(status)) { con.rollback(); return 0; }
                if (!("T".equals(status) || "I".equals(status) || "P".equals(status))) {
                    con.rollback(); return 0;
                }
                // TODO FK가 MISSION을 참조: 기존 개인 TODO는 보존하고 연결만 끊는다.
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE todo SET mission_id = NULL WHERE mission_id = ?")) {
                    ps.setLong(1, missionId);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = con.prepareStatement(
                        "DELETE FROM mission_assignment WHERE mission_id = ?")) {
                    ps.setLong(1, missionId);
                    ps.executeUpdate();
                }
                int affected;
                try (PreparedStatement ps = con.prepareStatement(
                        "DELETE FROM mission WHERE mission_id = ? AND project_id = ? AND status <> 'C'")) {
                    ps.setLong(1, missionId);
                    ps.setLong(2, projectId);
                    affected = ps.executeUpdate();
                }
                if (affected != 1) { con.rollback(); return 0; }
                con.commit();
                return affected;
            } catch (SQLException | RuntimeException e) {
                try { con.rollback(); } catch (SQLException rollback) { e.addSuppressed(rollback); }
                throw e;
            }
        }
    }

    private void validate(String title) {
        if (title == null || title.isBlank() || title.length() > 200)
            throw new IllegalArgumentException("미션 제목은 1~200자여야 합니다.");
    }
    private Date asDate(LocalDate d) { return d == null ? null : Date.valueOf(d); }

    private int dml(String sql, Object[] params) throws SQLException {
        JDBCUtil jdbc = new JDBCUtil();
        try {
            jdbc.setSqlAndParameters(sql, params);
            int result = jdbc.executeUpdate();
            jdbc.commit();
            return result;
        } catch (SQLException e) {
            try { jdbc.rollback(); } catch (SQLException rollback) { e.addSuppressed(rollback); }
            throw e;
        } finally { jdbc.close(); }
    }
}
