package com.campusmatching.model.domain;

/** 내 프로젝트 목록 카드에 필요한 데이터만 담는 클래스. */
public class ProjectSummary {
    private final long projectId;
    private final String title;
    private final String description;
    private final String status;
    private final String startDate;
    private final String endDate;
    private final boolean leader;
    private final int progress;
    private final String recruitmentLabel;

    public ProjectSummary(long projectId, String title, String description,
                          String status, String startDate, String endDate, boolean leader,
                          int progress, String recruitmentLabel) {
        this.projectId = projectId;
        this.title = title;
        this.description = description;
        this.status = status;
        this.startDate = startDate;
        this.endDate = endDate;
        this.leader = leader;
        this.progress = progress;
        this.recruitmentLabel = recruitmentLabel;
    }

    public ProjectSummary(long projectId, String title, String description,
                          String status, String startDate, String endDate, boolean leader) {
        this(projectId, title, description, status, startDate, endDate, leader, 0, "모집중");
    }

    public long getProjectId() { return projectId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getStatus() { return status; }
    public String getStartDate() { return startDate; }
    public String getEndDate() { return endDate; }
    public boolean isLeader() { return leader; }
    public boolean isEditable() {
        return !"COMPLETED".equals(status) && !"FAILED".equals(status);
    }
    public int getProgress() { return progress; }
    public boolean isDeletable() { return leader && "RECRUITING".equals(status); }
    public boolean isStartable() {
        return leader && "RECRUITING".equals(status);
    }
    public boolean isResultEditable() {
        return leader && ("IN_PROGRESS".equals(status) || "COMPLETED".equals(status)
                || "FAILED".equals(status)
                || ("RECRUITING".equals(status) && "모집마감".equals(recruitmentLabel)));
    }
    public String getRecruitmentLabel() {
        return getStatusLabel();
    }
    public String getStatusLabel() {
        if ("RECRUITING".equals(status)) return recruitmentLabel;
        if ("IN_PROGRESS".equals(status)) return "진행중";
        if ("COMPLETED".equals(status)) return "성공";
        if ("FAILED".equals(status)) return "실패";
        return status == null ? "상태 미설정" : status;
    }
}
