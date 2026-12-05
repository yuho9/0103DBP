<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- 직접 JSP로 접근하면 컨트롤러 경유로 다시 요청 --%>
<% if (request.getAttribute("projects") == null) {
    String tab = request.getParameter("tab");
    response.sendRedirect(request.getContextPath() + "/my-projects"
        + ("joined".equals(tab) || "completed".equals(tab) ? "?tab=" + tab : ""));
    return;
} %>
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>내 프로젝트 | 팀플 매칭</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/common.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/matching-pages.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/matching-actions.css">
</head>
<body class="matching-page layout-page">
<jsp:include page="../common/header.jsp" />
<main class="workspace">
<aside class="sidebar" aria-label="내 프로젝트 사이드바">
<p class="eyebrow">MY WORKSPACE</p>
<div class="sidebar-section"><h2 class="sidebar-title">내 프로젝트</h2>
  <a class="sidebar-link ${activeTab eq 'created' ? 'active' : ''}" href="${pageContext.request.contextPath}/my-projects?tab=created">생성한 프로젝트</a>
  <a class="sidebar-link ${activeTab eq 'joined' ? 'active' : ''}" href="${pageContext.request.contextPath}/my-projects?tab=joined">참여중 프로젝트</a>
  <a class="sidebar-link ${activeTab eq 'completed' ? 'active' : ''}" href="${pageContext.request.contextPath}/my-projects?tab=completed">종료된 프로젝트</a>
</div>
<div class="sidebar-section"><h2 class="sidebar-title">매칭관리</h2>
  <a class="sidebar-link" href="${pageContext.request.contextPath}/matching/leader">프로젝트 운영자</a>
  <a class="sidebar-link" href="${pageContext.request.contextPath}/matching/member">프로젝트 참여자</a>
