
package com.campusmatching.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public final class WorkspaceAccess {

    private WorkspaceAccess() {
    }

    public static Long loginUserId(HttpServletRequest request) {

        if (request == null) {
            return null;
        }

        HttpSession session = request.getSession(false);

        if (session == null) {
            return null;
        }

        Object userId = session.getAttribute("userId");

        if (userId instanceof Long) {
            return (Long) userId;
        }

        return null;
    }

    /** URL의 projectId 값을 안전하게 읽는다. */
    public static Long projectId(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String raw = request.getParameter("projectId");
        try {
            long value = Long.parseLong(raw);
            if (value > 0) return value;
        } catch (NumberFormatException ignored) {
            // Missing/invalid projectId handled below.
        }
        response.sendError(HttpServletResponse.SC_BAD_REQUEST, "프로젝트 번호가 올바르지 않습니다.");
        return null;
    }

    /** Keep compatibility with other workspace controllers. */
    public static boolean onlyGetOrPost(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String method = request.getMethod();
        if ("GET".equalsIgnoreCase(method) || "POST".equalsIgnoreCase(method)) return true;
        response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
        return false;
    }
}
