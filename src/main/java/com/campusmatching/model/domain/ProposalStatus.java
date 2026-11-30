package com.campusmatching.model.domain;

public enum ProposalStatus implements StatusCode {

    PENDING("P"),
    ACCEPTED("A"),
    REJECTED("R"),
    CANCELED("C");

    private final String code;

    ProposalStatus(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static ProposalStatus fromCode(String code) {
        return StatusCode.fromCode(ProposalStatus.class, code);
    }
}