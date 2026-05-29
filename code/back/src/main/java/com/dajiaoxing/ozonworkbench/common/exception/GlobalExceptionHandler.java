package com.dajiaoxing.ozonworkbench.common.exception;

import com.dajiaoxing.ozonworkbench.common.result.ApiResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器。
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理业务异常。
     *
     * @param exception 业务异常对象
     * @return 统一失败返回
     */
    @ExceptionHandler(BizException.class)
    public ApiResult<Void> handleBizException(BizException exception) {
        return ApiResult.fail(exception.getMessage());
    }

    /**
     * 处理参数校验异常。
     *
     * @param exception 参数校验异常对象
     * @return 统一失败返回
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ApiResult<Void> handleValidationException(MethodArgumentNotValidException exception) {
        String message = exception.getBindingResult().getFieldErrors().stream()
            .findFirst()
            .map(fieldError -> fieldError.getField() + ":" + fieldError.getDefaultMessage())
            .orElse("参数校验失败");
        return ApiResult.fail(message);
    }

    /**
     * 处理未捕获的系统异常。
     *
     * @param exception 系统异常对象
     * @return 统一失败返回
     */
    @ExceptionHandler(Exception.class)
    public ApiResult<Void> handleException(Exception exception) {
        log.error("Unhandled exception", exception);
        return ApiResult.fail("系统异常，请稍后重试");
    }
}
