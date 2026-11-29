
package com.campusmatching.model.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.campusmatching.model.domain.ProjectStatus;
import com.campusmatching.model.domain.ApplicationStatus;
import com.campusmatching.model.domain.ProjectMemberStatus;
import com.campusmatching.model.service.ConnectionManager;

public class ProjectApplyDAO {

    private final ConnectionManager connectionManager =
            new ConnectionManager();

    public static class PortfolioOption {

        private final long id;
        private final String title;
        private final boolean main;

        public PortfolioOption(long id, String title, boolean main) {
            this.id = id;
            this.title = title;
            this.main = main;
        }

        public long getId() {
            return id;
        }

        public String getTitle() {
            return title;
        }

        public boolean isMain() {
            return main;
        }
    }

    public List<PortfolioOption> findPortfoliosByOwner(long ownerId)
            throws SQLException {

        String sql = "SELECT PORTFOLIO_ID, TITLE, IS_MAIN "
                + "FROM PORTFOLIO WHERE OWNER_ID = ? "
                + "ORDER BY CASE WHEN IS_MAIN = 'Y' THEN 0 ELSE 1 END, "
                + "PORTFOLIO_ID DESC";

        List<PortfolioOption> portfolios = new ArrayList<>();

        try (Connection conn = connectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, ownerId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    portfolios.add(new PortfolioOption(
                            rs.getLong("PORTFOLIO_ID"),
                            rs.getString("TITLE"),
                            "Y".equals(rs.getString("IS_MAIN"))
                    ));
                }
            }
        }

        return portfolios;
    }

    public void submit(long projectId, long applicantId,
                       long portfolioId, String message)
            throws SQLException {

        if (message == null || message.isBlank()
                || message.length() > 2000) {

            throw new IllegalArgumentException(
                    "지원 메시지는 1~2000자로 입력해 주세요."
            );
        }

        try (Connection conn = connectionManager.getConnection()) {

            boolean originalAutoCommit = conn.getAutoCommit();

            try {
                conn.setAutoCommit(false);

                checkProject(conn, projectId, applicantId);

                checkExistingApplication(
                        conn, projectId, applicantId
                );

                PortfolioContent portfolio = loadPortfolio(
                        conn, portfolioId, applicantId
                );

                long applicationId = insertApplication(
                        conn,
                        applicantId,
                        projectId,
                        message.trim()
                );

                insertSnapshot(
                        conn,
                        applicationId,
                        portfolioId,
                        portfolio
                );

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

    private void checkProject(Connection conn,
                              long projectId,
                              long applicantId)
            throws SQLException {

        String sql = "SELECT OWNER_ID, STATUS, MAX_MEMBERS, "
                + "RECRUITMENT_START, RECRUITMENT_END "
                + "FROM PROJECT WHERE PROJECT_ID = ? FOR UPDATE";

        long ownerId;
        int capacity;
        ProjectStatus status;
        Date start;
        Date end;

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, projectId);

            try (ResultSet rs = pstmt.executeQuery()) {

                if (!rs.next()) {
                    throw new IllegalArgumentException(
                            "존재하지 않는 프로젝트입니다."
                    );
                }

                ownerId = rs.getLong("OWNER_ID");
                status = ProjectStatus.fromCode(
                        rs.getString("STATUS")
                );
                capacity = rs.getInt("MAX_MEMBERS");
                start = rs.getDate("RECRUITMENT_START");
                end = rs.getDate("RECRUITMENT_END");
            }
        }

        if (ownerId == applicantId) {
            throw new IllegalArgumentException(
                    "본인이 만든 프로젝트에는 지원할 수 없습니다."
            );
        }

        if (status != ProjectStatus.RECRUITING) {
            throw new IllegalArgumentException(
                    "현재 모집 중인 프로젝트가 아닙니다."
            );
        }

        LocalDate today = LocalDate.now();

        if (start != null && today.isBefore(start.toLocalDate())) {
            throw new IllegalArgumentException(
                    "모집 시작 전입니다."
            );
        }

        if (end != null && today.isAfter(end.toLocalDate())) {
            throw new IllegalArgumentException(
                    "모집 기간이 종료되었습니다."
            );
        }

        String memberSql = "SELECT COUNT(*) FROM PROJECT_MEMBER "
                + "WHERE PROJECT_ID = ? AND STATUS = ?";

        try (PreparedStatement pstmt =
                     conn.prepareStatement(memberSql)) {

            pstmt.setLong(1, projectId);
            pstmt.setString(
                    2, ProjectMemberStatus.ACTIVE.getCode()
            );

            try (ResultSet rs = pstmt.executeQuery()) {

                rs.next();

                if (rs.getInt(1) >= capacity) {
                    throw new IllegalArgumentException(
                            "모집 인원이 가득 찼습니다."
                    );
                }
            }
        }

        String membershipSql = "SELECT COUNT(*) FROM PROJECT_MEMBER "
                + "WHERE PROJECT_ID = ? AND USER_ID = ? "
                + "AND STATUS = ?";

        try (PreparedStatement pstmt =
                     conn.prepareStatement(membershipSql)) {

            pstmt.setLong(1, projectId);
            pstmt.setLong(2, applicantId);
            pstmt.setString(
                    3, ProjectMemberStatus.ACTIVE.getCode()
            );

            try (ResultSet rs = pstmt.executeQuery()) {

                rs.next();

                if (rs.getInt(1) > 0) {
                    throw new IllegalArgumentException(
                            "이미 참여 중인 프로젝트입니다."
                    );
                }
            }
        }
    }

    private void checkExistingApplication(Connection conn,
                                          long projectId,
                                          long applicantId)
            throws SQLException {

        String sql = "SELECT COUNT(*) FROM APPLICATION "
                + "WHERE PROJECT_ID = ? AND APPLICANT_ID = ? "
                + "AND STATUS IN (?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, projectId);
            pstmt.setLong(2, applicantId);
            pstmt.setString(
                    3, ApplicationStatus.PENDING.getCode()
            );
            pstmt.setString(
                    4, ApplicationStatus.REVIEWING.getCode()
            );
            pstmt.setString(
                    5, ApplicationStatus.ACCEPTED.getCode()
            );

            try (ResultSet rs = pstmt.executeQuery()) {

                rs.next();

                if (rs.getInt(1) > 0) {
                    throw new IllegalArgumentException(
                            "이미 지원한 프로젝트입니다."
                    );
                }
            }
        }
    }

    private static class PortfolioContent {

        private final String title;
        private final String description;

        private PortfolioContent(String title, String description) {
            this.title = title;
            this.description = description;
        }
    }

    private PortfolioContent loadPortfolio(Connection conn,
                                           long portfolioId,
                                           long applicantId)
            throws SQLException {

        String sql = "SELECT TITLE, DESCRIPTION FROM PORTFOLIO "
                + "WHERE PORTFOLIO_ID = ? AND OWNER_ID = ? "
                + "FOR UPDATE";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, portfolioId);
            pstmt.setLong(2, applicantId);

            try (ResultSet rs = pstmt.executeQuery()) {

                if (!rs.next()) {
                    throw new IllegalArgumentException(
                            "선택한 포트폴리오를 찾을 수 없습니다."
                    );
                }

                return new PortfolioContent(
                        rs.getString("TITLE"),
                        rs.getString("DESCRIPTION")
                );
            }
        }
    }

    private long insertApplication(Connection conn,
                                   long applicantId,
                                   long projectId,
                                   String message)
            throws SQLException {

        String sql = "INSERT INTO APPLICATION "
                + "(APPLICANT_ID, PROJECT_ID, MESSAGE, APPLIED_AT, STATUS) "
                + "VALUES (?, ?, ?, SYSDATE, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(
                sql, new String[] { "APPLICATION_ID" })) {

            pstmt.setLong(1, applicantId);
            pstmt.setLong(2, projectId);
            pstmt.setString(3, message);
            pstmt.setString(
                    4, ApplicationStatus.PENDING.getCode()
            );

            if (pstmt.executeUpdate() != 1) {
                throw new SQLException(
                        "프로젝트 지원 정보를 저장하지 못했습니다."
                );
            }

            try (ResultSet keys = pstmt.getGeneratedKeys()) {

                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
        }

        throw new SQLException(
                "프로젝트 지원 ID를 가져오지 못했습니다."
        );
    }

    private void insertSnapshot(Connection conn,
                                long applicationId,
                                long portfolioId,
                                PortfolioContent portfolio)
            throws SQLException {

        String sql = "INSERT INTO PORTFOLIO_SNAPSHOT "
                + "(APPLICATION_ID, ORIGINAL_PORTFOLIO_ID, "
                + "TITLE, DESCRIPTION, CAPTURED_AT) "
                + "VALUES (?, ?, ?, ?, SYSDATE)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, applicationId);
            pstmt.setLong(2, portfolioId);
            pstmt.setString(3, portfolio.title);
            pstmt.setString(4, portfolio.description);

            if (pstmt.executeUpdate() != 1) {
                throw new SQLException(
                        "포트폴리오 스냅샷을 저장하지 못했습니다."
                );
            }
        }
    }
}
