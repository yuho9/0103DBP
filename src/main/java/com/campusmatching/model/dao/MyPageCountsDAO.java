package com.campusmatching.model.dao;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import org.apache.ibatis.session.SqlSession;

import com.campusmatching.model.mapper.MyBatisUtil;

public class MyPageCountsDAO {

    private static final String NAMESPACE = "com.campusmatching.model.mapper.MyPageCountsMapper";

    public Map<String, Long> getProjectCounts(long userId) throws SQLException {
        try (SqlSession session = MyBatisUtil.openSession()) {
            Map<String, Long> result = new HashMap<>();
            result.put("created", count(session, "countCreatedProjects", userId));
            result.put("participating", count(session, "countParticipatingProjects", userId));
            result.put("completed", count(session, "countCompletedProjects", userId));
            return result;
        }
    }

    public Map<String, Long> getMatchingCounts(long userId) throws SQLException {
        try (SqlSession session = MyBatisUtil.openSession()) {
            Map<String, Long> result = new HashMap<>();
            result.put("applicants", count(session, "countApplicants", userId));
            result.put("sentProposals", count(session, "countSentProposals", userId));
            result.put("appliedProjects", count(session, "countAppliedProjects", userId));
            result.put("receivedProposals", count(session, "countReceivedProposals", userId));
            return result;
        }
    }

    private long count(SqlSession session, String statementId, long userId) {
        Long count = session.selectOne(NAMESPACE + "." + statementId, userId);
        return count == null ? 0L : count;
    }
}
