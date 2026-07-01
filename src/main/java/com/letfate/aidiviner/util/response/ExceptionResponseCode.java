package com.letfate.aidiviner.util.response;

import lombok.Getter;

@Getter
public enum ExceptionResponseCode {
    PARAMETER_ERROR(110),
    USER_ERROR(120),
    RUN_ERROR(130),
    NOT_LOGIN(401),
    FORBIDDEN(403),
    NOT_FOUND(404);

    private int code;

    ExceptionResponseCode(int code) {
        this.code = code;
    }
}