</div>
</aside>
<section class="workspace-main"><div class="workspace-inner">
  <div class="workspace-intro"><span class="eyebrow">내 프로젝트</span><h1>내 프로젝트</h1>
  <p>생성한 프로젝트와 참여 현황, 종료된 프로젝트를 한눈에 확인하세요.</p>
  <div class="project-create-row">
    <a class="btn btn-primary" href="${pageContext.request.contextPath}/projects/new">+ 프로젝트 만들기</a>
  </div></div>
  <nav class="tabs" aria-label="내 프로젝트 분류">
    <a class="tab ${activeTab eq 'created' ? 'active' : ''}" href="${pageContext.request.contextPath}/my-projects?tab=created">생성한 <span class="tab-count"><c:out value="${projectCounts.created}" /></span></a>
    <a class="tab ${activeTab eq 'joined' ? 'active' : ''}" href="${pageContext.request.contextPath}/my-projects?tab=joined">참여중 <span class="tab-count"><c:out value="${projectCounts.joined}" /></span></a>
    <a class="tab ${activeTab eq 'completed' ? 'active' : ''}" href="${pageContext.request.contextPath}/my-projects?tab=completed">종료된 <span class="tab-count"><c:out value="${projectCounts.completed}" /></span></a>
  </nav>
  <c:if test="${param.result eq 'delete'}"><p class="helper-strip" role="status">프로젝트가 삭제되었습니다.</p></c:if>
  <c:if test="${param.result eq 'start'}"><p class="helper-strip" role="status">프로젝트가 시작되었습니다.</p></c:if>
  <c:if test="${param.result eq 'success' or param.result eq 'failure'}"><p class="helper-strip" role="status">프로젝트 상태가 저장되었습니다.</p></c:if>
  <c:if test="${param.result eq 'unavailable'}"><p class="helper-strip" role="alert">처리할 수 없습니다. 프로젝트 상태, 권한, 미처리 지원·제안 또는 연결된 기록을 확인하세요.</p></c:if>
  <div class="panel-list" id="project-list">
    <c:choose>
      <c:when test="${empty projects}">
        <div class="empty"><strong>${activeTab eq 'created' ? '생성한' : activeTab eq 'joined' ? '참여중' : '종료된'} 프로젝트가 없습니다.</strong><span>관련 프로젝트가 생기면 이곳에서 확인할 수 있어요.</span></div>
      </c:when>
      <c:otherwise>
        <c:forEach var="p" items="${projects}">
          <article class="data-card ${activeTab eq 'joined' ? 'clickable-project' : ''}">
            <c:set var="projectStatusLabel" value="${p.statusLabel}" />
            <c:set var="projectStatusClass" value="${(projectStatusLabel eq '성공' or projectStatusLabel eq '진행중') ? 'status-achieved' : projectStatusLabel eq '실패' ? 'status-failed' : (projectStatusLabel eq '모집중' or projectStatusLabel eq '모집 중') ? 'status-recruiting' : ''}" />
            <div class="card-head"><span class="status ${projectStatusClass}"><c:out value="${projectStatusLabel}" /></span>
              <span class="small text-muted">프로젝트 · <c:out value="${p.projectId}" /></span></div>
            <div class="project-title-row"><h2><c:out value="${p.title}" /></h2>
              <c:if test="${p.leader}"><span class="leader-badge" title="내가 운영하는 프로젝트">👑 팀장</span></c:if></div>
            <p class="card-subtext"><c:out value="${p.description}" /></p>
            <p class="card-footnote">기간: <c:out value="${p.startDate}" /> ~ <c:out value="${p.endDate}" /></p>
            <c:if test="${activeTab eq 'joined'}">
              <div class="progress-row"><span>프로젝트 진행 현황</span><strong><c:out value="${p.progress}" />%</strong></div>
              <div class="progress-track" role="progressbar" aria-label="프로젝트 진행률" aria-valuemin="0" aria-valuemax="100" aria-valuenow="${p.progress}"><div class="progress-fill" style="width:${p.progress}%"></div></div>
              <a class="dashboard-link" href="${pageContext.request.contextPath}/myproject/dashboard?projectId=${p.projectId}" aria-label="${p.title} 대시보드 이동"></a>
            </c:if>
            <c:if test="${activeTab eq 'created' and p.leader}">
              <div class="card-actions">
                <c:choose>
                  <c:when test="${p.editable}"><a class="btn small" href="${pageContext.request.contextPath}/projects/edit?id=${p.projectId}">수정하기</a></c:when>
                  <c:otherwise><button class="btn small" type="button" disabled>수정하기</button></c:otherwise>
                </c:choose>
                <form method="post" action="${pageContext.request.contextPath}/my-projects" onsubmit="return confirm('프로젝트를 삭제하시겠습니까? 복구할 수 없습니다.');">
                  <input type="hidden" name="projectId" value="${p.projectId}">
                  <input type="hidden" name="token" value="${sessionScope.myProjectsToken}">
                  <c:choose>
                    <c:when test="${p.deletable}"><button class="btn danger small" type="submit" name="action" value="delete">삭제하기</button></c:when>
                    <c:otherwise><button class="btn danger small" type="button" disabled>삭제하기</button></c:otherwise>
                  </c:choose>
                </form>
              </div>
            </c:if>
            <c:if test="${activeTab eq 'created' and p.startable}">
              <form class="card-actions" method="post"
                    action="${pageContext.request.contextPath}/my-projects"
                    onsubmit="return confirm('현재 인원으로 프로젝트를 시작하시겠습니까? 시작하면 추가 모집이 종료됩니다.');">
                <input type="hidden" name="projectId" value="${p.projectId}">
                <input type="hidden" name="token" value="${sessionScope.myProjectsToken}">
                <input type="hidden" name="tab" value="${activeTab}">
                <button class="btn btn-primary small" type="submit" name="action" value="start">프로젝트 시작하기</button>
              </form>
            </c:if>
            <c:if test="${p.resultEditable}">
              <form class="card-actions project-result-form" method="post"
                    action="${pageContext.request.contextPath}/my-projects"
                    onsubmit="return confirm('선택한 종료 결과로 저장하시겠습니까?');">
                <input type="hidden" name="projectId" value="${p.projectId}">
                <input type="hidden" name="token" value="${sessionScope.myProjectsToken}">
                <input type="hidden" name="tab" value="${activeTab}">
                <label>종료 결과</label>
                <button class="btn small result-success" type="submit" name="action" value="success" ${p.status eq 'COMPLETED' ? 'disabled' : ''}>성공</button>
                <button class="btn small result-failure" type="submit" name="action" value="failure" ${p.status eq 'FAILED' ? 'disabled' : ''}>실패</button>
              </form>
            </c:if>
            <c:if test="${activeTab eq 'completed'}">
              <div class="card-detail">종료된 프로젝트는 참여중 목록에서 제외됩니다.</div>
            </c:if>
          </article>
        </c:forEach>
      </c:otherwise>
    </c:choose>
  </div>
  <div class="helper-strip">모집 정원을 충족하거나 팀장이 직접 시작하면 참여중 목록에 표시됩니다. 팀장이 성공 또는 실패를 선택하면 종료된 목록으로 이동합니다.</div>
</div></section>
</main>
<jsp:include page="../common/footer.jsp" />
</body>
</html>
