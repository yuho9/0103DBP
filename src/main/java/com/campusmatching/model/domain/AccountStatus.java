package com.campusmatching.model.domain;

public enum AccountStatus implements StatusCode {

    ACTIVE("A"),
    WITHDRAWN("W");

    private final String code;

    AccountStatus(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static AccountStatus fromCode(String code) {
        return StatusCode.fromCode(AccountStatus.class, code);
    }
}