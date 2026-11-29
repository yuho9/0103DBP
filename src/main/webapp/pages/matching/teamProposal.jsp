
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>팀원 제안 | 팀플 매칭</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/common.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/teamProposal.css">
</head>
<body>

<jsp:include page="../common/header.jsp" />

<main class="team-proposal-main">
    <div class="team-proposal-container">

        <div class="team-proposal-heading">
            <span class="team-proposal-eyebrow">TEAM INVITATION</span>
            <h1>팀원 제안</h1>
            <p>함께 프로젝트를 진행하고 싶은 팀원에게 제안을 보내보세요.</p>
        </div>

        <form id="teamProposalForm"
              class="team-proposal-card"
              method="post"
              action="${pageContext.request.contextPath}/matching/propose">

            <input type="hidden"
                   name="portfolioId"
                   value="${portfolioId}">

            <c:if test="${not empty formError}">
                <p role="alert" style="color: #A33A49">
                    <c:out value="${formError}" />
                </p>
            </c:if>

            <div class="team-proposal-field">
                <label for="projectId">제안할 프로젝트</label>

                <select id="projectId" name="projectId" required>
                    <option value="">프로젝트를 선택하세요</option>

                    <c:forEach var="project" items="${myProjects}">
                        <option value="${project.id}"
                            ${project.id == selectedProjectId ? 'selected' : ''}>
                            <c:out value="${project.title}" />
                        </option>
                    </c:forEach>
                </select>

                <p class="team-proposal-help">
                    내가 운영 중인 프로젝트 중 하나를 선택해주세요.
                </p>

                <c:if test="${empty myProjects}">
                    <p class="team-proposal-help">
                        현재 제안할 수 있는 모집 중인 프로젝트가 없습니다.
                    </p>
                </c:if>
            </div>

            <div class="team-proposal-field">
                <label for="proposalMessage">제안 메시지</label>

                <textarea id="proposalMessage"
                          name="proposalMessage"
                          rows="7"
                          maxlength="2000"
                          placeholder="프로젝트를 소개하고, 함께하고 싶은 이유와 맡아주었으면 하는 역할을 작성해주세요."
                          required><c:out value="${submittedMessage}" /></textarea>

                <div class="proposal-message-counter">
                    <span id="proposalMessageCount">0</span>
                    <span>/ 2000자</span>
                </div>
            </div>

            <div class="team-proposal-buttons">
                <button type="submit"
                        class="proposal-submit-btn"
                        ${empty myProjects ? 'disabled' : ''}>
                    제안하기
                </button>

                <button type="button"
                        class="proposal-cancel-btn"
                        onclick="goBackToMembers()">
                    취소
                </button>
            </div>

        </form>
    </div>
</main>

<div id="proposalModal"
     class="proposal-modal"
     role="dialog"
     aria-modal="true"
     aria-labelledby="proposalModalTitle"
     aria-hidden="true">

    <div class="proposal-modal-card">

        <div class="proposal-success-icon" aria-hidden="true">✓</div>

        <h2 id="proposalModalTitle">제안 완료</h2>

        <p>
            팀원 제안이 완료되었습니다.
            보낸 제안은 마이페이지의 매칭 관리에서 확인할 수 있습니다.
        </p>

        <button type="button"
                id="proposalConfirmBtn"
                class="proposal-confirm-btn">
            확인
        </button>

    </div>
</div>

<jsp:include page="../common/footer.jsp" />

<script>
    const proposalForm = document.getElementById("teamProposalForm");
    const projectSelect = document.getElementById("projectId");
    const proposalMessage = document.getElementById("proposalMessage");
    const proposalMessageCount = document.getElementById("proposalMessageCount");
    const proposalModal = document.getElementById("proposalModal");
    const proposalConfirmBtn = document.getElementById("proposalConfirmBtn");

    function goBackToMembers() {
        window.location.href = "${pageContext.request.contextPath}/members";
    }

    function showProposalModal() {
        proposalModal.classList.add("active");
        proposalModal.setAttribute("aria-hidden", "false");
        proposalConfirmBtn.focus();
    }

    proposalMessage.addEventListener("input", function() {
        proposalMessageCount.textContent = this.value.length;
    });

    proposalMessageCount.textContent = proposalMessage.value.length;

    proposalForm.addEventListener("submit", function(event) {
        if (!projectSelect.value) {
            event.preventDefault();
            alert("제안할 프로젝트를 선택해주세요.");
            projectSelect.focus();
            return;
        }

        if (!proposalMessage.value.trim()) {
            event.preventDefault();
            alert("제안 메시지를 입력해주세요.");
            proposalMessage.focus();
        }
    });

    proposalConfirmBtn.addEventListener("click", function() {
        goBackToMembers();
    });

    <c:if test="${proposalSuccess}">
        showProposalModal();
    </c:if>
</script>

</body>
</html>
