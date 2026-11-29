
package com.campusmatching.model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import com.campusmatching.model.service.ConnectionManager;

public class MyPageCountsDAO {

    private final ConnectionManager connectionManager = new ConnectionManager();

    public Map<String, Long> getProjectCounts(long userId)
            throws SQLException {

        Map<String, Long> counts = new HashMap<>();

        String createdSql = """
                SELECT COUNT(*)
                FROM PROJECT
                WHERE OWNER_ID = ?
                """;

        String participatingSql = """
                SELECT COUNT(DISTINCT pm.PROJECT_ID)
                FROM PROJECT_MEMBER pm
                JOIN PROJECT p ON p.PROJECT_ID = pm.PROJECT_ID
                WHERE pm.USER_ID = ?
                  AND pm.STATUS = 'ACTIVE'
                  AND p.STATUS <> 'COMPLETED'
                """;

        String completedSql = """
                SELECT COUNT(DISTINCT p.PROJECT_ID)
                FROM PROJECT p
                LEFT JOIN PROJECT_MEMBER pm
                    ON pm.PROJECT_ID = p.PROJECT_ID
                    AND pm.USER_ID = ?
                WHERE p.STATUS = 'COMPLETED'
                  AND (p.OWNER_ID = ? OR pm.USER_ID IS NOT NULL)
                """;

        try (Connection conn = connectionManager.getConnection()) {
            counts.put("created", count(conn, createdSql, userId));
            counts.put("participating", count(conn, participatingSql, userId));
            counts.put("completed", count(conn, completedSql, userId, userId));
        }

        return counts;
    }

    public Map<String, Long> getMatchingCounts(long userId)
            throws SQLException {

        Map<String, Long> counts = new HashMap<>();

        String applicantsSql = """
                SELECT COUNT(*)
                FROM APPLICATION a
                JOIN PROJECT p ON p.PROJECT_ID = a.PROJECT_ID
                WHERE p.OWNER_ID = ?
                """;

        String sentProposalsSql = """
                SELECT COUNT(*)
                FROM PROPOSAL
                WHERE SENDER_ID = ?
                """;

        String appliedProjectsSql = """
                SELECT COUNT(*)
                FROM APPLICATION
                WHERE APPLICANT_ID = ?
                """;

        String receivedProposalsSql = """
                SELECT COUNT(*)
                FROM PROPOSAL
                WHERE RECEIVER_ID = ?
                """;

        try (Connection conn = connectionManager.getConnection()) {
            counts.put("applicants", count(conn, applicantsSql, userId));
            counts.put("sentProposals", count(conn, sentProposalsSql, userId));
            counts.put("appliedProjects", count(conn, appliedProjectsSql, userId));
            counts.put("receivedProposals", count(conn, receivedProposalsSql, userId));
        }

        return counts;
    }

    private long count(Connection conn, String sql, long... parameters)
            throws SQLException {

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

            for (int i = 0; i < parameters.length; i++) {
                pstmt.setLong(i + 1, parameters[i]);
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0L;
            }
        }
    }
}
