
package com.campusmatching.controller;

import java.util.List;

import com.campusmatching.model.dao.DashboardStatsDAO;
import com.campusmatching.model.dao.TodoDAO;
import com.campusmatching.model.dao.WorkspaceAccessDAO;
import com.campusmatching.model.dao.WorkspaceProjectDAO;
import com.campusmatching.model.domain.DashboardStats;
import com.campusmatching.model.domain.Todo;
import com.campusmatching.model.domain.WorkspaceProject;
import com.campusmatching.model.dao.HomeRecommendationDAO;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** 메인 상단 영역만 담당. 추천 영역은 기존 구현을 유지한다. */
public class HomeController implements Controller {

    private final WorkspaceProjectDAO projectDAO = new WorkspaceProjectDAO();

    private final WorkspaceAccessDAO accessDAO = new WorkspaceAccessDAO();

    private final DashboardStatsDAO statsDAO = new DashboardStatsDAO();

    private final TodoDAO todoDAO = new TodoDAO();

    //(유호연) 추천 기능
    private final HomeRecommendationDAO recommendationDAO =
            new HomeRecommendationDAO();

    @Override
    public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {

        if (!"GET".equalsIgnoreCase(request.getMethod())) {
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return null;
        }

        Long userId = WorkspaceAccess.loginUserId(request);

        if (userId != null) {

            WorkspaceProject project = projectDAO.findLatestMine(userId);

            if (project != null) {

                Long memberId = accessDAO.findActiveMemberId(project.getProjectId(), userId);

                List<Todo> todos = memberId == null
                        ? List.of()
                        : todoDAO.findByMemberId(memberId);

                long remaining = todos.stream().filter(todo -> !todo.isCompleted()).count();

                DashboardStats stats = statsDAO.findByProjectId(project.getProjectId());

                request.setAttribute("homeProject", project);
                request.setAttribute("homeProjectId", project.getProjectId());
                request.setAttribute("homeDashboardStats", stats);
                request.setAttribute("homeRemainingTodoCount", remaining);
            }
        }

        //(유호연) 추천기능
        request.setAttribute(
                "recommendedProjects",
                recommendationDAO.recommendProjects(userId, 3)
        );

        request.setAttribute(
                "recommendedMembers",
                recommendationDAO.recommendMembers(userId, 3)
        );

        return "/pages/common/index.jsp";
    }
}
