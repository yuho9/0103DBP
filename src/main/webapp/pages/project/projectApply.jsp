<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>프로젝트 지원 | 팀플 매칭</title>
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/common.css">
<link rel="stylesheet"
	href="${pageContext.request.contextPath}/css/projectApply.css">
</head>
<body>
	<jsp:include page="../common/header.jsp" />
	<main class="project-apply-main">
		<div class="project-apply-container">
			<div class="project-apply-heading">
				<span class="project-apply-eyebrow">PROJECT APPLICATION</span>
				<h1>프로젝트 지원</h1>
				<p>함께하고 싶은 프로젝트에 지원해보세요.</p>
			</div>
			<form id="projectApplyForm" class="project-apply-card" method="post"
				action="${pageContext.request.contextPath}/projects/apply">
				<input type="hidden" name="projectId" value="${projectId}">
				<c:if test="${not empty formError}">
					<p role="alert" style="color: #A33A49">
						<c:out value="${formError}" />
					</p>
				</c:if>
				<div class="project-apply-field">
					<label for="portfolioId">제출할 포트폴리오</label> <select id="portfolioId"
						name="portfolioId" required>
						<option value="">포트폴리오를 선택하세요</option>
						<c:forEach var="portfolio" items="${portfolios}">
    <option value="${portfolio.id}">
        <c:if test="${portfolio.main}">★ </c:if><c:out value="${portfolio.title}" />
    </option>
</c:forEach>
					</select>
					<p class="project-apply-help">내 포트폴리오 중 하나를 선택하여 제출합니다.</p>
					<c:if test="${empty portfolios}">
						<p class="project-apply-help">등록된 포트폴리오가 없습니다. 먼저 포트폴리오를
							작성해주세요.</p>
					</c:if>
				</div>
				<div class="project-apply-field">
					<label for="applicationMessage">지원 메시지</label>
					<textarea id="applicationMessage" name="applicationMessage"
						rows="7" maxlength="2000"
						placeholder="간단한 자기소개와 지원 동기, 프로젝트에 기여할 수 있는 부분을 작성해주세요." required><c:out
							value="${submittedMessage}" /></textarea>
					<div class="message-counter">
						<span id="messageCount">0</span><span>/ 2000자</span>
					</div>
				</div>
				<div class="project-apply-buttons">
					<button type="submit" class="apply-submit-btn"
						${empty portfolios ? 'disabled' : ''}>지원하기</button>
					<button type="button" class="apply-cancel-btn"
						onclick="goBackToProject()">취소</button>
				</div>
			</form>
		</div>
	</main>
	<div id="applicationModal" class="application-modal" role="dialog"
		aria-modal="true" aria-labelledby="modalTitle" aria-hidden="true">
		<div class="application-modal-card">
			<div class="modal-success-icon" aria-hidden="true">✓</div>
			<h2 id="modalTitle">지원 완료</h2>
			<p>프로젝트 지원이 완료되었습니다. 지원 결과는 마이페이지에서 확인할 수 있습니다.</p>
			<button type="button" id="modalConfirmBtn" class="modal-confirm-btn">확인</button>
		</div>
	</div>
	<jsp:include page="../common/footer.jsp" />
	<script>
		const applyForm = document.getElementById("projectApplyForm");
		const portfolioSelect = document.getElementById("portfolioId");
		const messageInput = document.getElementById("applicationMessage");
		const messageCount = document.getElementById("messageCount");
		const applicationModal = document.getElementById("applicationModal");
		const modalConfirmBtn = document.getElementById("modalConfirmBtn");
		const projectId = document.querySelector('input[name="projectId"]').value;

		function goBackToProject() {
			window.location.href = "${pageContext.request.contextPath}/projects/detail?projectId="
					+ encodeURIComponent(projectId);
		}

		function showApplicationModal() {
			applicationModal.classList.add("active");
			applicationModal.setAttribute("aria-hidden", "false");
			modalConfirmBtn.focus();
		}

		messageInput.addEventListener("input", function() {
			messageCount.textContent = this.value.length;
		});
		messageCount.textContent = messageInput.value.length;

		applyForm.addEventListener("submit", function(event) {
			if (!portfolioSelect.value) {
				event.preventDefault();
				alert("제출할 포트폴리오를 선택해주세요.");
				portfolioSelect.focus();
			} else if (!messageInput.value.trim()) {
				event.preventDefault();
				alert("지원 메시지를 입력해주세요.");
				messageInput.focus();
			}
		});

		modalConfirmBtn.addEventListener("click", goBackToProject);

		<c:if test="${applicationSuccess}">
		showApplicationModal();
		</c:if>
	</script>
</body>
</html>
