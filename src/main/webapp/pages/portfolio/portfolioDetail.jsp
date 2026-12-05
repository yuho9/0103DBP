
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="fn" uri="jakarta.tags.functions"%>

<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">

<title><c:out value="${portfolio.title}" /> | 팀플 매칭</title>

<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/common.css">

<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/portfolioDetail.css">

<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/mypage.css">
</head>

<body>
	<jsp:include page="../common/header.jsp" />

	<main class="portfolio-detail">
		<div class="portfolio-detail-container">

			
<div class="portfolio-heading">

    <div class="portfolio-heading-top">

        <div class="portfolio-heading-content">
            <span class="portfolio-eyebrow">PORTFOLIO</span>

            <h1>
                <c:out value="${portfolio.title}" />
            </h1>

            <p>
                <c:out value="${portfolio.description}" />
            </p>
        </div>

        <div class="portfolio-owner-actions portfolio-owner-actions-top">

            <c:choose>
                <c:when test="${isOwnerView}">
                    <a class="portfolio-btn primary"
                       href="${pageContext.request.contextPath}/portfolios/edit?id=${portfolio.portfolioId}&amp;from=detail">
                        수정하기
                    </a>

                    <form method="post"
                          action="${pageContext.request.contextPath}/portfolios/delete"
                          onsubmit="return confirm('삭제한 포트폴리오는 복구할 수 없습니다.\n정말 삭제하시겠습니까?');">

                        <input type="hidden"
                               name="portfolioId"
                               value="${portfolio.portfolioId}">

                        <button type="submit" class="portfolio-btn danger">
                            삭제하기
                        </button>
                    </form>
                </c:when>

                <c:otherwise>
                    <c:if test="${sessionScope.userId ne portfolio.ownerId}">
                        <a class="portfolio-btn primary"
                           href="${pageContext.request.contextPath}/matching/propose?portfolioId=${portfolio.portfolioId}">
                            팀원 제안
                        </a>
                    </c:if>
                </c:otherwise>
            </c:choose>

            <c:choose>
                <c:when test="${fromMembers and param.from eq 'matching-applicants'}">
                    <a class="portfolio-btn outline" href="${pageContext.request.contextPath}/matching/leader?tab=applicants">돌아가기</a>
                </c:when>
                <c:when test="${fromMembers and param.from eq 'matching-sent'}">
                    <a class="portfolio-btn outline" href="${pageContext.request.contextPath}/matching/leader?tab=sent">돌아가기</a>
                </c:when>
                <c:when test="${fromMembers}">
                    <a class="portfolio-btn outline"
                       href="${pageContext.request.contextPath}/members">
                        돌아가기
                    </a>
                </c:when>

                <c:otherwise>
                    <a class="portfolio-btn outline"
                       href="${pageContext.request.contextPath}/mypage">
                        돌아가기
                    </a>
                </c:otherwise>
            </c:choose>

        </div>

    </div>

