package com.campusmatching.model.domain;

public enum MissionAssignmentStatus implements StatusCode {

    TODO("T"),
    IN_PROGRESS("I"),
    REWORK_REQUIRED("R"),
    DONE("D");

    private final String code;

    MissionAssignmentStatus(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static MissionAssignmentStatus fromCode(String code) {
        return StatusCode.fromCode(MissionAssignmentStatus.class, code);
    }
}