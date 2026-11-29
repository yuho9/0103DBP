package com.campusmatching.model.service;

import java.sql.SQLException;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

import com.campusmatching.model.dao.MatchingDAO;
import com.campusmatching.model.dao.MatchingMyBatisDAO;
import com.campusmatching.model.domain.MatchingSummary;

public class MatchingManager {
    private final MatchingDAO dao = new MatchingDAO();
    private final MatchingMyBatisDAO myBatisDAO = new MatchingMyBatisDAO();

    public List<MatchingSummary> findByTab(long userId, String tab) throws SQLException {
        if ("applicants".equals(tab)) {
            return myBatisDAO.findApplicants(userId);
        } else if ("applied".equals(tab)) {
            return myBatisDAO.findAppliedProjects(userId);
        }
        return dao.findByTab(userId, tab);
    }

    public Map<String, Integer> getMatchingCounts(long userId) throws SQLException {
        Map<String, Integer> counts = new HashMap<>();
        counts.put("applicants", dao.countByTab(userId, "applicants"));
        counts.put("sentProposals", dao.countByTab(userId, "sent"));
        counts.put("appliedProjects", dao.countByTab(userId, "applied"));
        counts.put("receivedProposals", dao.countByTab(userId, "received"));
        return counts;
    }

    public boolean updateDecision(long userId, long id, long projectId, String tab, String decision)
            throws SQLException {
        return dao.updateDecision(userId, id, projectId, tab, decision);
    }
}
