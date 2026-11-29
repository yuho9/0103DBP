package com.campusmatching.model.domain;

public enum MissionStatus implements StatusCode {

    TODO("T"),
    IN_PROGRESS("I"),
    PENDING_APPROVAL("P"),
    COMPLETED("C");

    private final String code;

    MissionStatus(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static MissionStatus fromCode(String code) {
        return StatusCode.fromCode(MissionStatus.class, code);
    }
}