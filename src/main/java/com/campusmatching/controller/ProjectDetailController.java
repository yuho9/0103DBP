package com.campusmatching.controller;

import java.sql.SQLException;

import com.campusmatching.model.dao.ProjectDetailMyBatisDAO;
import com.campusmatching.model.domain.ProjectDetail;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class ProjectDetailController implements Controller {

    private static final String SESSION_USER_ID = "userId";

    private static final String VIEW =
            "/pages/project/project-detail.jsp";

    private final ProjectDetailMyBatisDAO detailDAO =
            new ProjectDetailMyBatisDAO();

    @Override
    public String execute(
            HttpServletRequest request,
            HttpServletResponse response) throws Exception {

        long projectId;

        try {
            projectId = Long.parseLong(
                    request.getParameter("projectId"));
        } catch (NumberFormatException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST);
            return null;
        }

        Long userId = null;

        HttpSession session = request.getSession(false);

        if (session != null
                && session.getAttribute(SESSION_USER_ID) != null) {

            userId = ((Number) session.getAttribute(
                    SESSION_USER_ID)).longValue();
        }

        try {

            ProjectDetail detail =
                    detailDAO.findDetail(projectId, userId);

            if (detail == null) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND);
                return null;
            }

            request.setAttribute(
                    "project", detail.getProject());

            request.setAttribute(
                    "category", detail.getCategory());

            request.setAttribute(
                    "parentCategory", detail.getParentCategory());

            request.setAttribute(
                    "tags", detail.getTags());

            request.setAttribute(
                    "activeMemberCount", detail.getActiveMemberCount());

            request.setAttribute(
                    "scrapped", detail.isScrapped());

            request.setAttribute(
                    "applied", detail.isApplied());

            return VIEW;

        } catch (SQLException e) {

            throw new ServletException(
                    "프로젝트 상세 조회 중 DB 오류", e);
        }
    }
}