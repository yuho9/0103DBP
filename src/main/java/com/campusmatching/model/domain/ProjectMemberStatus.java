package com.campusmatching.model.domain;

public enum ProjectMemberStatus implements StatusCode {

    ACTIVE("A"),
    LEFT("L"),
    REMOVED("R");

    private final String code;

    ProjectMemberStatus(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static ProjectMemberStatus fromCode(String code) {
        return StatusCode.fromCode(ProjectMemberStatus.class, code);
    }
}