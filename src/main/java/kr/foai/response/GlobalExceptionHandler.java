package kr.foai.response;

import com.google.common.collect.Lists;
import jakarta.servlet.http.HttpServletRequest;
import kr.foai.dto.common.ErrorResponse;
import kr.foai.exception.base.BaseException;
import kr.foai.exception.storage.StorageFileNotFoundException;
import kr.foai.util.BaseHttpRequestInterceptor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.catalina.connector.ClientAbortException;
import org.slf4j.MDC;
import org.springframework.core.MethodParameter;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerExecutionChain;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@RestControllerAdvice
@Slf4j
@RequiredArgsConstructor
public class GlobalExceptionHandler {
    private static final List<ErrorCode> SPECIFIC_ALERT_TARGET_ERROR_CODE_LIST = Lists.newArrayList();
    private final RequestMappingHandlerMapping requestMappingHandlerMapping;


    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> handleRuntimeException(RuntimeException e) {
        ErrorResponse errorResponse = new ErrorResponse("RUNTIME_ERROR", e.getMessage());
        return ResponseEntity.badRequest().body(errorResponse);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDeniedException(AccessDeniedException e) {
        ErrorResponse errorResponse = new ErrorResponse("ACCESS_DENIED", "You do not have permission to access this resource.");
        return ResponseEntity.status(403).body(errorResponse);
    }

    @ExceptionHandler(StorageFileNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleStorageFileNotFoundException(StorageFileNotFoundException e) {
        ErrorResponse errorResponse = new ErrorResponse("FILE_NOT_FOUND", e.getMessage());
        return ResponseEntity.status(404).body(errorResponse);
    }

    /**
     * http status: 200 AND result: FAIL
     * 시스템은 이슈 없고, 비즈니스 로직 처리에서 에러가 발생함
     *
     * @param e
     * @return
     */
    @ResponseBody
    @ResponseStatus(HttpStatus.OK)
    @ExceptionHandler(value = BaseException.class)
    public BaseResponse<?> onBaseException(BaseException e) {
        String eventId = MDC.get(BaseHttpRequestInterceptor.HEADER_REQUEST_UUID_KEY);
        if (SPECIFIC_ALERT_TARGET_ERROR_CODE_LIST.contains(e.getErrorCode())) {
            log.error("[BaseException] eventId = {}, cause = {}, errorMsg = {}", eventId, NestedExceptionUtils.getMostSpecificCause(e), NestedExceptionUtils.getMostSpecificCause(e).getMessage());
        } else {
            log.warn("[BaseException] eventId = {}, cause = {}, errorMsg = {}", eventId, NestedExceptionUtils.getMostSpecificCause(e), NestedExceptionUtils.getMostSpecificCause(e).getMessage());
        }
        return BaseResponse.fail(e.getMessage(), e.getErrorCode().name());
    }

    /**
     * 예상치 않은 Exception 중에서 모니터링 skip 이 가능한 Exception 을 처리할 때
     * ex) ClientAbortException
     *
     * @param e
     * @return
     */
    @ResponseBody
    @ResponseStatus(HttpStatus.OK)
    @ExceptionHandler(value = {ClientAbortException.class})
    public BaseResponse<?> skipException(Exception e) {
        String eventId = MDC.get(BaseHttpRequestInterceptor.HEADER_REQUEST_UUID_KEY);
        log.warn("[skipException] eventId = {}, cause = {}, errorMsg = {}", eventId, NestedExceptionUtils.getMostSpecificCause(e), NestedExceptionUtils.getMostSpecificCause(e).getMessage());
        return BaseResponse.fail(ErrorCode.SYSTEM_ERROR);
    }


    /**
     * http status: 400 AND result: FAIL
     * request parameter 에러
     *
     * @param e
     * @return
     */
    @ResponseBody
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(value = {MethodArgumentNotValidException.class})
    public BaseResponse<?> methodArgumentNotValidException(MethodArgumentNotValidException e) {
        String eventId = MDC.get(BaseHttpRequestInterceptor.HEADER_REQUEST_UUID_KEY);
        log.warn("[BaseException] eventId = {}, errorMsg = {}", eventId, NestedExceptionUtils.getMostSpecificCause(e).getMessage());
        BindingResult bindingResult = e.getBindingResult();
        FieldError fe = bindingResult.getFieldError();
        if (fe != null) {
            String message = "Request Error" + " " + fe.getField() + "=" + fe.getRejectedValue() + " (" + fe.getDefaultMessage() + ")";
            return BaseResponse.fail(message, ErrorCode.INVALID_REQUEST.name());
        } else {
            return BaseResponse.fail(ErrorCode.INVALID_REQUEST.getErrorMsg(), ErrorCode.INVALID_REQUEST.name());
        }
    }

    @ResponseBody
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(value = {HttpMessageNotReadableException.class})
    public BaseResponse<?> httpMessageNotReadableException(HttpMessageNotReadableException e, HttpServletRequest request) {
        String eventId = MDC.get(BaseHttpRequestInterceptor.HEADER_REQUEST_UUID_KEY);
        log.warn("[HttpMessageNotReadableException] eventId = {}, errorMsg = {}", eventId, NestedExceptionUtils.getMostSpecificCause(e).getMessage());

        String requiredFields = extractRequiredFields(request);
        String message = String.format("Request body is missing or invalid.%s Required fields: %s",
                System.lineSeparator(), requiredFields);

        return BaseResponse.fail(message, ErrorCode.INVALID_REQUEST.name());
    }

    private String extractRequiredFields(HttpServletRequest request) {
        try {
            HandlerExecutionChain handlerChain = requestMappingHandlerMapping.getHandler(request);
            if (handlerChain != null && handlerChain.getHandler() instanceof HandlerMethod handlerMethod) {

                for (MethodParameter parameter : handlerMethod.getMethodParameters()) {
                    if (parameter.hasParameterAnnotation(RequestBody.class)) {
                        Class<?> parameterType = parameter.getParameterType();
                        return extractFieldsFromClass(parameterType);
                    }
                }
            }
        } catch (Exception ex) {
            log.warn("Failed to extract required fields", ex);
        }
        return "Check API documentation for required fields";
    }

    private String extractFieldsFromClass(Class<?> clazz) {
        // Record 클래스의 경우
        if (clazz.isRecord()) {
            return Arrays.stream(clazz.getRecordComponents())
                    .map(rc -> rc.getName() + " (" + rc.getType().getSimpleName() + ")")
                    .collect(Collectors.joining(", "));
        }

        // 일반 클래스의 경우 필드 추출
        return Arrays.stream(clazz.getDeclaredFields())
                .filter(field -> !java.lang.reflect.Modifier.isStatic(field.getModifiers()))
                .map(field -> field.getName() + " (" + field.getType().getSimpleName() + ")")
                .collect(Collectors.joining(", "));
    }
}
