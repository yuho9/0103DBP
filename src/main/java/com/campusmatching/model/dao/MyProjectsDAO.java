
package com.campusmatching.model.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.campusmatching.model.domain.ProjectSummary;
import com.campusmatching.model.domain.ProjectStatus;
import com.campusmatching.model.service.ConnectionManager;

/** ProjectCountDAO의 구분 조건과 동일하게 실제 프로젝트 목록을 조회. */
public class MyProjectsDAO {

    private final ConnectionManager connectionManager = new ConnectionManager();

    private static final String COLUMNS =
            "SELECT P.PROJECT_ID, P.TITLE, P.DESCRIPTION, P.STATUS, P.START_DATE, P.END_DATE, P.OWNER_ID, "
          + "CASE WHEN TRUNC(P.RECRUITMENT_START) > TRUNC(SYSDATE) THEN '모집예정' "
          + "WHEN TRUNC(P.RECRUITMENT_END) < TRUNC(SYSDATE) THEN '모집마감' ELSE '모집중' END AS RECRUITMENT_LABEL, "
          + "NVL((SELECT TRUNC(100 * COUNT(CASE WHEN M.STATUS = 'C' THEN 1 END) "
          + "/ NULLIF(COUNT(*), 0)) FROM MISSION M WHERE M.PROJECT_ID = P.PROJECT_ID), 0) AS PROGRESS "
          + "FROM PROJECT P ";

