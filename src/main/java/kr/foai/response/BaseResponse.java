package kr.foai.response;

public record BaseResponse<T>(
        Result result,
        T data,
        String message,
        String errorCode
) {
    public static <T> BaseResponse<T> success(T data, String message) {
        return new BaseResponse<>(Result.SUCCESS, data, message, null);
    }

    public static <T> BaseResponse<T> success(T data) {
        return success(data, null);
    }


    public static BaseResponse fail(ErrorCode errorCode) {
        return new BaseResponse<>(Result.FAIL, null, errorCode.getErrorMsg(), errorCode.name());

    }

    public static BaseResponse fail(String message, String name) {
        return new BaseResponse<>(Result.FAIL, null, message, name);
    }


    public enum Result {
        SUCCESS, FAIL, ERROR
    }
}
