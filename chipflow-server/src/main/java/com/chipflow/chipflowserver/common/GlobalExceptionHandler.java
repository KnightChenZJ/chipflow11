package com.chipflow.chipflowserver.common;

import com.chipflow.chipflowserver.iot.IotdaIntegrationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;


@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理业务参数异常
     */
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Void> handleIllegalArgument(
            IllegalArgumentException e) {

        return new ApiResponse<>(400, e.getMessage(), null);
    }

    /**
     * 处理 DTO 参数校验异常
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Void> handleValidation(
            MethodArgumentNotValidException e) {

        String message = e.getBindingResult()
                .getFieldErrors()
                .stream()
                .findFirst()
                .map(error -> error.getDefaultMessage())
                .orElse("请求参数不合法");

        return new ApiResponse<>(400, message, null);
    }

    /**
     * 处理数据库唯一约束冲突
     */
    @ExceptionHandler(DuplicateKeyException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiResponse<Void> handleDuplicateKey(
            DuplicateKeyException e) {

        return new ApiResponse<>(409, "数据已存在，不能重复添加", null);
    }

    /**
     * 处理其他系统异常
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ApiResponse<Void> handleException(Exception e) {

        // 打印完整异常堆栈
        e.printStackTrace();

        return new ApiResponse<>(500, "服务器内部错误", null);
    }

    @ExceptionHandler(IotdaIntegrationException.class)
    @ResponseStatus(HttpStatus.BAD_GATEWAY)
    public ApiResponse<Void> handleIotdaException(
            IotdaIntegrationException e
    ) {

        return new ApiResponse<>(
                502,
                e.getMessage(),
                null
        );
    }


}