</div>



			<section class="portfolio-owner-profile">

				<div class="card profile-card">

					<div class="profile-top">
						<div class="profile-info">

							<div class="avatar">
								<c:choose>
									<c:when test="${not empty profile.imageUrl}">
										<img
											src="${pageContext.request.contextPath}${profile.imageUrl}"
											alt="프로필 이미지" class="profile-image">
									</c:when>
									<c:otherwise>
										<img src="${pageContext.request.contextPath}/assets/som.png"
											alt="기본 프로필 이미지" class="profile-image">
									</c:otherwise>
								</c:choose>
							</div>

							<div class="profile-basic">
								<h2 class="profile-nickname">
									<c:out value="${profile.nickname}" default="닉네임 미설정" />
								</h2>

								<p class="profile-school">
									<c:choose>
										<c:when
											test="${not empty profile.major or not empty profile.grade}">
											<c:if test="${not empty profile.major}">
												<c:out value="${profile.major}" />
											</c:if>
											<c:if
												test="${not empty profile.major and not empty profile.grade}">
                                    ·
                                </c:if>
											<c:if test="${not empty profile.grade}">
												<c:out value="${profile.grade}" />학년
                                </c:if>
										</c:when>
										<c:otherwise>미입력</c:otherwise>
									</c:choose>
								</p>
							</div>

						</div>

						<div class="portfolio-profile-status">
							<c:choose>
								<c:when test="${portfolio.publicVisible}">
                        공개
                    </c:when>
								<c:otherwise>
                        비공개
                    </c:otherwise>
							</c:choose>

							<c:if test="${portfolio.main}">
                    · 대표
                </c:if>
						</div>
					</div>

					<div class="profile-details">

						<div class="profile-item">
							<span class="profile-label">희망 파트</span>
							<p class="profile-value">
								<c:out value="${profile.desiredPart}" default="미설정" />
							</p>
						</div>

						<div class="profile-item">
							<span class="profile-label">희망 프로젝트</span>
							<p class="profile-value">
								<c:out value="${profile.desiredProject}" default="미설정" />
							</p>
						</div>

						<div class="profile-item">
							<span class="profile-label">보유 기술</span>

							<div class="profile-skills">
								<c:choose>
									<c:when test="${not empty profile.skills}">
										<c:forEach var="skill" items="${profile.skills}">
											<span class="tag"> <c:out value="${skill}" />
											</span>
										</c:forEach>
									</c:when>

									<c:otherwise>
										<span class="profile-value">미설정</span>
									</c:otherwise>
								</c:choose>
							</div>
						</div>

						<c:set var="projectCount"
							value="${empty projectSuccessCount ? 0 : projectSuccessCount}" />

						<c:set var="missionCount"
							value="${empty missionCompleteCount ? 0 : missionCompleteCount}" />

						<c:set var="scrapCount"
							value="${empty scrapReceivedCount ? 0 : scrapReceivedCount}" />

						<div class="profile-item badge-profile-item">
							<span class="profile-label">업적 배지</span>

							<div class="profile-badges" id="achievementBadges">

								<div class="achievement-badge" data-badge-type="project"
									data-count="${projectCount}">

									<span class="achievement-name"> 프로젝트 성공 </span>

									<div class="achievement-image-box">
										<img class="achievement-image"
											src="${pageContext.request.contextPath}/assets/project_success_01.png"
											alt="프로젝트 성공 배지">
									</div>

									<span class="achievement-count"> ${projectCount}회 </span>
								</div>

								<div class="achievement-badge" data-badge-type="mission"
									data-count="${missionCount}">

									<span class="achievement-name"> 미션 달성 </span>

									<div class="achievement-image-box">
										<img class="achievement-image"
											src="${pageContext.request.contextPath}/assets/mission_complete_05.png"
											alt="미션 달성 배지">
									</div>

									<span class="achievement-count"> ${missionCount}회 </span>
								</div>

								<div class="achievement-badge" data-badge-type="popularity"
									data-count="${scrapCount}">

									<span class="achievement-name"> 인기쟁이 </span>

									<div class="achievement-image-box">
										<img class="achievement-image"
											src="${pageContext.request.contextPath}/assets/popularity_03.png"
											alt="인기쟁이 배지">
									</div>

									<span class="achievement-count"> ${scrapCount}회 </span>
								</div>

							</div>
						</div>

					</div>
				</div>

				

			</section>


			<div class="portfolio-content-grid">

				<div class="portfolio-column">
					<section class="portfolio-content-card">
						<h3>학력</h3>
						<div class="portfolio-section-line"></div>

						<c:set var="hasEducation" value="false" />

						<c:forEach var="entry" items="${portfolio.entries}">

							<c:if test="${entry.entryType eq 'EDUCATION'}">
								<c:set var="hasEducation" value="true" />

								<div class="portfolio-entry">
									<span class="portfolio-date"> <c:out
											value="${entry.period}" />
									</span>

									<h4>
										<c:out value="${entry.title}" />
									</h4>

									<p>
										<c:out value="${entry.subtitle}" />
									</p>
								</div>
							</c:if>
						</c:forEach>

						<c:if test="${not hasEducation}">
							<p>등록된 학력이 없습니다.</p>
						</c:if>
					</section>

					<section class="portfolio-content-card">
						<h3>수상 이력</h3>
						<div class="portfolio-section-line"></div>

						<c:set var="hasAward" value="false" />

						<c:forEach var="entry" items="${portfolio.entries}">

							<c:if test="${entry.entryType eq 'AWARD'}">
								<c:set var="hasAward" value="true" />

								<div class="portfolio-entry">
									<span class="portfolio-date"> <c:out
											value="${entry.period}" />
									</span>

									<h4>
										<c:out value="${entry.title}" />
									</h4>

									<p>
										<c:out value="${entry.description}" />
									</p>
								</div>
							</c:if>
						</c:forEach>

						<c:if test="${not hasAward}">
							<p>등록된 수상 이력이 없습니다.</p>
						</c:if>
					</section>
				</div>

				<div class="portfolio-column">
					<section class="portfolio-content-card">
						<h3>프로젝트</h3>
						<div class="portfolio-section-line"></div>

						<c:set var="hasProject" value="false" />

						<c:forEach var="entry" items="${portfolio.entries}">

							<c:if test="${entry.entryType eq 'PROJECT'}">
								<c:set var="hasProject" value="true" />

								<div class="portfolio-entry">
									<span class="portfolio-date"> <c:out
											value="${entry.period}" />
									</span>

									<h4>
										<c:out value="${entry.title}" />
									</h4>

									<p>
										<c:out value="${entry.description}" />
									</p>

									<c:if test="${not empty entry.skills}">
										<div class="portfolio-tags">
											<c:forEach var="skill" items="${fn:split(entry.skills, ',')}">

												<span class="portfolio-tag"> <c:out
														value="${fn:trim(skill)}" />
												</span>
											</c:forEach>
										</div>
									</c:if>

									<div class="portfolio-links">
										<c:if
											test="${fn:startsWith(entry.githubUrl, 'https://') or fn:startsWith(entry.githubUrl, 'http://')}">
											<a href="${fn:escapeXml(entry.githubUrl)}" target="_blank"
												rel="noopener noreferrer" class="portfolio-link-btn">
												GitHub ↗ </a>
										</c:if>

										<c:if test="${not empty entry.pdfFileName}">
											<a class="portfolio-link-btn"
												href="${pageContext.request.contextPath}/portfolios/pdf/view?portfolioId=${portfolio.portfolioId}&amp;entryId=${entry.entryId}"
												target="_blank" rel="noopener noreferrer"> PDF 보기 ↗ </a>
										</c:if>
									</div>
								</div>
							</c:if>
						</c:forEach>

						<c:if test="${not hasProject}">
							<p>등록된 프로젝트 경험이 없습니다.</p>
						</c:if>
					</section>
				</div>

				<div class="portfolio-column">
					<section class="portfolio-content-card">
						<h3>
							활동 <small>동아리, 공모전 등</small>
						</h3>
						<div class="portfolio-section-line"></div>

						<c:set var="hasActivity" value="false" />

						<c:forEach var="entry" items="${portfolio.entries}">

							<c:if test="${entry.entryType eq 'ACTIVITY'}">
								<c:set var="hasActivity" value="true" />

								<div class="portfolio-entry">
									<span class="portfolio-date"> <c:out
											value="${entry.period}" />
									</span>

									<h4>
										<c:out value="${entry.title}" />
									</h4>

									<p>
										<c:out value="${entry.description}" />
									</p>
								</div>
							</c:if>
						</c:forEach>

						<c:if test="${not hasActivity}">
							<p>등록된 활동이 없습니다.</p>
						</c:if>
					</section>

					<section class="portfolio-content-card">
						<h3>깃허브 &amp; 블로그</h3>
						<div class="portfolio-section-line"></div>

						<c:if
							test="${fn:startsWith(portfolio.githubUrl, 'https://') or fn:startsWith(portfolio.githubUrl, 'http://')}">
							<div class="portfolio-social-row">
								<span>GitHub</span> <a
									href="${fn:escapeXml(portfolio.githubUrl)}" target="_blank"
									rel="noopener noreferrer"> GitHub 바로가기 ↗ </a>
							</div>
						</c:if>

						<c:if
							test="${fn:startsWith(portfolio.blogUrl, 'https://') or fn:startsWith(portfolio.blogUrl, 'http://')}">
							<div class="portfolio-social-row">
								<span>블로그</span> <a href="${fn:escapeXml(portfolio.blogUrl)}"
									target="_blank" rel="noopener noreferrer"> 블로그 바로가기 ↗ </a>
							</div>
						</c:if>

						<c:if
							test="${empty portfolio.githubUrl and empty portfolio.blogUrl}">
							<p>등록된 외부 링크가 없습니다.</p>
						</c:if>
					</section>
				</div>

			</div>

			<div class="portfolio-notice">공개로 설정된 대표 포트폴리오는 팀원 탐색에서 다른
				사용자에게 표시됩니다.</div>
		</div>
	</main>

	<jsp:include page="../common/footer.jsp" />


