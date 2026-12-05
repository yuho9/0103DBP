package com.campusmatching.model.domain;

public class MatchingSummary {
    private long id;
    private long projectId;
    private String title;
    private String userName;
    private String message;
    private String status;
    private String date;
    private boolean actionable;
    private String skills;
    private String position;
    private long personId;
    private long publicPortfolioId;

    public MatchingSummary() { }

    public MatchingSummary(long id, long projectId, String title, String userName,
                           String message, String status, String date, boolean actionable) {
        this.id = id;
        this.projectId = projectId;
        this.title = title;
        this.userName = userName;
        this.message = message;
        this.status = status;
        this.date = date;
        this.actionable = actionable;
    }

    public long getId() { return id; }
    public long getProjectId() { return projectId; }
    public String getTitle() { return title; }
    public String getUserName() { return userName; }
    public String getMessage() { return message; }
    public String getStatus() { return status; }
    public String getDate() { return date; }
    public String getSkills() { return skills; }
    public String getPosition() { return position; }
    public void setSkills(String skills) { this.skills = skills; }
    public void setPosition(String position) { this.position = position; }
    public long getPersonId() { return personId; }
    public void setPersonId(long personId) { this.personId = personId; }
    public long getPublicPortfolioId() { return publicPortfolioId; }
    public void setPublicPortfolioId(long publicPortfolioId) { this.publicPortfolioId = publicPortfolioId; }
    public boolean isActionable() { return actionable; }

    public void setId(long id) { this.id = id; }
    public void setProjectId(long projectId) { this.projectId = projectId; }
    public void setTitle(String title) { this.title = title; }
    public void setUserName(String userName) { this.userName = userName; }
    public void setMessage(String message) { this.message = message; }
    public void setStatus(String status) { this.status = status; }
    public void setDate(String date) { this.date = date; }
    public void setActionable(boolean actionable) { this.actionable = actionable; }

    public String getStatusLabel() {
        if ("PENDING".equals(status)) return "대기중";
        if ("REVIEWING".equals(status)) return "검토중";
        if ("ACCEPTED".equals(status)) return "수락";
        if ("REJECTED".equals(status)) return "거절";
        if ("CANCELED".equals(status)) return "취소";
        return status;
    }
}
