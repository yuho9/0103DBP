package com.campusmatching.controller;

import com.campusmatching.model.dao.ProjectApplyDAO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class ProjectApplyController implements Controller {

    private final ProjectApplyDAO applyDAO = new ProjectApplyDAO();

    @Override
    public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession(false);
        if (session == null || !(session.getAttribute("userId") instanceof Long)) {
            return "redirect:/login";
        }

        long userId = (Long) session.getAttribute("userId");
        long projectId;
        try {
            projectId = Long.parseLong(request.getParameter("projectId"));
            if (projectId <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException | NullPointerException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return null;
        }

        if ("GET".equalsIgnoreCase(request.getMethod())) {
            request.setAttribute("portfolios", applyDAO.findPortfoliosByOwner(userId));
            Object completedProjectId = session.getAttribute("applicationCompletedProjectId");
            if (completedProjectId instanceof Long && (Long) completedProjectId == projectId) {
                request.setAttribute("applicationSuccess", true);
                session.removeAttribute("applicationCompletedProjectId");
            }
            request.setAttribute("projectId", projectId);
            return "/pages/project/projectApply.jsp";
        }

        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return null;
        }

        try {
            long portfolioId = Long.parseLong(request.getParameter("portfolioId"));
            if (portfolioId <= 0) {
                throw new IllegalArgumentException("제출할 포트폴리오를 선택해 주세요.");
            }
            String message = request.getParameter("applicationMessage");
            applyDAO.submit(projectId, userId, portfolioId, message);
            session.setAttribute("applicationCompletedProjectId", projectId);
            return "redirect:/projects/apply?projectId=" + projectId;
        } catch (NumberFormatException | NullPointerException e) {
            request.setAttribute("formError", "제출할 포트폴리오를 선택해 주세요.");
        } catch (IllegalArgumentException e) {
            request.setAttribute("formError", e.getMessage());
        }

        request.setAttribute("projectId", projectId);
        request.setAttribute("submittedPortfolioId", request.getParameter("portfolioId"));
        request.setAttribute("submittedMessage", request.getParameter("applicationMessage"));
        request.setAttribute("portfolios", applyDAO.findPortfoliosByOwner(userId));
        return "/pages/project/projectApply.jsp";
    }
}
