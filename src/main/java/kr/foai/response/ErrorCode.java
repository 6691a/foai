package kr.foai.response;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum ErrorCode {
    ENTITY_NOT_FOUND("%s not found"),
    INVALID_REQUEST("invalid request: %s"),
    SYSTEM_ERROR("system error occurred");

    private final String errorMsg;

    public String getErrorMsg(Object... arg) {
        return String.format(errorMsg, arg);
    }
}
