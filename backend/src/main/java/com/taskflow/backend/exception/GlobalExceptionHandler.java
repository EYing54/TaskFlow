package com.taskflow.backend.exception;

import java.util.Objects;

import org.springframework.context.MessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.taskflow.backend.dto.MessageResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理请求体对象校验失败
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<MessageResponse> handleBodyValidation(
            MethodArgumentNotValidException exception) {

        String message = exception.getBindingResult()
                .getAllErrors()
                .stream()
                .map(MessageSourceResolvable::getDefaultMessage)
                .filter(Objects::nonNull)
                .findFirst()
                .orElse("请求参数不合法");

        return ResponseEntity.badRequest()
                .body(new MessageResponse(message));
    }

    /**
     * 处理Controller方法参数校验失败
     */
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<MessageResponse> handleMethodValidation(
            HandlerMethodValidationException exception) {

        if (exception.isForReturnValue()) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse("服务器内部错误"));
        }

        String message = exception.getParameterValidationResults()
                .stream()
                .flatMap(result -> result.getResolvableErrors().stream())
                .map(MessageSourceResolvable::getDefaultMessage)
                .filter(Objects::nonNull)
                .findFirst()
                .orElse("请求参数不合法");

        return ResponseEntity.badRequest()
                .body(new MessageResponse(message));
    }

    /**
     * 处理请求参数类型转换失败
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<MessageResponse> handleTypeMismatch(
            MethodArgumentTypeMismatchException exception) {

        return ResponseEntity.badRequest()
                .body(new MessageResponse("请求参数类型错误"));
    }

    /**
     * 处理请求体缺失或JSON格式错误
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<MessageResponse> handleUnreadableMessage(
            HttpMessageNotReadableException exception) {

        return ResponseEntity.badRequest()
                .body(new MessageResponse("请求体缺失或格式错误"));
    }
}