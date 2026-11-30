package com.campusmatching.model.domain;

public interface StatusCode {

    String getCode();

    static <E extends Enum<E> & StatusCode> E fromCode(
            Class<E> type, String code) {

        if (code == null) {
            return null;
        }

        for (E status : type.getEnumConstants()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }

        throw new IllegalArgumentException(
                "올바르지 않은 상태 코드: " + code
        );
    }
}