package com.campusmatching.controller;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.sql.SQLException;

import com.campusmatching.model.dao.MyProjectsDAO;
import com.campusmatching.model.service.ProjectCountManager;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/** DispatcherServlet에서 /my-projects 요청을 처리한다. */
public class MyProjectsController implements Controller {
    private final MyProjectsDAO dao = new MyProjectsDAO();
    private final ProjectCountManager counts = new ProjectCountManager();

    @Override
    public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        HttpSession session = request.getSession(false);
        if (session == null || !(session.getAttribute("userId") instanceof Number)) {
            return "redirect:/login";
        }
        long userId = ((Number) session.getAttribute("userId")).longValue();
        if ("POST".equalsIgnoreCase(request.getMethod())) {
            String token = (String) session.getAttribute("myProjectsToken");
            if (token == null || !token.equals(request.getParameter("token"))) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return null;
            }
            long projectId;
            try {
                projectId = Long.parseLong(request.getParameter("projectId"));
            } catch (NumberFormatException e) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return null;
            }
            String action = request.getParameter("action");
            if (projectId <= 0 || !("delete".equals(action)
                    || "start".equals(action)
                    || "success".equals(action) || "failure".equals(action))) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return null;
            }
            boolean updated;
            try {
                updated = dao.changeProject(userId, projectId, action);
            } catch (SQLException e) {
                // 참조 제약조건 등으로 삭제할 수 없는 경우에도 원본 데이터는 롤백된다.
                request.getServletContext().log("내 프로젝트 변경 실패", e);
                updated = false;
            }
            String returnTab = request.getParameter("tab");
            if (!"joined".equals(returnTab) && !"completed".equals(returnTab)) returnTab = "created";
            if (updated && "start".equals(action)) {
                returnTab = "joined";
            } else if (updated && ("success".equals(action) || "failure".equals(action))) {
                returnTab = "completed";
            }
            return "redirect:/my-projects?tab=" + returnTab + "&result=" + (updated ? action : "unavailable");
        }
        if (!"GET".equalsIgnoreCase(request.getMethod())) {
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return null;
        }
        synchronized (session) {
            if (session.getAttribute("myProjectsToken") == null) {
                session.setAttribute("myProjectsToken", UUID.randomUUID().toString());
            }
        }
        String tab = request.getParameter("tab");
        if (!"joined".equals(tab) && !"completed".equals(tab)) tab = "created";
        Map<String, Integer> projectCounts = new HashMap<>();
        projectCounts.put("created", counts.getCreatedCount(userId));
        projectCounts.put("joined", counts.getParticipatingCount(userId));
        projectCounts.put("completed", counts.getCompletedCount(userId));
        request.setAttribute("projectCounts", projectCounts);
        request.setAttribute("projects", dao.findByTab(userId, tab));
        request.setAttribute("activeTab", tab);
        return "/pages/project/my-projects.jsp";
    }
}
