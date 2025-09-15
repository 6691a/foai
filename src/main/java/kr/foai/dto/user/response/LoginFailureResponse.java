package kr.foai.dto.user.response;

public record LoginFailureResponse(
        String message,
        String error
) {
}
