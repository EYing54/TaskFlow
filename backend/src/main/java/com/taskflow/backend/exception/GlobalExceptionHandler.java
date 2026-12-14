package com.taskflow.backend.exception;

import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.context.MessageSourceResolvable;
import org.springframework.dao.DataAccessException;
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

        private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

        /**
         * 处理业务异常
         */
        @ExceptionHandler(BusinessException.class)
        public ResponseEntity<MessageResponse> handleBusinessException(
                        BusinessException exception) {

                return ResponseEntity
                                .status(exception.getStatus())
                                .body(new MessageResponse(exception.getMessage()));
        }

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

                        log.error("接口返回值校验失败", exception);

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

        /**
         * 处理数据库访问异常
         */
        @ExceptionHandler(DataAccessException.class)
        public ResponseEntity<MessageResponse> handleDataAccessException(
                        DataAccessException exception) {

                log.error("数据库操作失败", exception);

                return ResponseEntity
                                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(new MessageResponse("数据库操作失败，请稍后重试"));
        }

        /**
         * 处理程序内部状态异常
         */
        @ExceptionHandler(IllegalStateException.class)
        public ResponseEntity<MessageResponse> handleIllegalState(
                        IllegalStateException exception) {

                log.error("程序内部状态异常", exception);

                return ResponseEntity
                                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(new MessageResponse("服务器内部错误"));
        }
}