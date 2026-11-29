
package com.campusmatching.controller;

import java.io.IOException;
import java.sql.SQLException;

import com.campusmatching.model.dao.TeamProposalDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class TeamProposalController implements Controller {

    private final TeamProposalDAO dao = new TeamProposalDAO();

    @Override
    public String execute(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);

        if (session == null || !(session.getAttribute("userId") instanceof Long)) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "로그인이 필요합니다.");
            return null;
        }

        long userId = (Long) session.getAttribute("userId");

        String portfolioIdValue = request.getParameter("portfolioId");

        if (portfolioIdValue == null || !portfolioIdValue.matches("[1-9][0-9]*")) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "잘못된 포트폴리오 ID입니다.");
            return null;
        }

        long portfolioId;

        try {
            portfolioId = Long.parseLong(portfolioIdValue);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "잘못된 포트폴리오 ID입니다.");
            return null;
        }

        request.setAttribute("portfolioId", portfolioId);

        if ("POST".equalsIgnoreCase(request.getMethod())) {
            return handlePost(request, userId, portfolioId);
        }

        try {
            request.setAttribute("myProjects", dao.findMyProjects(userId));
        } catch (SQLException e) {
            throw new ServletException("프로젝트 목록 조회 중 오류가 발생했습니다.", e);
        }

        return "/pages/matching/teamProposal.jsp";
    }

    private String handlePost(HttpServletRequest request,
                              long userId, long portfolioId)
            throws ServletException {

        String projectIdValue = request.getParameter("projectId");
        String message = request.getParameter("proposalMessage");

        request.setAttribute("selectedProjectId", projectIdValue);
        request.setAttribute("submittedMessage", message);

        try {
            if (projectIdValue == null || !projectIdValue.matches("[1-9][0-9]*")) {
                throw new IllegalArgumentException("제안할 프로젝트를 선택해주세요.");
            }

            long projectId = Long.parseLong(projectIdValue);

            dao.submit(userId, projectId, portfolioId, message);

            request.setAttribute("proposalSuccess", true);
            request.removeAttribute("submittedMessage");

        } catch (IllegalArgumentException e) {

            request.setAttribute("formError", e.getMessage());

        } catch (SQLException e) {

            if (e.getErrorCode() == 1) {
                request.setAttribute("formError", "이미 해당 회원에게 보낸 제안이 있습니다.");
            } else {
                throw new ServletException("팀원 제안 저장 중 오류가 발생했습니다.", e);
            }
        }

        try {
            request.setAttribute("myProjects", dao.findMyProjects(userId));
        } catch (SQLException e) {
            throw new ServletException("프로젝트 목록 조회 중 오류가 발생했습니다.", e);
        }

        return "/pages/matching/teamProposal.jsp";
    }
}
