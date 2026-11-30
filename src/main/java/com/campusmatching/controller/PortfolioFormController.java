package com.campusmatching.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.campusmatching.model.domain.Portfolio;
import com.campusmatching.model.domain.PortfolioEntry;
import com.campusmatching.model.domain.Profile;
import com.campusmatching.model.service.AchievementManager;
import com.campusmatching.model.service.PortfolioManager;
import com.campusmatching.model.service.PortfolioPdfStorage;
import com.campusmatching.model.service.PortfolioPdfStorage.StoredPdf;
import com.campusmatching.model.service.ProfileManager;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

public class PortfolioFormController implements Controller {

    private final PortfolioManager portfolioManager = new PortfolioManager();
    private final PortfolioPdfStorage pdfStorage = new PortfolioPdfStorage();
    private final ProfileManager profileManager = new ProfileManager();
    private final AchievementManager achievementManager = new AchievementManager();

    @Override
    public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);

        if (session == null || !(session.getAttribute("userId") instanceof Long)) {
            return "redirect:/login";
        }

        Long ownerId = (Long) session.getAttribute("userId");
        boolean editMode = request.getRequestURI().endsWith("/edit");

        if ("GET".equalsIgnoreCase(request.getMethod())) {

            if (editMode) {
                Long portfolioId;

                try {
                    portfolioId = parseId(request.getParameter("id"));
                } catch (IllegalArgumentException e) {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                    return null;
                }

                Portfolio existing = portfolioManager.findById(portfolioId);

                if (existing == null || !ownerId.equals(existing.getOwnerId())) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return null;
                }

                request.setAttribute("portfolio", existing);
            }

            setProfileAttributes(request, ownerId);

            request.setAttribute("editMode", editMode);

            return "/pages/portfolio/portfolioForm.jsp";
        }

        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return null;
        }

        Portfolio portfolio = new Portfolio();

        portfolio.setOwnerId(ownerId);
        portfolio.setTitle(request.getParameter("title"));
        portfolio.setDescription(request.getParameter("summary"));
        portfolio.setMain("true".equals(request.getParameter("representative")));
        portfolio.setPublicVisible("PUBLIC".equals(request.getParameter("visibility")));
        portfolio.setGithubUrl(request.getParameter("githubUrl"));
        portfolio.setBlogUrl(request.getParameter("blogUrl"));

        List<StoredPdf> newlySavedFiles = new ArrayList<>();
        Portfolio existing = null;

        boolean saved = false;

        try {

            if (editMode) {

                Long portfolioId;

                try {
                    portfolioId = parseId(request.getParameter("portfolioId"));
                } catch (IllegalArgumentException e) {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                    return null;
                }

                existing = portfolioManager.findById(portfolioId);

                if (existing == null || !ownerId.equals(existing.getOwnerId())) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return null;
                }

                portfolio.setPortfolioId(portfolioId);
            }

            List<PortfolioEntry> entries = collectEntries(
                    request, existing, newlySavedFiles, false);

            portfolio.setEntries(entries);

            Long portfolioId;

            if (editMode) {

                portfolioId = portfolio.getPortfolioId();

                boolean updated = portfolioManager.update(portfolio);

                if (!updated) {
                    throw new IllegalArgumentException("포트폴리오를 수정하지 못했습니다.");
                }

            } else {

                portfolioId = portfolioManager.create(portfolio);
            }

            saved = true;

            if (existing != null) {
                removeUnusedOldPdfs(existing, entries);
            }

            return "redirect:/portfolios/detail?id=" + portfolioId + "&from=mypage";

        } catch (IllegalArgumentException | IOException e) {

            portfolio.setEntries(collectEntries(
                    request, existing, newlySavedFiles, true));

            setProfileAttributes(request, ownerId);

            String message = e instanceof IOException
                    ? "PDF 파일 저장 중 오류가 발생했습니다."
                    : e.getMessage();

            request.setAttribute("formError", message
                    + " 기존 PDF는 유지되며, 새로 첨부할 PDF는 다시 선택해 주세요.");
            request.setAttribute("portfolio", portfolio);
            request.setAttribute("editMode", editMode);

            return "/pages/portfolio/portfolioForm.jsp";

        } finally {

            if (!saved) {

                for (StoredPdf file : newlySavedFiles) {

                    try {
                        pdfStorage.delete(file.storageKey());
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    private List<PortfolioEntry> collectEntries(
            HttpServletRequest request,
            Portfolio existing,
            List<StoredPdf> newlySavedFiles,
            boolean restoreForm) throws Exception {

        List<PortfolioEntry> entries = new ArrayList<>();

        addEntries(request, entries, "EDUCATION", "educationSchool[]",
                "educationMajor[]", "educationPeriod[]", null, null, null, restoreForm);

        addEntries(request, entries, "AWARD", "awardTitle[]",
                null, "awardDate[]", "awardDescription[]", null, null, restoreForm);

        addProjectEntries(request, entries, existing, newlySavedFiles, restoreForm);

        addEntries(request, entries, "ACTIVITY", "activityTitle[]",
                null, "activityPeriod[]", "activityDescription[]", null, null, restoreForm);

        return entries;
    }

    private void setProfileAttributes(HttpServletRequest request, Long ownerId)
            throws Exception {

        Profile profile = profileManager.findByUserId(ownerId);

        if (profile == null) {
            profile = new Profile();
            profile.setUserId(ownerId);
        }

        request.setAttribute("profile", profile);

        request.setAttribute(
                "projectSuccessCount",
                achievementManager.getProjectSuccessCount(ownerId)
        );

        request.setAttribute(
                "missionCompleteCount",
                achievementManager.getMissionCompleteCount(ownerId)
        );

        request.setAttribute(
                "scrapReceivedCount",
                achievementManager.getScrapReceivedCount(ownerId)
        );
    }

    private void addProjectEntries(
            HttpServletRequest request,
            List<PortfolioEntry> entries,
            Portfolio existing,
            List<StoredPdf> newlySavedFiles,
            boolean restoreForm) throws Exception {

        String[] titles = request.getParameterValues("projectTitle[]");
        String[] periods = request.getParameterValues("projectPeriod[]");
        String[] descriptions = request.getParameterValues("projectDescription[]");
        String[] skills = request.getParameterValues("projectSkills[]");
        String[] githubUrls = request.getParameterValues("projectGithub[]");
        String[] entryIds = request.getParameterValues("projectEntryId[]");

        if (titles == null) {
            return;
        }

        Map<Long, PortfolioEntry> existingEntries = new HashMap<>();

        if (existing != null) {

            for (PortfolioEntry entry : existing.getEntries()) {

                if ("PROJECT".equals(entry.getEntryType())) {
                    existingEntries.put(entry.getEntryId(), entry);
                }
            }
        }

        for (int i = 0; i < titles.length; i++) {

            String title = value(titles, i);
            Part pdfPart = restoreForm ? null : request.getPart("projectPdf_" + i);

            if (!restoreForm && title.isBlank()) {
                if ((pdfPart != null && pdfPart.getSize() > 0)
                        || !value(periods, i).isBlank()
                        || !value(descriptions, i).isBlank()
                        || !value(skills, i).isBlank()
                        || !value(githubUrls, i).isBlank()
                        || !value(entryIds, i).isBlank()) {
                    throw new IllegalArgumentException("프로젝트 이름을 입력해 주세요.");
                }
                continue;
            }

            PortfolioEntry entry = new PortfolioEntry();

            entry.setEntryType("PROJECT");
            entry.setTitle(title);
            entry.setPeriod(value(periods, i));
            entry.setDescription(value(descriptions, i));
            entry.setSkills(value(skills, i));
            entry.setGithubUrl(value(githubUrls, i));
            entry.setSortOrder(entries.size());

            String oldId = value(entryIds, i);

            if (!oldId.isBlank()) {

                PortfolioEntry oldEntry = null;

                try {
                    oldEntry = existingEntries.get(parseId(oldId));
                } catch (IllegalArgumentException e) {
                    if (!restoreForm) {
                        throw e;
                    }
                }

                if (oldEntry == null) {
                    if (!restoreForm) {
                        throw new IllegalArgumentException(
                                "수정할 프로젝트 항목을 찾을 수 없습니다.");
                    }
                } else {
                    entry.setEntryId(oldEntry.getEntryId());
                    entry.setPdfFileName(oldEntry.getPdfFileName());
                    entry.setPdfFilePath(oldEntry.getPdfFilePath());

                    if (!restoreForm && "true".equals(
                            request.getParameter("removeProjectPdf_" + i))) {
                        entry.setPdfFileName(null);
                        entry.setPdfFilePath(null);
                    }
                }
            }

            if (pdfPart != null && pdfPart.getSize() > 0) {

                StoredPdf uploaded = pdfStorage.save(pdfPart);

                if (uploaded != null) {

                    entry.setPdfFileName(uploaded.originalName());
                    entry.setPdfFilePath(uploaded.storageKey());

                    newlySavedFiles.add(uploaded);

                }
            }

            entries.add(entry);
        }
    }

    private void addEntries(
            HttpServletRequest request,
            List<PortfolioEntry> entries,
            String type,
            String titleName,
            String subtitleName,
            String periodName,
            String descriptionName,
            String skillsName,
            String githubName,
            boolean restoreForm) {

        String[] titles = request.getParameterValues(titleName);

        if (titles == null) {
            return;
        }

        String[] subtitles = values(request, subtitleName);
        String[] periods = values(request, periodName);
        String[] descriptions = values(request, descriptionName);
        String[] skills = values(request, skillsName);
        String[] githubUrls = values(request, githubName);

        for (int i = 0; i < titles.length; i++) {

            String title = value(titles, i);

            if (!restoreForm && title.isBlank()) {
                if (!value(subtitles, i).isBlank()
                        || !value(periods, i).isBlank()
                        || !value(descriptions, i).isBlank()
                        || !value(skills, i).isBlank()
                        || !value(githubUrls, i).isBlank()) {
                    throw new IllegalArgumentException("상세 항목의 제목을 입력해 주세요.");
                }
                continue;
            }

            PortfolioEntry entry = new PortfolioEntry();

            entry.setEntryType(type);
            entry.setTitle(title);
            entry.setSubtitle(value(subtitles, i));
            entry.setPeriod(value(periods, i));
            entry.setDescription(value(descriptions, i));
            entry.setSkills(value(skills, i));
            entry.setGithubUrl(value(githubUrls, i));
            entry.setSortOrder(entries.size());

            entries.add(entry);
        }
    }

    private void removeUnusedOldPdfs(
            Portfolio existing,
            List<PortfolioEntry> updatedEntries) {

        Set<String> retainedPaths = new HashSet<>();

        for (PortfolioEntry entry : updatedEntries) {

            if (entry.getPdfFilePath() != null) {
                retainedPaths.add(entry.getPdfFilePath());
            }
        }

        for (PortfolioEntry oldEntry : existing.getEntries()) {

            String path = oldEntry.getPdfFilePath();

            if (path != null
                    && !path.isBlank()
                    && !retainedPaths.contains(path)) {

                try {
                    pdfStorage.delete(path);
                } catch (IOException | IllegalArgumentException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private String[] values(HttpServletRequest request, String name) {

        return name == null
                ? null
                : request.getParameterValues(name);
    }

    private String value(String[] values, int index) {

        if (values == null
                || index >= values.length
                || values[index] == null) {

            return "";
        }

        return values[index].trim();
    }

    private Long parseId(String value) {

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("잘못된 포트폴리오 ID입니다.");
        }

        try {

            Long id = Long.valueOf(value);
            if (id <= 0) {
                throw new IllegalArgumentException("잘못된 포트폴리오 ID입니다.");
            }
            return id;

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException("잘못된 포트폴리오 ID입니다.");
        }
    }
}