    public List<ProjectSummary> findByTab(long userId, String tab) throws SQLException {

        String sql;

        if ("joined".equals(tab)) {

            sql = COLUMNS
                + "WHERE P.STATUS = 'I' AND (P.OWNER_ID = ? "
                + "OR EXISTS (SELECT 1 FROM PROJECT_MEMBER PM "
                + "WHERE PM.PROJECT_ID = P.PROJECT_ID AND PM.USER_ID = ? "
                + "AND PM.STATUS = 'A')) ORDER BY P.PROJECT_ID DESC";

        } else if ("completed".equals(tab)) {

            sql = COLUMNS
                + "WHERE P.STATUS IN ('C', 'F') "
                + "AND (P.OWNER_ID = ? OR EXISTS (SELECT 1 FROM PROJECT_MEMBER PM "
                + "WHERE PM.PROJECT_ID = P.PROJECT_ID AND PM.USER_ID = ? "
                + "AND PM.STATUS = 'A')) ORDER BY P.PROJECT_ID DESC";

        } else if ("created".equals(tab)) {

            sql = COLUMNS + "WHERE P.OWNER_ID = ? ORDER BY P.PROJECT_ID DESC";

        } else {
            throw new IllegalArgumentException("잘못된 프로젝트 분류입니다.");
        }

        List<ProjectSummary> result = new ArrayList<>();

        try (Connection conn = connectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, userId);

            if (!"created".equals(tab)) {
                ps.setLong(2, userId);
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    result.add(new ProjectSummary(
                        rs.getLong("PROJECT_ID"),
                        rs.getString("TITLE"),
                        rs.getString("DESCRIPTION"),
                        ProjectStatus.fromCode(rs.getString("STATUS")).name(),
                        dateText(rs.getDate("START_DATE")),
                        dateText(rs.getDate("END_DATE")),
                        rs.getLong("OWNER_ID") == userId,
                        rs.getInt("PROGRESS"),
                        rs.getString("RECRUITMENT_LABEL")
                    ));
                }
            }
        }

        return result;
    }

    // 프로젝트 상태를 바꾸거나 삭제할 때에는 로그인한 소유자만 허용한다.
    public boolean changeProject(long userId, long projectId, String action)
            throws SQLException {

        try (Connection conn = connectionManager.getConnection()) {

            conn.setAutoCommit(false);

            try {

                ProjectStatus status;

                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT STATUS FROM PROJECT WHERE PROJECT_ID = ? AND OWNER_ID = ? FOR UPDATE")) {

                    ps.setLong(1, projectId);
                    ps.setLong(2, userId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            conn.rollback();
                            return false;
                        }

                        status = ProjectStatus.fromCode(rs.getString(1));
                    }
                }

                boolean success;

                if ("delete".equals(action)) {

                    success = status == ProjectStatus.RECRUITING
                            && deleteUnused(conn, userId, projectId);

                } else if ("start".equals(action) || "fail".equals(action)) {

                    // 모집 결과를 확정하기 전에 대기 중인 지원/제안을 먼저 처리한다.
                    success = status == ProjectStatus.RECRUITING
                            && !hasRows(conn,
                                    "SELECT COUNT(*) FROM APPLICATION WHERE PROJECT_ID = ? AND STATUS IN ('P', 'V')",
                                    projectId)
                            && !hasRows(conn,
                                    "SELECT COUNT(*) FROM PROPOSAL WHERE PROJECT_ID = ? AND STATUS = 'P'",
                                    projectId);

                    if (success && "fail".equals(action)) {

                        success = !hasRows(conn,
                                "SELECT COUNT(*) FROM PROJECT_MEMBER WHERE PROJECT_ID = ? AND USER_ID <> ? AND STATUS = 'A'",
                                projectId, userId);
                    }

                    if (success && "start".equals(action)) {

                        // 기존 생성 DAO는 팀장 행을 만들지 않으므로 필요할 때 등록한다.
                        if (hasRows(conn,
                                "SELECT COUNT(*) FROM PROJECT_MEMBER WHERE PROJECT_ID = ? AND USER_ID = ?",
                                projectId, userId)) {

                            success = hasRows(conn,
                                    "SELECT COUNT(*) FROM PROJECT_MEMBER WHERE PROJECT_ID = ? AND USER_ID = ? AND MEMBER_ROLE = 'LEADER' AND STATUS = 'A'",
                                    projectId, userId);

                        } else {

                            success = execute(conn,
                                    "INSERT INTO PROJECT_MEMBER (PROJECT_ID, USER_ID, MEMBER_ROLE, JOINED_AT, STATUS) VALUES (?, ?, 'LEADER', SYSDATE, 'A')",
                                    projectId, userId) == 1;
                        }
                    }

                    if (success) {

                        success = updateStatus(
                                conn,
                                projectId,
                                userId,
                                status,
                                "start".equals(action)
                                        ? ProjectStatus.IN_PROGRESS
                                        : ProjectStatus.FAILED
                        );
                    }

                } else if ("complete".equals(action)) {

                    success = status == ProjectStatus.IN_PROGRESS
                            && updateStatus(
                                    conn,
                                    projectId,
                                    userId,
                                    status,
                                    ProjectStatus.COMPLETED
                            );

                } else {
                    success = false;
                }

                if (success) {
                    conn.commit();
                } else {
                    conn.rollback();
                }

                return success;

            } catch (SQLException | RuntimeException e) {

                conn.rollback();
                throw e;
            }
        }
    }

    private boolean updateStatus(Connection conn,
                                 long projectId,
                                 long userId,
                                 ProjectStatus oldStatus,
                                 ProjectStatus newStatus)
            throws SQLException {

        return execute(conn,
                "UPDATE PROJECT SET STATUS = ? WHERE PROJECT_ID = ? AND OWNER_ID = ? AND STATUS = ?",
                newStatus.getCode(),
                projectId,
                userId,
                oldStatus.getCode()) == 1;
    }

    private boolean deleteUnused(Connection conn,
                                 long userId,
                                 long projectId)
            throws SQLException {

        // 지원, 제안, 미션, 일정, 다른 팀원의 기록을 임의로 삭제하지 않는다.
        for (String table : new String[]{"APPLICATION", "PROPOSAL", "MISSION", "SCHEDULE"}) {

            if (hasRows(conn,
                    "SELECT COUNT(*) FROM " + table + " WHERE PROJECT_ID = ?",
                    projectId)) {

                return false;
            }
        }

        if (hasRows(conn,
                "SELECT COUNT(*) FROM PROJECT_MEMBER WHERE PROJECT_ID = ? AND (USER_ID <> ? OR MEMBER_ROLE <> 'LEADER' OR STATUS <> 'A')",
                projectId, userId)) {

            return false;
        }

        for (String table : new String[]{"TODO", "AVAILABILITY"}) {

            if (hasRows(conn,
                    "SELECT COUNT(*) FROM " + table
                    + " T JOIN PROJECT_MEMBER PM ON T.PROJECT_MEMBER_ID = PM.PROJECT_MEMBER_ID WHERE PM.PROJECT_ID = ?",
                    projectId)) {

                return false;
            }
        }

        // 연결 정보만 지운다. CATEGORY, TAG 원본 및 USER_INFO는 유지한다.
        for (String table : new String[]{"PROJECT_CATEGORY", "PROJECT_TAG", "PROJECT_SCRAP", "PROJECT_MEMBER"}) {

            execute(conn,
                    "DELETE FROM " + table + " WHERE PROJECT_ID = ?",
                    projectId);
        }

        return execute(conn,
                "DELETE FROM PROJECT WHERE PROJECT_ID = ? AND OWNER_ID = ? AND STATUS = 'R'",
                projectId, userId) == 1;
    }

    private boolean hasRows(Connection conn, String sql, Object... values)
            throws SQLException {

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            for (int i = 0; i < values.length; i++) {
                ps.setObject(i + 1, values[i]);
            }

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private int execute(Connection conn, String sql, Object... values)
            throws SQLException {

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            for (int i = 0; i < values.length; i++) {
                ps.setObject(i + 1, values[i]);
            }

            return ps.executeUpdate();
        }
    }

    public void refreshExpiredProjects(long userId) throws SQLException {

        String lockSql = """
            SELECT PROJECT_ID
            FROM PROJECT
            WHERE OWNER_ID = ?
              AND STATUS = 'R'
              AND TRUNC(RECRUITMENT_END) < TRUNC(SYSDATE)
            FOR UPDATE
            """;

        String updateSql = """
            UPDATE PROJECT P
            SET STATUS = 'F'
            WHERE P.OWNER_ID = ?
              AND P.STATUS = 'R'
              AND TRUNC(P.RECRUITMENT_END) < TRUNC(SYSDATE)
              AND P.MAX_MEMBERS > (
                  SELECT 1 + COUNT(DISTINCT PM.USER_ID)
                  FROM PROJECT_MEMBER PM
                  WHERE PM.PROJECT_ID = P.PROJECT_ID
                    AND PM.USER_ID <> P.OWNER_ID
                    AND PM.STATUS = 'A'
              )
            """;

        // 종료일이 지난 진행 중 프로젝트는 완료 상태로 변경한다.
        // 로그인한 회원이 소유하거나 활동 중인 프로젝트만 처리한다.
        String completeSql = """
            UPDATE PROJECT P
            SET STATUS = 'C'
            WHERE P.STATUS = 'I'
              AND TRUNC(P.END_DATE) < TRUNC(SYSDATE)
              AND (P.OWNER_ID = ?
                   OR EXISTS (
                       SELECT 1
                       FROM PROJECT_MEMBER PM
                       WHERE PM.PROJECT_ID = P.PROJECT_ID
                         AND PM.USER_ID = ?
                         AND PM.STATUS = 'A'
                   ))
            """;

        try (Connection conn = connectionManager.getConnection()) {

            conn.setAutoCommit(false);

            try {

                try (PreparedStatement ps = conn.prepareStatement(lockSql)) {

                    ps.setLong(1, userId);

                    try (ResultSet rs = ps.executeQuery()) {

                        while (rs.next()) {
                            // 모집이 만료된 프로젝트의 행을 잠근다.
                        }
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(updateSql)) {

                    ps.setLong(1, userId);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(completeSql)) {

                    ps.setLong(1, userId);
                    ps.setLong(2, userId);
                    ps.executeUpdate();
                }

                conn.commit();

            } catch (SQLException | RuntimeException e) {

                conn.rollback();
                throw e;
            }
        }
    }

    private String dateText(Date date) {
        return date == null ? "미정" : date.toLocalDate().toString();
    }
}
