package kr.foai.dto.common;

public record ErrorResponse(
        String code,
        String message
) {
}
