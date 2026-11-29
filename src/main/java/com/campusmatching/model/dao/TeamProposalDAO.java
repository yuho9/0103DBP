
package com.campusmatching.model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.campusmatching.model.service.ConnectionManager;

public class TeamProposalDAO {

    private final ConnectionManager connectionManager = new ConnectionManager();

    public static class ProjectOption {

        private final long id;
        private final String title;

        public ProjectOption(long id, String title) {
            this.id = id;
            this.title = title;
        }

        public long getId() {
            return id;
        }

        public String getTitle() {
            return title;
        }
    }

    public List<ProjectOption> findMyProjects(long ownerId) throws SQLException {

        String sql = "SELECT PROJECT_ID, TITLE FROM PROJECT "
                + "WHERE OWNER_ID = ? AND STATUS = 'RECRUITING' "
                + "ORDER BY PROJECT_ID DESC";

        List<ProjectOption> projects = new ArrayList<>();

        try (Connection conn = connectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, ownerId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    projects.add(new ProjectOption(
                            rs.getLong("PROJECT_ID"),
                            rs.getString("TITLE")
                    ));
                }
            }
        }

        return projects;
    }

    public void submit(long senderId, long projectId,
                       long portfolioId, String message) throws SQLException {

        if (message == null || message.isBlank() || message.length() > 2000) {
            throw new IllegalArgumentException("제안 메시지는 1~2000자로 입력해주세요.");
        }

        try (Connection conn = connectionManager.getConnection()) {

            boolean originalAutoCommit = conn.getAutoCommit();

            try {
                conn.setAutoCommit(false);

                checkProject(conn, projectId, senderId);

                long receiverId = findReceiver(conn, portfolioId);

                if (receiverId == senderId) {
                    throw new IllegalArgumentException("본인에게는 팀원 제안을 보낼 수 없습니다.");
                }

                checkMembership(conn, projectId, receiverId);

                checkExistingProposal(conn, projectId, receiverId);

                insertProposal(conn, projectId, senderId,
                        receiverId, message.trim());

                conn.commit();

            } catch (SQLException | RuntimeException e) {

                try {
                    conn.rollback();
                } catch (SQLException rollbackException) {
                    e.addSuppressed(rollbackException);
                }

                throw e;

            } finally {
                conn.setAutoCommit(originalAutoCommit);
            }
        }
    }

    private void checkProject(Connection conn, long projectId,
                              long senderId) throws SQLException {

        String sql = "SELECT OWNER_ID, STATUS FROM PROJECT "
                + "WHERE PROJECT_ID = ? FOR UPDATE";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, projectId);

            try (ResultSet rs = pstmt.executeQuery()) {

                if (!rs.next()) {
                    throw new IllegalArgumentException("존재하지 않는 프로젝트입니다.");
                }

                if (rs.getLong("OWNER_ID") != senderId) {
                    throw new IllegalArgumentException("본인이 운영하는 프로젝트만 제안할 수 있습니다.");
                }

                if (!"RECRUITING".equals(rs.getString("STATUS"))) {
                    throw new IllegalArgumentException("현재 모집 중인 프로젝트가 아닙니다.");
                }
            }
        }
    }

    private long findReceiver(Connection conn, long portfolioId)
            throws SQLException {

        String sql = "SELECT OWNER_ID FROM PORTFOLIO "
                + "WHERE PORTFOLIO_ID = ? AND IS_PUBLIC = 'Y'";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, portfolioId);

            try (ResultSet rs = pstmt.executeQuery()) {

                if (!rs.next()) {
                    throw new IllegalArgumentException("제안할 수 없는 포트폴리오입니다.");
                }

                return rs.getLong("OWNER_ID");
            }
        }
    }

    private void checkMembership(Connection conn, long projectId,
                                 long receiverId) throws SQLException {

        String sql = "SELECT COUNT(*) FROM PROJECT_MEMBER "
                + "WHERE PROJECT_ID = ? AND USER_ID = ? "
                + "AND STATUS = 'ACTIVE'";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, projectId);
            pstmt.setLong(2, receiverId);

            try (ResultSet rs = pstmt.executeQuery()) {

                rs.next();

                if (rs.getInt(1) > 0) {
                    throw new IllegalArgumentException("이미 프로젝트에 참여 중인 회원입니다.");
                }
            }
        }
    }

    private void checkExistingProposal(Connection conn, long projectId,
                                       long receiverId) throws SQLException {

        String sql = "SELECT COUNT(*) FROM PROPOSAL "
                + "WHERE PROJECT_ID = ? AND RECEIVER_ID = ? "
                + "AND STATUS IN ('PENDING', 'ACCEPTED')";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, projectId);
            pstmt.setLong(2, receiverId);

            try (ResultSet rs = pstmt.executeQuery()) {

                rs.next();

                if (rs.getInt(1) > 0) {
                    throw new IllegalArgumentException("이미 해당 회원에게 제안한 프로젝트입니다.");
                }
            }
        }
    }

    private void insertProposal(Connection conn, long projectId,
                                long senderId, long receiverId,
                                String message) throws SQLException {

        String sql = "INSERT INTO PROPOSAL "
                + "(PROJECT_ID, SENDER_ID, RECEIVER_ID, MESSAGE, "
                + "PROPOSED_AT, STATUS) "
                + "VALUES (?, ?, ?, ?, SYSTIMESTAMP, 'PENDING')";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, projectId);
            pstmt.setLong(2, senderId);
            pstmt.setLong(3, receiverId);
            pstmt.setString(4, message);

            pstmt.executeUpdate();
        }
    }
}