<script>
document.addEventListener("DOMContentLoaded", function() {

    const badgeBasePath = "${pageContext.request.contextPath}/assets/";

    const badgeConfig = {
        project: [
            { count: 1, file: "project_success_01.png" },
            { count: 3, file: "project_success_03.png" },
            { count: 5, file: "project_success_05.png" },
            { count: 10, file: "project_success_10.png" }
        ],
        mission: [
            { count: 5, file: "mission_complete_05.png" },
            { count: 10, file: "mission_complete_10.png" },
            { count: 30, file: "mission_complete_30.png" },
            { count: 50, file: "mission_complete_50.png" }
        ],
        popularity: [
            { count: 3, file: "popularity_03.png" },
            { count: 10, file: "popularity_10.png" },
            { count: 30, file: "popularity_30.png" },
            { count: 50, file: "popularity_50.png" }
        ]
    };

    document.querySelectorAll(".portfolio-owner-profile .achievement-badge")
        .forEach(function(badge) {

            const type = badge.dataset.badgeType;
            const levels = badgeConfig[type];

            if (!levels) {
                return;
            }

            const count = Math.max(0, Number(badge.dataset.count) || 0);
            const image = badge.querySelector(".achievement-image");
            const countText = badge.querySelector(".achievement-count");

            let currentLevel = null;

            levels.forEach(function(level) {
                if (count >= level.count) {
                    currentLevel = level;
                }
            });

            const locked = currentLevel === null;

            image.src = badgeBasePath
                + (locked ? levels[0].file : currentLevel.file);

            badge.classList.toggle("is-locked", locked);
            badge.classList.toggle("is-unlocked", !locked);

            countText.textContent = count + "회";
        });
});
</script>

</body>
</html>
