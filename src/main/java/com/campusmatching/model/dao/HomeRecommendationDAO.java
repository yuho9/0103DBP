package com.campusmatching.model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.campusmatching.model.service.ConnectionManager;

public class HomeRecommendationDAO {

    private final ConnectionManager connectionManager = new ConnectionManager();

    public List<Map<String, Object>> recommendProjects(Long userId, int limit)
            throws SQLException {

        try (Connection conn = connectionManager.getConnection()) {
            String interests = userId == null ? "" : getPortfolioInterests(conn, userId);

            String sql = """
                    SELECT P.PROJECT_ID,
                           P.OWNER_ID,
                           P.TITLE,
                           P.DESCRIPTION,
                           P.MAX_MEMBERS,
                           TO_CHAR(P.RECRUITMENT_END, 'MM.DD') AS END_TEXT,
                           (SELECT COUNT(*)
                              FROM PROJECT_MEMBER PM
                             WHERE PM.PROJECT_ID = P.PROJECT_ID
                               AND PM.STATUS = 'ACTIVE') AS ACTIVE_COUNT
                      FROM PROJECT P
                     WHERE P.STATUS = 'RECRUITING'
                    """;

            List<Map<String, Object>> projects = new ArrayList<>();

            try (PreparedStatement pstmt = conn.prepareStatement(sql);
                 ResultSet rs = pstmt.executeQuery()) {

                while (rs.next()) {
                    long ownerId = rs.getLong("OWNER_ID");
                    if (userId != null && ownerId == userId.longValue()) {
                        continue;
                    }

                    Map<String, Object> project = new HashMap<>();
                    project.put("projectId", rs.getLong("PROJECT_ID"));
                    project.put("title", rs.getString("TITLE"));
                    project.put("description", rs.getString("DESCRIPTION"));
                    project.put("maxMembers", rs.getInt("MAX_MEMBERS"));
                    project.put("recruitmentEndText", rs.getString("END_TEXT"));
                    project.put("activeMemberCount", rs.getInt("ACTIVE_COUNT"));
                    project.put("categoryName", "PROJECT");
                    project.put("tags", List.of());
                    project.put("scrapped", false);
                    projects.add(project);
                }
            }

            return rank(projects, interests, limit);
        }
    }

    public List<Map<String, Object>> recommendMembers(Long userId, int limit)
            throws SQLException {

        try (Connection conn = connectionManager.getConnection()) {
            String interests = userId == null ? "" : getProjectInterests(conn, userId);

            String sql = """
                    SELECT PR.USER_ID,
                           PR.NICKNAME,
                           PR.DESIRED_POSITION,
                           PR.DESIRED_PROJECT,
                           PF.PORTFOLIO_ID,
                           PF.TITLE AS PORTFOLIO_TITLE,
                           PF.DESCRIPTION AS PORTFOLIO_DESCRIPTION
                      FROM PROFILE PR
                      JOIN PORTFOLIO PF ON PF.OWNER_ID = PR.USER_ID
                     WHERE PF.IS_PUBLIC = 'Y'
                       AND PF.IS_MAIN = 'Y'
                    """;

            List<Map<String, Object>> members = new ArrayList<>();

            try (PreparedStatement pstmt = conn.prepareStatement(sql);
                 ResultSet rs = pstmt.executeQuery()) {

                while (rs.next()) {
                    long memberId = rs.getLong("USER_ID");
                    if (userId != null && memberId == userId.longValue()) {
                        continue;
                    }

                    Map<String, Object> member = new HashMap<>();
                    member.put("userId", memberId);
                    member.put("nickname", rs.getString("NICKNAME"));
                    member.put("desiredPosition", rs.getString("DESIRED_POSITION"));
                    member.put("desiredProject", rs.getString("DESIRED_PROJECT"));
                    member.put("portfolioId", rs.getLong("PORTFOLIO_ID"));
                    member.put("portfolioTitle", rs.getString("PORTFOLIO_TITLE"));
                    member.put("description", rs.getString("PORTFOLIO_DESCRIPTION"));
                    member.put("tags", findProfileSkills(conn, memberId));
                    member.put("scrapped", userId != null && isMemberScrapped(conn, userId, memberId));
                    members.add(member);
                }
            }

            return rank(members, interests, limit);
        }
    }

    private List<String> findProfileSkills(Connection conn, long userId)
            throws SQLException {
        String sql = """
                SELECT PS.SKILL_NAME
                  FROM PROFILE_SKILL PS
                  JOIN PROFILE PR ON PR.PROFILE_ID = PS.PROFILE_ID
                 WHERE PR.USER_ID = ?
                """;

        List<String> skills = new ArrayList<>();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    skills.add(rs.getString(1));
                }
            }
        }
        return skills;
    }

    private boolean isMemberScrapped(Connection conn, long userId, long targetUserId)
            throws SQLException {
        String sql = """
                SELECT COUNT(*)
                  FROM MEMBER_SCRAP
                 WHERE USER_ID = ? AND TARGET_USER_ID = ?
                """;
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, userId);
            pstmt.setLong(2, targetUserId);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private String getPortfolioInterests(Connection conn, long userId)
            throws SQLException {
        String sql = """
                SELECT TITLE, DESCRIPTION
                  FROM PORTFOLIO
                 WHERE OWNER_ID = ?
                 ORDER BY IS_MAIN DESC, PORTFOLIO_ID DESC
                """;
        StringBuilder interests = new StringBuilder();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    append(interests, rs.getString("TITLE"));
                    append(interests, rs.getString("DESCRIPTION"));
                }
            }
        }
        return interests.toString();
    }

    private String getProjectInterests(Connection conn, long userId)
            throws SQLException {
        String sql = """
                SELECT TITLE, DESCRIPTION
                  FROM PROJECT
                 WHERE OWNER_ID = ?
                   AND STATUS = 'RECRUITING'
                 ORDER BY PROJECT_ID DESC
                """;
        StringBuilder interests = new StringBuilder();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    append(interests, rs.getString("TITLE"));
                    append(interests, rs.getString("DESCRIPTION"));
                }
            }
        }
        return interests.toString();
    }

    private List<Map<String, Object>> rank(
            List<Map<String, Object>> items, String interests, int limit) {

        Collections.shuffle(items);
        Set<String> interestWords = tokenize(interests);

        for (Map<String, Object> item : items) {
            StringBuilder content = new StringBuilder();
            for (String key : List.of("title", "description", "desiredPosition",
                    "desiredProject", "portfolioTitle")) {
                Object value = item.get(key);
                if (value != null) {
                    append(content, value.toString());
                }
            }
            Object tags = item.get("tags");
            if (tags instanceof List<?>) {
                for (Object tag : (List<?>) tags) {
                    if (tag != null) append(content, tag.toString());
                }
            }
            Set<String> candidateWords = tokenize(content.toString());
            candidateWords.retainAll(interestWords);
            item.put("recommendationScore", candidateWords.size());
        }

        items.sort(Comparator.comparingInt(
                (Map<String, Object> item) ->
                        (Integer) item.get("recommendationScore")
        ).reversed());

        int count = Math.max(0, Math.min(limit, items.size()));
        return new ArrayList<>(items.subList(0, count));
    }

    private Set<String> tokenize(String text) {
        Set<String> words = new HashSet<>();
        if (text == null || text.isBlank()) return words;
        for (String word : text.toLowerCase().split("[^\\p{L}\\p{N}+#.]+")) {
            if (word.length() >= 2) words.add(word);
        }
        return words;
    }

    private void append(StringBuilder builder, String value) {
        if (value != null && !value.isBlank()) builder.append(' ').append(value);
    }
}
