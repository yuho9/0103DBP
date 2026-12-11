package com.campusmatching.model.dao;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.ibatis.session.SqlSession;

import com.campusmatching.model.mapper.MyBatisUtil;

public class HomeRecommendationDAO {

    private static final String NAMESPACE = "com.campusmatching.model.mapper.HomeRecommendationMapper";

    private final AchievementDAO achievementDAO =
            new AchievementDAO();
    
    public List<Map<String, Object>> recommendProjects(Long userId, int limit)
            throws SQLException {
        try (SqlSession session = MyBatisUtil.openSession()) {
            String interests = userId == null ? "" : getInterests(session, "findPortfolioInterests", userId);
            Map<String, Object> param = new HashMap<>();
            param.put("userId", userId);
            List<Map<String, Object>> projects = session.selectList(NAMESPACE + ".findRecruitingProjects", param);

            for (Map<String, Object> project : projects) {
                project.put("categoryName", "PROJECT");
                project.put("tags", List.of());
                project.put("scrapped", false);
                long ownerId = ((Number) project.get("ownerId")).longValue();
                project.put("achievementScore", calculateAchievementScore(ownerId));
            }

            return rank(projects, interests, limit);
        }
    }

    public List<Map<String, Object>> recommendMembers(Long userId, int limit)
            throws SQLException {
        try (SqlSession session = MyBatisUtil.openSession()) {
            String interests = userId == null ? "" : getInterests(session, "findProjectInterests", userId);
            Map<String, Object> param = new HashMap<>();
            param.put("userId", userId);
            List<Map<String, Object>> members = session.selectList(NAMESPACE + ".findPublicMainMembers", param);

            for (Map<String, Object> member : members) {
                long memberId = ((Number) member.get("userId")).longValue();
                List<String> skills = session.selectList(NAMESPACE + ".findProfileSkills", memberId);
                member.put("tags", skills);

                boolean scrapped = false;
                if (userId != null) {
                    Map<String, Long> scrapParam = new HashMap<>();
                    scrapParam.put("userId", userId);
                    scrapParam.put("targetUserId", memberId);
                    Integer scrapCount = session.selectOne(NAMESPACE + ".countMemberScrap", scrapParam);
                    scrapped = scrapCount != null && scrapCount > 0;
                }
                member.put("scrapped", scrapped);
                member.put("achievementScore", calculateAchievementScore(memberId));
                
                
            }

            return rank(members, interests, limit);
        }
    }

    private String getInterests(SqlSession session, String statementId, long userId) {
        List<Map<String, Object>> rows = session.selectList(NAMESPACE + "." + statementId, userId);
        StringBuilder interests = new StringBuilder();
        for (Map<String, Object> row : rows) {
            Object title = row.get("title");
            Object description = row.get("description");
            if (title != null) append(interests, title.toString());
            if (description != null) append(interests, description.toString());
        }
        return interests.toString();
    }
    
    private int calculateAchievementScore(long userId)
            throws SQLException {

        int projectCount =
            achievementDAO.countSuccessfulProjects(userId);

        int missionCount =
            achievementDAO.countCompletedMissions(userId);

        int scrapCount =
            achievementDAO.countReceivedScraps(userId);

        int score = projectCount * 3 + missionCount * 2 + scrapCount;
        return Math.min(score, 10);
    }

    private List<Map<String, Object>> rank(
            List<Map<String, Object>> items, String interests, int limit) {
        Collections.shuffle(items);
        Set<String> interestWords = tokenize(interests);

        for (Map<String, Object> item : items) {
            StringBuilder content = new StringBuilder();
            for (String key : List.of("title", "description", "desiredPosition", "desiredProject", "portfolioTitle")) {
                Object value = item.get(key);
                if (value != null) append(content, value.toString());
            }
            Object tags = item.get("tags");
            if (tags instanceof List<?>) {
                for (Object tag : (List<?>) tags) {
                    if (tag != null) append(content, tag.toString());
                }
            }
            Set<String> candidateWords = tokenize(content.toString());
            candidateWords.retainAll(interestWords);
            int keywordScore = candidateWords.size() * 5;

            int achievementScore =
                ((Number) item.getOrDefault("achievementScore", 0))
                    .intValue();

            item.put("recommendationScore", keywordScore + achievementScore);
        }

        items.sort(Comparator.comparingInt(
                (Map<String, Object> item) -> (Integer) item.get("recommendationScore")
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
