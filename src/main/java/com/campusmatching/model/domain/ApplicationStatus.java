package com.campusmatching.model.domain;

public enum ApplicationStatus implements StatusCode {

    PENDING("P"),
    REVIEWING("V"),
    ACCEPTED("A"),
    REJECTED("R"),
    CANCELED("C");

    private final String code;

    ApplicationStatus(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static ApplicationStatus fromCode(String code) {
        return StatusCode.fromCode(ApplicationStatus.class, code);
    }
}