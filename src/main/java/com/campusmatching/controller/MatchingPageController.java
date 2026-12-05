package com.campusmatching.controller;

import java.util.UUID;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

import com.campusmatching.model.dao.ProjectDAO;
import com.campusmatching.model.dao.CategoryDAO;
import com.campusmatching.model.dao.TagDAO;
import com.campusmatching.model.domain.MatchingSummary;
import com.campusmatching.model.domain.Project;

import com.campusmatching.model.service.MatchingManager;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class MatchingPageController implements Controller {
    private final String mode;
    private final MatchingManager matchingManager = new MatchingManager();

    public MatchingPageController(String mode) {
        this.mode = mode;
    }

    @Override
    public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        HttpSession session = request.getSession(false);
        if (session == null || !(session.getAttribute("userId") instanceof Number)) {
            return "redirect:/login";
        }
        long userId = ((Number) session.getAttribute("userId")).longValue();
        String tab = request.getParameter("tab");
        String requestedTab = tab;
        if ("leader".equals(mode)) {
            if (!"sent".equals(tab)) tab = "applicants";
        } else {
            if (!"received".equals(tab)) tab = "applied";
        }

        if ("POST".equalsIgnoreCase(request.getMethod())) {
            if (!tab.equals(requestedTab) || (!"applicants".equals(tab) && !"received".equals(tab))) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return null;
            }
            String token = (String) session.getAttribute("matchingToken");
            if (token == null || !token.equals(request.getParameter("token"))) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return null;
            }
            long id, projectId;
            try {
                id = Long.parseLong(request.getParameter("id"));
                projectId = Long.parseLong(request.getParameter("projectId"));
            } catch (NumberFormatException e) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return null;
            }
            String decision = request.getParameter("decision");
            if (id <= 0 || projectId <= 0 || (!"ACCEPTED".equals(decision) && !"REJECTED".equals(decision))) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return null;
            }
            boolean updated = matchingManager.updateDecision(userId, id, projectId, tab, decision);
            return "redirect:/matching/" + mode + "?tab=" + tab + "&result=" + (updated ? "success" : "unavailable");
        }
        if (!"GET".equalsIgnoreCase(request.getMethod())) {
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return null;
        }
        synchronized (session) {
            if (session.getAttribute("matchingToken") == null) {
                session.setAttribute("matchingToken", UUID.randomUUID().toString());
            }
        }
        request.setAttribute("activeTab", tab);
        List<MatchingSummary> matchingList = matchingManager.findByTab(userId, tab);
        request.setAttribute("matchingList", matchingList);

        // 지원 및 제안 목록에 탐색 화면의 카드 정보를 이용한다.
        if ("applied".equals(tab) || "received".equals(tab)) {
            ProjectDAO projectDAO = new ProjectDAO();
            CategoryDAO categoryDAO = new CategoryDAO();
            TagDAO tagDAO = new TagDAO();
            Map<Long, ProjectCard> cards = new HashMap<>();
            for (MatchingSummary item : matchingList) {
                long projectId = item.getProjectId();
                if (cards.containsKey(projectId)) continue;
                Project project = projectDAO.findById(projectId);
                if (project != null) {
                    cards.put(projectId, new ProjectCard(project,
                            categoryDAO.findByProjectId(projectId),
                            tagDAO.findByProjectId(projectId),
                            projectDAO.countActiveMembers(projectId), 0, false));
                }
            }
            request.setAttribute("projectCards", cards);
        }
        request.setAttribute("matchingCounts", matchingManager.getMatchingCounts(userId));
        return "/pages/matching/matching-" + mode + ".jsp";
    }
}
