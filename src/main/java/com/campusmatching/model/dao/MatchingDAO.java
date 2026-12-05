
package com.campusmatching.model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import com.campusmatching.model.domain.MatchingSummary;
import com.campusmatching.model.domain.ApplicationStatus;
import com.campusmatching.model.domain.ProposalStatus;
import com.campusmatching.model.domain.ProjectStatus;
import com.campusmatching.model.domain.ProjectMemberStatus;
import com.campusmatching.model.service.ConnectionManager;

public class MatchingDAO {
    private final ConnectionManager connectionManager = new ConnectionManager();

    // 제안 목록 조회는 JDBC를 사용한다. 지원 목록 조회는 MatchingMyBatisDAO에서 처리한다.
    public List<MatchingSummary> findByTab(long userId, String tab) throws SQLException {
        String sql;
        switch (tab) {
        case "sent":
            sql = "SELECT R.PROPOSAL_ID AS ID, P.PROJECT_ID, P.TITLE, "
                + "NVL((SELECT MAX(PF.NICKNAME) FROM PROFILE PF WHERE PF.USER_ID = U.USER_ID), '닉네임 미등록') AS USER_NAME, "
                + "U.USER_ID AS PERSON_ID, NVL((SELECT MAX(PT.PORTFOLIO_ID) FROM PORTFOLIO PT "
                + "WHERE PT.OWNER_ID = U.USER_ID AND PT.IS_MAIN = 'Y' AND PT.IS_PUBLIC = 'Y' "
                + "AND U.ACCOUNT_STATUS = 'A'), 0) AS PUBLIC_PORTFOLIO_ID, "
                + "(SELECT LISTAGG(PS.SKILL_NAME, ', ' ON OVERFLOW TRUNCATE) WITHIN GROUP (ORDER BY PS.SKILL_NAME) FROM PROFILE PF JOIN PROFILE_SKILL PS ON PS.USER_ID = PF.USER_ID WHERE PF.USER_ID = U.USER_ID) AS SKILLS, (SELECT MAX(PF.DESIRED_POSITION) FROM PROFILE PF WHERE PF.USER_ID = U.USER_ID) AS POSITION, "
                + "R.MESSAGE, R.STATUS, R.PROPOSED_AT AS REQUEST_DATE, P.STATUS AS PROJECT_STATUS "
                + "FROM PROPOSAL R JOIN PROJECT P ON R.PROJECT_ID = P.PROJECT_ID "
                + "JOIN USER_INFO U ON R.RECEIVER_ID = U.USER_ID "
                + "WHERE P.OWNER_ID = ? ORDER BY R.PROPOSED_AT DESC, R.PROPOSAL_ID DESC";
            break;
        case "received":
            sql = "SELECT R.PROPOSAL_ID AS ID, P.PROJECT_ID, P.TITLE, "
                + "NVL((SELECT MAX(PF.NICKNAME) FROM PROFILE PF WHERE PF.USER_ID = U.USER_ID), '닉네임 미등록') AS USER_NAME, "
                + "(SELECT LISTAGG(PS.SKILL_NAME, ', ' ON OVERFLOW TRUNCATE) WITHIN GROUP (ORDER BY PS.SKILL_NAME) FROM PROFILE PF JOIN PROFILE_SKILL PS ON PS.USER_ID = PF.USER_ID WHERE PF.USER_ID = U.USER_ID) AS SKILLS, (SELECT MAX(PF.DESIRED_POSITION) FROM PROFILE PF WHERE PF.USER_ID = U.USER_ID) AS POSITION, "
                + "R.MESSAGE, R.STATUS, R.PROPOSED_AT AS REQUEST_DATE, P.STATUS AS PROJECT_STATUS "
                + "FROM PROPOSAL R JOIN PROJECT P ON R.PROJECT_ID = P.PROJECT_ID "
                + "JOIN USER_INFO U ON P.OWNER_ID = U.USER_ID "
                + "WHERE R.RECEIVER_ID = ? "
                + "ORDER BY R.PROPOSED_AT DESC, R.PROPOSAL_ID DESC";
            break;
        default:
            throw new IllegalArgumentException("잘못된 탭입니다.");
        }

        List<MatchingSummary> list = new ArrayList<>();

        try (Connection conn = connectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, userId);

            try (ResultSet rs = pstmt.executeQuery()) {

                while (rs.next()) {

                    ProposalStatus status = ProposalStatus.fromCode(
                            rs.getString("STATUS"));

                    ProjectStatus projectStatus = ProjectStatus.fromCode(
                            rs.getString("PROJECT_STATUS"));

                    boolean actionable =
                            projectStatus == ProjectStatus.RECRUITING
                            && "received".equals(tab)
                            && status == ProposalStatus.PENDING;

                    Timestamp date = rs.getTimestamp("REQUEST_DATE");

                    MatchingSummary item = new MatchingSummary(
                            rs.getLong("ID"),
                            rs.getLong("PROJECT_ID"),
                            rs.getString("TITLE"),
                            rs.getString("USER_NAME"),
                            rs.getString("MESSAGE"),
                            status.name(),
                            date == null ? "" : date.toLocalDateTime().toLocalDate().toString(),
                            actionable);

                    item.setSkills(rs.getString("SKILLS"));
                    item.setPosition(rs.getString("POSITION"));
                    if ("sent".equals(tab)) {
                        item.setPersonId(rs.getLong("PERSON_ID"));
                        item.setPublicPortfolioId(rs.getLong("PUBLIC_PORTFOLIO_ID"));
                    }

                    list.add(item);
                }
            }
        }

