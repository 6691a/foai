package kr.foai.dto.user.response;

public record LoginSuccessResponse(
        String headerKey,
        String token
) {
}
