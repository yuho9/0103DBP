package com.campusmatching.model.domain;

public enum ProjectStatus implements StatusCode {

    RECRUITING("R"),
    IN_PROGRESS("I"),
    COMPLETED("C"),
    FAILED("F");

    private final String code;

    ProjectStatus(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static ProjectStatus fromCode(String code) {
        return StatusCode.fromCode(ProjectStatus.class, code);
    }
}