        return list;
    }

    public int countByTab(long userId, String tab) throws SQLException {
        String sql;

        switch (tab) {
        case "applicants":
            sql = "SELECT COUNT(*) FROM APPLICATION A JOIN PROJECT P ON A.PROJECT_ID = P.PROJECT_ID WHERE P.OWNER_ID = ?";
            break;
        case "applied":
            sql = "SELECT COUNT(*) FROM APPLICATION WHERE APPLICANT_ID = ?";
            break;
        case "sent":
            sql = "SELECT COUNT(*) FROM PROPOSAL R JOIN PROJECT P ON R.PROJECT_ID = P.PROJECT_ID WHERE P.OWNER_ID = ?";
            break;
        case "received":
            sql = "SELECT COUNT(*) FROM PROPOSAL R JOIN PROJECT P ON R.PROJECT_ID = P.PROJECT_ID WHERE R.RECEIVER_ID = ?";
            break;
        default:
            throw new IllegalArgumentException("잘못된 탭입니다.");
        }

        try (Connection conn = connectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, userId);

            try (ResultSet rs = pstmt.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    // 수락 시 상태 변경과 팀원 등록을 하나의 트랜잭션으로 처리한다.
    public boolean updateDecision(long userId, long id, long projectId,
                                  String tab, String decision)
            throws SQLException {

        boolean application = "applicants".equals(tab);

        if (!application && !"received".equals(tab)) return false;
        if (!"ACCEPTED".equals(decision) && !"REJECTED".equals(decision)) return false;

        String decisionCode = application
                ? ApplicationStatus.valueOf(decision).getCode()
                : ProposalStatus.valueOf(decision).getCode();

        try (Connection conn = connectionManager.getConnection()) {

            conn.setAutoCommit(false);

            try {
                long ownerId;
                int maxMembers;

                // 동일 프로젝트의 동시 수락을 순서대로 처리하기 위해 프로젝트 행을 잠근다.
                try (PreparedStatement pstmt = conn.prepareStatement(
                        "SELECT OWNER_ID, STATUS, MAX_MEMBERS FROM PROJECT WHERE PROJECT_ID = ? FOR UPDATE")) {

                    pstmt.setLong(1, projectId);

                    try (ResultSet rs = pstmt.executeQuery()) {

                        if (!rs.next()
                                || ProjectStatus.fromCode(rs.getString("STATUS"))
                                != ProjectStatus.RECRUITING) {

                            conn.rollback();
                            return false;
                        }

                        ownerId = rs.getLong("OWNER_ID");
                        maxMembers = rs.getInt("MAX_MEMBERS");
                    }
                }

                if (application && ownerId != userId) {
                    conn.rollback();
                    return false;
                }

                String select = application
                        ? "SELECT APPLICANT_ID AS MEMBER_ID FROM APPLICATION WHERE APPLICATION_ID = ? AND PROJECT_ID = ? AND STATUS IN ('P', 'V') FOR UPDATE"
                        : "SELECT RECEIVER_ID AS MEMBER_ID FROM PROPOSAL WHERE PROPOSAL_ID = ? AND PROJECT_ID = ? AND RECEIVER_ID = ? AND STATUS = 'P' FOR UPDATE";

                long memberId;

                try (PreparedStatement pstmt = conn.prepareStatement(select)) {

                    pstmt.setLong(1, id);
                    pstmt.setLong(2, projectId);

                    if (!application) {
                        pstmt.setLong(3, userId);
                    }

                    try (ResultSet rs = pstmt.executeQuery()) {

                        if (!rs.next()) {
                            conn.rollback();
                            return false;
                        }

                        memberId = rs.getLong("MEMBER_ID");
                    }
                }

                if ("ACCEPTED".equals(decision)) {

                    if (memberId == ownerId
                            || !addMember(conn, projectId, memberId, ownerId, maxMembers)) {

                        conn.rollback();
                        return false;
                    }
                }

                String update = application
                        ? "UPDATE APPLICATION SET STATUS = ? WHERE APPLICATION_ID = ? AND PROJECT_ID = ? AND STATUS IN ('P', 'V')"
                        : "UPDATE PROPOSAL SET STATUS = ? WHERE PROPOSAL_ID = ? AND PROJECT_ID = ? AND STATUS = 'P'";

                try (PreparedStatement pstmt = conn.prepareStatement(update)) {

                    pstmt.setString(1, decisionCode);
                    pstmt.setLong(2, id);
                    pstmt.setLong(3, projectId);

                    if (pstmt.executeUpdate() != 1) {
                        conn.rollback();
                        return false;
                    }
                }

                if ("ACCEPTED".equals(decision)) {
                    checkProjectAchievement(conn, projectId, ownerId, maxMembers);
                }

                conn.commit();

                return true;

            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    private boolean addMember(Connection conn, long projectId, long memberId,
                              long ownerId, int maxMembers)
            throws SQLException {

        // 이미 참여 중이면 중복 등록하지 않는다. 탈퇴/방출 기록이 있으면 재가입 정책 협의가 필요하다.
        try (PreparedStatement pstmt = conn.prepareStatement(
                "SELECT STATUS FROM PROJECT_MEMBER WHERE PROJECT_ID = ? AND USER_ID = ?")) {

            pstmt.setLong(1, projectId);
            pstmt.setLong(2, memberId);

            try (ResultSet rs = pstmt.executeQuery()) {

                if (rs.next()) {
                    return ProjectMemberStatus.fromCode(rs.getString("STATUS"))
                            == ProjectMemberStatus.ACTIVE;
                }
            }
        }

        // MAX_MEMBERS는 팀장 포함 인원. 팀장 행이 없어도 1명으로 계산한다.
        try (PreparedStatement pstmt = conn.prepareStatement(
                "SELECT COUNT(*) FROM PROJECT_MEMBER WHERE PROJECT_ID = ? AND USER_ID <> ? AND STATUS = 'A'")) {

            pstmt.setLong(1, projectId);
            pstmt.setLong(2, ownerId);

            try (ResultSet rs = pstmt.executeQuery()) {
                rs.next();
                if (rs.getInt(1) + 1 >= maxMembers) return false;
            }
        }

        String sql = "INSERT INTO PROJECT_MEMBER (PROJECT_ID, USER_ID, MEMBER_ROLE, JOINED_AT, STATUS) "
                   + "VALUES (?, ?, 'MEMBER', SYSDATE, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, projectId);
            pstmt.setLong(2, memberId);
            pstmt.setString(3, ProjectMemberStatus.ACTIVE.getCode());

            return pstmt.executeUpdate() == 1;
        }
    }

    private void checkProjectAchievement(
            Connection conn, long projectId,
            long ownerId, int maxMembers) throws SQLException {

        int currentMembers = 1;

        String countSql = """
            SELECT COUNT(DISTINCT USER_ID)
            FROM PROJECT_MEMBER
            WHERE PROJECT_ID = ?
              AND USER_ID <> ?
              AND STATUS = 'A'
            """;

        try (PreparedStatement ps = conn.prepareStatement(countSql)) {

            ps.setLong(1, projectId);
            ps.setLong(2, ownerId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    currentMembers += rs.getInt(1);
                }
            }
        }

        if (currentMembers < maxMembers) {
            return;
        }

        String leaderSql = """
            INSERT INTO PROJECT_MEMBER
                (PROJECT_ID, USER_ID, MEMBER_ROLE, JOINED_AT, STATUS)
            SELECT ?, ?, 'LEADER', SYSDATE, 'A'
            FROM DUAL
            WHERE NOT EXISTS (
                SELECT 1
                FROM PROJECT_MEMBER
                WHERE PROJECT_ID = ?
                  AND USER_ID = ?
            )
            """;

        try (PreparedStatement ps = conn.prepareStatement(leaderSql)) {

            ps.setLong(1, projectId);
            ps.setLong(2, ownerId);
            ps.setLong(3, projectId);
            ps.setLong(4, ownerId);

            ps.executeUpdate();
        }

        String checkLeaderSql = """
            SELECT COUNT(*)
            FROM PROJECT_MEMBER
            WHERE PROJECT_ID = ?
              AND USER_ID = ?
              AND MEMBER_ROLE = 'LEADER'
              AND STATUS = 'A'
            """;

        try (PreparedStatement ps =
                conn.prepareStatement(checkLeaderSql)) {

            ps.setLong(1, projectId);
            ps.setLong(2, ownerId);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next() || rs.getInt(1) != 1) {
                    throw new SQLException("팀장 정보를 확인할 수 없습니다.");
                }
            }
        }

        String updateSql = """
            UPDATE PROJECT
            SET STATUS = 'I'
            WHERE PROJECT_ID = ?
              AND STATUS = 'R'
            """;

        try (PreparedStatement ps = conn.prepareStatement(updateSql)) {

            ps.setLong(1, projectId);
            ps.executeUpdate();
        }
    }
}
