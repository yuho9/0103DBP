<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="fn" uri="jakarta.tags.functions"%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>팀플 매칭</title>
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/common.css">
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/workspace.css">
<style>
/* 로그인 전 소개 영역과 로그인 후 프로젝트 영역: 좌우 여백을 둔 동일한 최대 폭 */
.home:not(.home--with-project) {
	width: calc(100% - 48px);
	max-width: 1120px;
	margin: 32px auto 48px;
	padding: 0;
}
/* 추천 영역은 팀원이 맡은 기존 너비를 유지 */
.home:not(.home--with-project)>section:not(.hero) {
	width: 100%;
	max-width: 1072px;
	margin-left: auto;
	margin-right: auto;
}
@media ( max-width : 580px) {
	.home:not(.home--with-project) {
		width: calc(100% - 28px);
		margin: 18px auto 28px;
	}
}
/* 기존 프로젝트 컬러: 버건디 #570C28, 크림 #F7F5F2, 웜그레이 */
.home.home--with-project {
	width: calc(100% - 48px);
	max-width: 1120px;
	margin: 32px auto 48px;
	padding: 0;
}
.home--with-project .home-project-panel {
	--home-wine: var(--burgundy, #570C28);
	--home-cream: var(--cream, #F7F5F2);
	width: 100%;
	min-width: 0;
	margin: 0;
	padding: clamp(20px, 2.5vw, 34px);
	border: 1px solid #e8ddd9;
	border-radius: 18px;
	background: radial-gradient(circle at 96% 0%, rgba(87, 12, 40, .09),
		transparent 33%),
		linear-gradient(135deg, #fff 0%, #fff 63%, #fcf8f6 100%);
	box-shadow: 0 12px 38px rgba(70, 38, 43, .055);
	overflow: hidden;
}
/* 프로젝트명과 이동 버튼을 한 행에 배치하고 여백을 축소 */
.home--with-project .home-project-heading {
	margin-bottom: 16px;
}
.home--with-project .home-project-title-row {
	display: flex;
	align-items: center;
	justify-content: space-between;
	flex-wrap: wrap;
	gap: 12px 20px;
	margin-bottom: 6px;
}
.home--with-project .home-project-title-row h1 {
	display: flex;
	align-items: center;
	gap: 12px;
	min-width: 0;
	margin: 0;
	color: var(--home-wine);
}
.home--with-project .home-project-title-row h1::before {
	content: '';
	width: 11px;
	height: 11px;
	flex: 0 0 11px;
	border-radius: 50%;
	background: var(--home-wine);
	box-shadow: 0 0 0 5px #f3e8eb;
}
.home--with-project .home-project-action {
	display: inline-flex;
	align-items: center;
	justify-content: center;
	padding: 12px 18px;
	background: var(--home-wine);
	color: #fff;
	border: 1px solid var(--home-wine);
	border-radius: 9px;
	font-size: 13px;
	font-weight: 700;
	white-space: nowrap;
	transition: background .18s, transform .18s, box-shadow .18s;
}
.home--with-project .home-project-action:hover {
	background: var(--burgundy-hover, #75183C);
	color: #fff;
	transform: translateY(-2px);
	box-shadow: 0 7px 15px rgba(87, 12, 40, .17);
	text-decoration: none;
}
.home--with-project .home-project-action:focus-visible,
	.home--with-project .home-mini-link:focus-visible {
	outline: 3px solid #b67a90;
	outline-offset: 3px;
}
.home--with-project .home-project-heading h1 {
	margin: 0;
	color: var(--home-wine);
	font-size: clamp(25px, 2.65vw, 37px);
	line-height: 1.35;
	overflow-wrap: anywhere;
}
.home--with-project .home-project-heading p {
	margin: 0;
	font-size: 14px;
	line-height: 1.8;
	overflow-wrap: anywhere;
}
.home--with-project .home-progress-card {
	padding: clamp(16px, 1.8vw, 22px);
	margin-bottom: 12px;
	border: 1px solid #eadde1;
	border-radius: 13px;
	background: rgba(255, 255, 255, .88);
}
.home--with-project .home-progress-top {
	display: flex;
	align-items: baseline;
	justify-content: space-between;
	gap: 12px;
	margin-bottom: 12px;
}
.home--with-project .home-progress-top span {
	font-weight: 700;
	font-size: 15px;
}
.home--with-project .home-progress-top strong {
	color: var(--home-wine);
	font-size: 30px;
	line-height: 1;
}
.home--with-project .home-main-progress {
	display: block;
	width: 100%;
	height: 13px;
	appearance: none;
	-webkit-appearance: none;
	border: 0;
	border-radius: 99px;
	overflow: hidden;
	background: #eee6e6;
	accent-color: var(--home-wine);
}
.home--with-project .home-main-progress::-webkit-progress-bar {
	background: #eee6e6;
	border-radius: 99px;
}
.home--with-project .home-main-progress::-webkit-progress-value {
	background: var(--home-wine);
	border-radius: 99px;
}
.home--with-project .home-main-progress::-moz-progress-bar {
	background: var(--home-wine);
	border-radius: 99px;
}
.home--with-project .home-progress-desc {
	display: block;
	margin-top: 10px;
	color: #81786F;
	font-size: 12px;
}
.home--with-project .home-project-summary {
	display: grid;
	grid-template-columns: repeat(2, minmax(0, 1fr));
	gap: 12px;
}
.home--with-project .home-summary-card {
	min-width: 0;
	padding: 16px 18px;
	background: var(--home-cream);
	border: 1px solid #ece4de;
	border-radius: 12px;
	transition: transform .18s, border-color .18s, box-shadow .18s;
}
.home--with-project .home-summary-card:hover {
	transform: translateY(-3px);
	border-color: #c7a5b1;
	box-shadow: 0 8px 20px rgba(70, 38, 43, .07);
}
.home--with-project .home-summary-label {
	display: block;
	margin-bottom: 10px;
	font-size: 13px;
	color: #6f6662;
}
.home--with-project .home-summary-number {
	display: block;
	margin-bottom: 5px;
	font-size: clamp(20px, 2vw, 27px);
	line-height: 1.3;
	font-weight: 800;
	color: var(--home-wine);
	overflow-wrap: anywhere;
}
.home--with-project .home-summary-caption {
	display: block;
	font-size: 12px;
	color: #81786F;
}
.home--with-project .home-next-schedule {
	display: flex;
	align-items: center;
	justify-content: space-between;
	gap: 16px;
	margin-top: 12px;
	padding: 14px 18px;
	border: 1px solid #ece4de;
	border-radius: 12px;
	background: #fff;
}
.home--with-project .home-next-icon {
	display: inline-grid;
	width: 40px;
	height: 40px;
	place-items: center;
	flex: none;
	border-radius: 11px;
	background: #f4e9ed;
	color: var(--home-wine);
	font-size: 19px;
}
.home--with-project .home-next-detail {
	flex: 1;
	min-width: 0;
}
.home--with-project .home-next-label {
	display: block;
	color: #81786F;
	font-size: 12px;
}
.home--with-project .home-next-title {
	display: block;
	margin-top: 3px;
	font-size: 14px;
	font-weight: 700;
	overflow-wrap: anywhere;
}
.home--with-project .home-next-time {
	display: block;
	margin-top: 3px;
	font-size: 12px;
	color: #81786F;
	overflow-wrap: anywhere;
}
.home--with-project .home-mini-link {
	flex: none;
	font-size: 12px;
	color: var(--home-wine);
	font-weight: 700;
}
@media ( max-width : 580px) {
	.home.home--with-project {
		width: calc(100% - 28px);
		margin: 18px auto 28px;
	}
	.home--with-project .home-project-panel {
		padding: 20px 17px;
	}
	.home--with-project .home-project-title-row {
		align-items: flex-start;
	}
	.home--with-project .home-project-action {
		width: auto;
	}
	.home--with-project .home-project-summary {
		grid-template-columns: 1fr;
		gap: 10px;
	}
	.home--with-project .home-next-schedule {
		flex-wrap: wrap;
	}
	.home--with-project .home-mini-link {
		margin-left: 56px;
	}
}
@media ( prefers-reduced-motion : reduce) {
	.home--with-project .home-summary-card, .home--with-project .home-project-action
		{
		transition: none;
	}
	.home--with-project .home-summary-card:hover, .home--with-project .home-project-action:hover
		{
		transform: none;
	}
}

/* 홈 추천 카드: 프로젝트/팀원 탐색 카드 모양 및 기능 */
.home-recommend-projects, .home-recommend-members { margin-top: 36px; }
.home-recommend-projects .home-rec-grid, .home-recommend-members .home-rec-grid {
    display: grid; grid-template-columns: repeat(3,minmax(0,1fr)); gap: 18px; margin-top: 16px;
}
.home-rec-card { background: #fff; border: 1px solid #e9e1da; border-radius: 17px; padding: 20px;
    min-width: 0; display: flex; flex-direction: column; min-height: 280px; box-sizing: border-box; }
.home-rec-project-card { cursor: pointer; }
.home-rec-project-card:focus-visible { outline: 3px solid #9a566f; outline-offset: 3px; }
.home-rec-thumb { background:#eeece9; border-radius: 10px; padding: 16px 18px; min-height: 76px;
    display:flex; align-items:center; justify-content:space-between; gap: 8px; margin-bottom: 18px; }
.home-rec-thumb b, .home-rec-thumb small { display:block; }
.home-rec-thumb b { font-size: 13px; }
.home-rec-thumb small { color:#8f847d; font-size:11px; margin-top:4px; }
.home-rec-number { font-size:28px; font-weight:900; color:#570c28; white-space:nowrap; }
.home-rec-top { display:flex; justify-content:space-between; align-items:center; margin-bottom: 10px; }
.home-rec-pill { color:#8a3450; background:#f5e6eb; padding:5px 10px; border-radius:100px; font-size:12px; }
.home-rec-scrap { width:34px; height:34px; padding:0; border:1px solid #e8ddd9; border-radius:50%; background:#fff;
    display:flex; align-items:center; justify-content:center; cursor:pointer; flex:none; }
.home-rec-card h3 { margin:0 0 6px; font-size:17px; line-height:1.5; }
.home-rec-card h3 a { color:inherit; text-decoration:none; }
.home-rec-card h3 a:hover, .home-rec-foot a:hover { text-decoration:underline; }
.home-rec-description { color:#81786f; font-size:13px; line-height:1.6; margin:0 0 10px;
    overflow:hidden; display:-webkit-box; -webkit-line-clamp:3; -webkit-box-orient:vertical; }
.home-rec-tags { display:flex; flex-wrap:wrap; gap:6px; min-height:24px; margin-top:10px; margin-bottom:14px; }
.home-rec-tag { padding:5px 9px; background:#eeece9; border-radius:5px; color:#594c48; font-size:11px; }
.home-rec-foot { display:flex; justify-content:space-between; align-items:center; gap:8px; margin-top:auto;
    padding-top:13px; border-top:1px solid #eee5df; font-size:11px; color:#8b817b; }
.home-rec-foot a { color:#1e1718; text-decoration:none; font-weight:700; font-size:12px; white-space:nowrap; }
.home-rec-member-head { display:flex; align-items:center; gap:10px; }
.home-rec-avatar { width:39px; height:39px; border-radius:50%; background:#efede9; display:flex; align-items:center;
    justify-content:center; font-size:14px; font-weight:700; color:#570c28; flex:none; }
.home-rec-who { display:flex; flex-direction:column; flex:1; min-width:0; gap:3px; }
.home-rec-who b { font-size:15px; }
.home-rec-who small { font-size:11px; color:#8b817b; }
.home-rec-intro { font-size:13px; margin:17px 0 0; line-height:1.5; min-height:30px; }
.home-rec-portfolio { background:#eeece9; border-radius:11px; padding:13px 14px; margin-top:auto; margin-bottom:14px;
    display:flex; flex-direction:column; gap:4px; }
.home-rec-portfolio small { color:#8f847d; font-size:10px; }
.home-rec-portfolio b { font-size:12px; }
.home-rec-actions { display:flex; gap:8px; margin-top: auto; }
.home-rec-btn { border-radius:9px; text-align:center; text-decoration:none; font-size:12px; font-weight:700;
    padding:11px 5px; flex:1; min-width:0; box-sizing:border-box; }
.home-rec-btn-outline { border:1px solid #e6dbd6; color:#570c28; background:#fff; }
.home-rec-btn-primary { background:#570c28; color:#fff; border:1px solid #570c28; }
.home-rec-disabled { color:#908785; cursor:default; }
.home-rec-note { color:#8f847d; font-size:12px; margin-top:18px; }
@media(max-width:850px){.home-recommend-projects .home-rec-grid,.home-recommend-members .home-rec-grid{grid-template-columns:repeat(2,minmax(0,1fr));}}
@media(max-width:580px){.home-recommend-projects .home-rec-grid,.home-recommend-members .home-rec-grid{grid-template-columns:1fr;}}
</style>
</head>
<body>
	<%@ include file="/pages/common/header.jsp"%>
	<%
	boolean hasProject = request.getAttribute("homeProject") != null;
	%>
	<main class="home<%=hasProject ? " home--with-project" : ""%>">
		<%
		if (!hasProject) {
		%>
		<section class="hero">
			<div>
				<small>FIND YOUR BEST TEAM</small>
				<h1>
					좋은 팀과,<br>더 좋은 프로젝트를.
				</h1>
				<p>함께할 사람을 찾고, 나만의 경험을 쌓아보세요.</p>
				<a class="btn light"
					href="${pageContext.request.contextPath}/pages/project/project-list.jsp">프로젝트
					둘러보기 ↗</a> <a class="btn outline"
					href="${pageContext.request.contextPath}/pages/portfolio/member-list.jsp">팀원
					둘러보기</a>
			</div>
			<div class="hero-art" aria-hidden="true">✓</div>
		</section>
		<%
		} else {
		%>
		<section class="panel home-project-panel" aria-label="내 최근 프로젝트">
			<div class="home-project-heading">
				<div class="home-project-title-row">
					<h1>
						<c:out value="${homeProject.title}" />
					</h1>
					<a class="home-project-action"
						href="${pageContext.request.contextPath}/myproject/dashboard?projectId=${homeProjectId}">작업
						공간으로 이동 ↗</a>
				</div>
				<p class="muted">
					<c:out value="${homeProject.description}" default="프로젝트 설명이 없습니다." />
				</p>
			</div>
			<div class="home-progress-card">
				<div class="home-progress-top">
					<span>프로젝트 진행률</span> <strong><c:out
							value="${homeDashboardStats.missionProgressPercent}" />%</strong>
				</div>
				<progress class="home-main-progress"
					value="${homeDashboardStats.missionProgressPercent}" max="100"
					aria-label="팀 미션 승인 완료율"></progress>
				<small class="home-progress-desc">팀 미션 <c:out
						value="${homeDashboardStats.missionCount}" />개 중 <c:out
						value="${homeDashboardStats.completedMissionCount}" />개 승인 완료
				</small>
			</div>
			<div class="home-project-summary">
				<div class="home-summary-card">
					<span class="home-summary-label">✓ 팀 미션</span> <strong
						class="home-summary-number"><c:out
							value="${homeDashboardStats.completedMissionCount}" /> / <c:out
							value="${homeDashboardStats.missionCount}" /></strong> <small
						class="home-summary-caption">승인 완료 / 전체 미션</small>
				</div>
				<div class="home-summary-card">
					<span class="home-summary-label">▤ 나의 남은 할 일</span> <strong
						class="home-summary-number"><c:out
							value="${homeRemainingTodoCount}" />개</strong> <small
						class="home-summary-caption">아직 완료하지 않은 개인 TODO</small>
				</div>
			</div>
			<div class="home-next-schedule">
				<span class="home-next-icon" aria-hidden="true">▦</span>
				<div class="home-next-detail">
					<span class="home-next-label">다가오는 팀 일정</span>
					<c:choose>
						<c:when test="${homeDashboardStats.hasUpcomingSchedule}">
							<strong class="home-next-title"><c:out
									value="${homeDashboardStats.nextSchedule.title}" /></strong>
							<span class="home-next-time"><c:out
									value="${homeDashboardStats.nextSchedule.whenText}" /></span>
						</c:when>
						<c:otherwise>
							<strong class="home-next-title">예정된 팀 일정이 없습니다.</strong>
						</c:otherwise>
					</c:choose>
				</div>
				<a class="home-mini-link"
					href="${pageContext.request.contextPath}/myproject/schedule?projectId=${homeProjectId}">일정
					보기 ↗</a>
			</div>
		</section>
		<%
		}
		%>
<section class="recommend-section home-recommend-projects" aria-label="프로젝트 추천">
    <div class="section-head">
        <div>
            <h2>프로젝트 추천</h2>
            <p class="muted">관심 분야와 어울리는 프로젝트를 만나보세요.</p>
        </div>
        <a href="${pageContext.request.contextPath}/projects">전체 보기 ↗</a>
    </div>
    <div class="home-rec-grid">
        <c:forEach var="p" items="${recommendedProjects}" varStatus="loop">
            <article class="home-rec-card home-rec-project-card" tabindex="0" role="link"
                     data-href="${pageContext.request.contextPath}/projects/detail?projectId=${p.projectId}"
                     aria-label="프로젝트 상세 보기: ${fn:escapeXml(p.title)}">
                <div class="home-rec-thumb">
                    <div>
                        <b><c:out value="${empty p.categoryName ? 'PROJECT' : p.categoryName}" /></b>
                        <small>함께 만들어갈 다음 프로젝트</small>
                    </div>
                    <span class="home-rec-number"><c:if test="${loop.index + 1 lt 10}">0</c:if>${loop.index + 1} ↗</span>
                </div>
                <div class="home-rec-top">
                    <span class="home-rec-pill">모집 중</span>
                    <form method="post" action="${pageContext.request.contextPath}/projects/scrap">
                        <input type="hidden" name="projectId" value="${p.projectId}" />
                        <button type="submit" class="home-rec-scrap${p.scrapped ? ' on' : ''}"
                                aria-label="프로젝트 스크랩${p.scrapped ? ' 해제' : ''}">
                            <c:choose>
                                <c:when test="${p.scrapped}">
                                    <img src="${pageContext.request.contextPath}/assets/star.png" alt="" width="18" height="18" />
                                </c:when>
                                <c:otherwise>
                                    <img src="${pageContext.request.contextPath}/assets/star-outline.png" alt="" width="18" height="18" />
                                </c:otherwise>
                            </c:choose>
                        </button>
                    </form>
                </div>
                <h3><a href="${pageContext.request.contextPath}/projects/detail?projectId=${p.projectId}"><c:out value="${p.title}" /></a></h3>
                <p class="home-rec-description"><c:out value="${p.description}" /></p>
                <div class="home-rec-tags">
                    <c:forEach var="tag" items="${p.tags}">
                        <span class="home-rec-tag"><c:out value="${tag}" /></span>
                    </c:forEach>
                </div>
                <div class="home-rec-foot">
                    <span>참여 <c:out value="${p.activeMemberCount}" default="0" /> / <c:out value="${p.maxMembers}" default="-" />명 · <c:out value="${p.recruitmentEndText}" default="-" /> 마감</span>
                    <a href="${pageContext.request.contextPath}/projects/detail?projectId=${p.projectId}">자세히 보기 ↗</a>
                </div>
            </article>
        </c:forEach>
        <c:if test="${empty recommendedProjects}">
            <p class="muted">현재 모집 중인 프로젝트가 없습니다.</p>
        </c:if>
    </div>
</section>
<section class="recommend-section home-recommend-members" aria-label="팀원 추천">
    <div class="section-head">
        <div>
            <h2>팀원 추천</h2>
            <p class="muted">함께 프로젝트를 진행할 팀원을 만나보세요.</p>
        </div>
        <a href="${pageContext.request.contextPath}/members">전체 보기 ↗</a>
    </div>
    <div class="home-rec-grid">
        <c:forEach var="member" items="${recommendedMembers}">
            <article class="home-rec-card home-rec-member-card">
                <div class="home-rec-member-head">
                    <span class="home-rec-avatar"><c:choose><c:when test="${not empty member.nickname}"><c:out value="${fn:substring(member.nickname, 0, 1)}" /></c:when><c:otherwise>?</c:otherwise></c:choose></span>
                    <div class="home-rec-who">
                        <b><c:out value="${member.nickname}" default="닉네임 미설정" /></b>
                        <small><c:out value="${member.desiredPosition}" default="희망 포지션 미설정" /></small>
                    </div>
                    <form method="post" action="${pageContext.request.contextPath}/members/scrap">
                        <input type="hidden" name="userId" value="${member.userId}" />
                        <button type="submit" class="home-rec-scrap${member.scrapped ? ' on' : ''}"
                                aria-label="팀원 스크랩${member.scrapped ? ' 해제' : ''}">
                            <c:choose>
                                <c:when test="${member.scrapped}"><img src="${pageContext.request.contextPath}/assets/star.png" alt="" width="18" height="18" /></c:when>
                                <c:otherwise><img src="${pageContext.request.contextPath}/assets/star-outline.png" alt="" width="18" height="18" /></c:otherwise>
                            </c:choose>
                        </button>
                    </form>
                </div>
                <p class="home-rec-intro">희망 프로젝트: <c:out value="${empty member.desiredProject ? '-' : member.desiredProject}" /></p>
                <div class="home-rec-tags">
                    <c:forEach var="tag" items="${member.tags}">
                        <span class="home-rec-tag">#<c:out value="${tag}" /></span>
                    </c:forEach>
                </div>
                <c:if test="${not empty member.portfolioTitle}">
                    <div class="home-rec-portfolio">
                        <small>공개 대표 포트폴리오</small>
                        <b><c:out value="${member.portfolioTitle}" /></b>
                    </div>
                </c:if>
                <div class="home-rec-actions">
                    <c:choose>
                        <c:when test="${not empty member.portfolioId}">
                            <a class="home-rec-btn home-rec-btn-outline"
                               href="${pageContext.request.contextPath}/portfolios/detail?userId=${member.userId}&amp;portfolioIsMain=true&amp;from=members">포트폴리오 보기</a>
                            <a class="home-rec-btn home-rec-btn-primary"
                               href="${pageContext.request.contextPath}/matching/propose?portfolioId=${member.portfolioId}">팀원 제안</a>
                        </c:when>
                        <c:otherwise>
                            <span class="home-rec-btn home-rec-btn-outline home-rec-disabled">공개 포트폴리오가 없어요</span>
                        </c:otherwise>
                    </c:choose>
                </div>
            </article>
        </c:forEach>
        <c:if test="${empty recommendedMembers}">
            <p class="muted">현재 추천할 수 있는 팀원이 없습니다.</p>
        </c:if>
    </div>
    <p class="home-rec-note">팀원 제안은 모집 중인 프로젝트의 팀장에게 제공됩니다.</p>
</section>
</main>
	<%@ include file="/pages/common/footer.jsp"%>
	<script src="${pageContext.request.contextPath}/assets/js/workspace.js"></script>
<script>
document.querySelectorAll('.home-rec-project-card').forEach(function(card) {
    function navigate(event) {
        if (event.target.closest('a, button, form, input')) return;
        window.location.href = card.dataset.href;
    }
    card.addEventListener('click', navigate);
    card.addEventListener('keydown', function(event) {
        if ((event.key === 'Enter' || event.key === ' ') && event.target === card) {
            event.preventDefault();
            window.location.href = card.dataset.href;
        }
    });
});
</script>
</body>
</html>
