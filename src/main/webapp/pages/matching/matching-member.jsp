<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<% if (request.getAttribute("matchingList") == null) {
    String requestedTab = request.getParameter("tab");
    String suffix = "?tab=received";
    response.sendRedirect(request.getContextPath() + "/matching/member"
        + ("received".equals(requestedTab) ? suffix : ""));
    return;
} %>

<% String base = request.getContextPath(); %>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>매칭관리 - 팀원 | 팀플 매칭</title>

    
    <link rel="stylesheet" href="<%= base %>/css/common.css">
    <link rel="stylesheet" href="<%= base %>/css/matching-pages.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/matching-actions.css">

    
    
    
    
</head>
<body class="matching-page layout-page" data-matching-mode="member">

    
    <jsp:include page="../common/header.jsp" />

    <main class="workspace" id="main-content">
        <aside class="sidebar" aria-label="매칭관리 사이드바">
            <p class="eyebrow">MY WORKSPACE</p>

            <div class="sidebar-section">
                <h2 class="sidebar-title">내 프로젝트</h2>
                <a class="sidebar-link" href="<%= base %>/my-projects?tab=created">생성한 프로젝트</a>
                <a class="sidebar-link" href="<%= base %>/my-projects?tab=joined">참여중 프로젝트</a>
                <a class="sidebar-link" href="<%= base %>/my-projects?tab=completed">종료된 프로젝트</a>
            </div>

            <div class="sidebar-section">
                <h2 class="sidebar-title">매칭관리</h2>
                <h3 class="sidebar-subtitle">프로젝트 운영자</h3>
                <a class="sidebar-link" href="<%= base %>/matching/leader?tab=applicants">내 프로젝트 지원자</a>
                <a class="sidebar-link" href="<%= base %>/matching/leader?tab=sent">보낸 팀원 제안</a>

                <h3 class="sidebar-subtitle">프로젝트 참여자</h3>
                <a class="sidebar-link ${activeTab eq 'applied' ? 'active' : ''}" data-side-tab="applied" href="<%= base %>/matching/member?tab=applied">지원한 프로젝트</a>
                <a class="sidebar-link ${activeTab eq 'received' ? 'active' : ''}" data-side-tab="received" href="<%= base %>/matching/member?tab=received">받은 팀원 제안</a>
            </div>
        </aside>

        <section class="workspace-main">
            <div class="workspace-inner">
                <div class="workspace-intro">
                    <span class="eyebrow">매칭관리</span>
                    <h1>팀원</h1>
                    <p>지원한 프로젝트와 받은 팀원 제안을 확인하세요.</p>
                </div>

    <nav class="tabs" aria-label="매칭관리 분류">
      <a class="tab <%= "applied".equals(request.getAttribute("activeTab")) ? "active" : "" %>" href="<%= base %>/matching/member?tab=applied">지원한 프로젝트 <span class="tab-count"><c:out value="${matchingCounts.appliedProjects}" /></span></a>
      <a class="tab <%= "received".equals(request.getAttribute("activeTab")) ? "active" : "" %>" href="<%= base %>/matching/member?tab=received">받은 팀원 제안 <span class="tab-count"><c:out value="${matchingCounts.receivedProposals}" /></span></a>
    </nav>
                <c:if test="${param.result eq 'success'}"><p class="helper-strip" role="status">처리 결과가 저장되었습니다.</p></c:if>
    <c:if test="${param.result eq 'unavailable'}"><p class="helper-strip" role="alert">처리할 수 없습니다. 이미 처리되었거나 모집 상태, 정원, 권한을 확인해 주세요.</p></c:if>
    <div class="panel-list" id="matching-list">
      <c:choose>
        <c:when test="${empty matchingList}">
          <div class="empty"><strong>${activeTab eq 'applicants' ? '내 프로젝트 지원자' : activeTab eq 'sent' ? '보낸 팀원 제안' : activeTab eq 'applied' ? '지원한 프로젝트' : '받은 팀원 제안'} 목록이 없습니다.</strong><span>새로운 활동이 등록되면 여기에서 확인할 수 있습니다.</span></div>
        </c:when>
        <c:otherwise>
          <c:forEach var="item" items="${matchingList}">
            <c:choose>
              <c:when test="${activeTab eq 'applied'}">
                <c:set var="card" value="${appliedCards[item.projectId]}" />
                <article class="data-card applied-project-card">
                  <div class="applied-thumb">
                    <div><b><c:out value="${card.category.name}" default="PROJECT" /></b>
                      <small>함께 만들어갈 다음 프로젝트</small></div>
                    <span class="applied-num">↗</span>
                  </div>
                  <div class="applied-content">
                    <div class="card-head">
                      <span class="status ${item.statusLabel eq '수락' ? 'match-accepted' : item.statusLabel eq '거절' ? 'match-rejected' : (item.statusLabel eq '대기중' or item.statusLabel eq '검토중') ? 'match-pending' : item.statusLabel eq '취소' ? 'match-canceled' : ''}"><c:out value="${item.statusLabel}" /></span>
                      <span class="small text-muted">지원일 <c:out value="${item.date}" /></span>
                    </div>
                    <h2><c:out value="${item.title}" /></h2>
                    <p class="card-meta">프로젝트 상태:
                      <c:choose>
                        <c:when test="${card.project.status eq 'RECRUITING'}">모집중</c:when>
                        <c:when test="${card.project.status eq 'IN_PROGRESS'}">진행중</c:when>
                        <c:when test="${card.project.status eq 'COMPLETED'}">성공</c:when>
                        <c:when test="${card.project.status eq 'FAILED'}">실패</c:when>
                        <c:otherwise>미정</c:otherwise>
                      </c:choose>
                    </p>
                    <p class="applied-description"><c:out value="${card.project.description}" /></p>
                    <div class="applied-tags">
                      <c:forEach var="tag" items="${card.tags}"><span><c:out value="${tag.name}" /></span></c:forEach>
                    </div>
                    <c:if test="${not empty item.message}">
                      <details class="applied-message"><summary>내 지원 메시지</summary><p><c:out value="${item.message}" /></p></details>
                    </c:if>
                    <div class="applied-foot">
                      <span>참여 <c:out value="${card.activeMemberCount}" /> / <c:out value="${card.project.maxMembers}" />명 · <c:out value="${card.project.recruitmentEnd}" /> 마감</span>
                      <a href="${pageContext.request.contextPath}/projects/detail?projectId=${item.projectId}&amp;from=applied">자세히 보기 ↗</a>
                    </div>
                  </div>
                </article>
              </c:when>
              <c:otherwise>
            <article class="data-card matching-card">
              <div>
                <div class="card-head"><span class="status ${item.statusLabel eq '수락' ? 'match-accepted' : item.statusLabel eq '거절' ? 'match-rejected' : item.statusLabel eq '대기중' ? 'match-pending' : item.statusLabel eq '취소' ? 'match-canceled' : ''}"><c:out value="${item.statusLabel}" /></span>
                  <span class="small text-muted"><c:out value="${item.date}" /></span></div>
                <h2><c:out value="${item.title}" /></h2>
                <p class="card-meta">${activeTab eq 'applicants' ? '지원자' : activeTab eq 'sent' ? '제안 대상' : activeTab eq 'applied' ? '프로젝트 운영자' : '제안한 운영자'}: <c:out value="${item.userName}" /></p>
                <div class="card-detail">
                  <c:choose><c:when test="${not empty item.message}"><c:out value="${item.message}" /></c:when><c:otherwise>작성된 메시지가 없습니다.</c:otherwise></c:choose>
                </div>
                <c:if test="${item.actionable}">
                  <form class="card-actions" method="post" action="${pageContext.request.contextPath}/matching/member" onsubmit="return confirm('선택한 내용으로 처리하시겠습니까?');">
                    <input type="hidden" name="tab" value="${activeTab}">
                    <input type="hidden" name="id" value="${item.id}">
                    <input type="hidden" name="projectId" value="${item.projectId}">
                    <input type="hidden" name="token" value="${sessionScope.matchingToken}">
                    <button type="submit" name="decision" value="ACCEPTED" class="btn primary small">수락</button>
                    <button type="submit" name="decision" value="REJECTED" class="btn danger small">거절</button>
                  </form>
                </c:if>
                <c:if test="${not item.actionable}">
                  <p class="status-note"><c:choose>
                    <c:when test="${item.status eq 'ACCEPTED'}">수락 완료된 항목입니다.</c:when>
                    <c:when test="${item.status eq 'REJECTED'}">거절 처리된 항목입니다.</c:when>
                    <c:when test="${item.status eq 'CANCELED'}">취소된 항목입니다.</c:when>
                    <c:when test="${activeTab eq 'applicants' or activeTab eq 'received'}">현재 처리할 수 없는 요청입니다.</c:when>
                    <c:otherwise>상대방의 답변을 기다리고 있습니다.</c:otherwise>
                  </c:choose></p>
                </c:if>
              </div>
              <div class="matching-person"><h3>${activeTab eq 'applicants' ? '지원자 정보' : activeTab eq 'sent' ? '제안받은 팀원' : activeTab eq 'applied' ? '프로젝트 정보' : '운영자 정보'}</h3><p class="person-name"><c:out value="${item.userName}" /></p><p><c:out value="${item.skills}" default="등록된 기술 없음" /></p><c:if test="${not empty item.position}"><p class="card-footnote"><c:out value="${item.position}" /></p></c:if></div>
            </article>
              </c:otherwise>
            </c:choose>
          </c:forEach>
        </c:otherwise>
      </c:choose>
    </div>
                <div class="helper-strip">프로젝트 지원 결과를 확인하고 받은 팀원 제안에 수락 또는 거절로 답변할 수 있습니다.</div>
            </div>
        </section>
    </main>

    <jsp:include page="../common/footer.jsp" />
</body>
</html>
