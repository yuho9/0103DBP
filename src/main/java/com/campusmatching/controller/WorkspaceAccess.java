
package com.campusmatching.controller;

import java.io.IOException;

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

    public static Long projectId(HttpServletRequest request,
                                 HttpServletResponse response)
            throws IOException {

        String value = request.getParameter("projectId");

        if (value == null || value.isBlank()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return null;
        }

        try {
            long projectId = Long.parseLong(value);

            if (projectId <= 0) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return null;
            }

            return projectId;

        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return null;
        }
    }
}
