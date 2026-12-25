package com.contract.utils.exceptionHandler;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;


import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.ConstraintViolationException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler
        implements AuthenticationEntryPoint, AccessDeniedHandler {

    private static final Logger logger =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private final ObjectMapper objectMapper;

    public GlobalExceptionHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    // ساخت مستقیم پاسخ JSON
    private Map<String, Object> createError(
            HttpStatus status,
            String message,
            String path) {

        Map<String, Object> response = new HashMap<>();

        response.put("timestamp", LocalDateTime.now());
        response.put("status", status.value());
        response.put("error", status.getReasonPhrase());
        response.put("message", message);
        response.put("path", path);
        response.put("validationErrors", null);

        return response;
    }

    // پاسخ مشترک برای Exceptionهای Controller
    private ResponseEntity<Map<String, Object>> buildResponse(
            HttpStatus status,
            String message,
            HttpServletRequest request) {

        return ResponseEntity
                .status(status)
                .contentType(MediaType.APPLICATION_JSON)
                .body(createError(
                        status,
                        message,
                        request.getRequestURI()
                ));
    }

    // 404 - اطلاعات پیدا نشد
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(
            ResourceNotFoundException ex,
            HttpServletRequest request) {

        return buildResponse(
                HttpStatus.NOT_FOUND,
                ex.getMessage(),
                request
        );
    }

    // 400 - خطای کسب و کار
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Map<String, Object>> handleBusiness(
            BusinessException ex,
            HttpServletRequest request) {

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                ex.getMessage(),
                request
        );
    }

    // 400 - خطای اعتبارسنجی
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        Map<String, String> errors = new HashMap<>();

        for (FieldError error :
                ex.getBindingResult().getFieldErrors()) {

            errors.put(
                    error.getField(),
                    error.getDefaultMessage()
            );
        }

        Map<String, Object> response = createError(
                HttpStatus.BAD_REQUEST,
                "اطلاعات ارسالی نامعتبر است. لطفاً اطلاعات را بررسی کنید.",
                request.getRequestURI()
        );

        response.put("validationErrors", errors);

        return ResponseEntity
                .badRequest()
                .body(response);
    }

    // 400 - خطای اعتبارسنجی پارامترها
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Map<String, Object>> handleConstraint(
            ConstraintViolationException ex,
            HttpServletRequest request) {

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "مقادیر وارد شده معتبر نیستند.",
                request
        );
    }

    // 400 - پارامتر اجباری ارسال نشده
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Map<String, Object>> handleMissingParameter(
            MissingServletRequestParameterException ex,
            HttpServletRequest request) {

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "پارامتر " + ex.getParameterName() + " الزامی است.",
                request
        );
    }

    // 400 - نوع پارامتر نامعتبر
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex,
            HttpServletRequest request) {

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "نوع پارامتر ارسالی نامعتبر است.",
                request
        );
    }

    // 400 - JSON نامعتبر
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleJsonError(
            HttpMessageNotReadableException ex,
            HttpServletRequest request) {

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "ساختار اطلاعات ارسالی نامعتبر است.",
                request
        );
    }

    // 400 - ورودی نامعتبر
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgument(
            IllegalArgumentException ex,
            HttpServletRequest request) {

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "یکی از مقادیر وارد شده نامعتبر است.",
                request
        );
    }

    // 409 - خطای محدودیت دیتابیس
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> handleDatabaseError(
            DataIntegrityViolationException ex,
            HttpServletRequest request) {

        logger.error("Database error", ex);

        return buildResponse(
                HttpStatus.CONFLICT,
                "اطلاعات تکراری است یا با اطلاعات موجود در سیستم تعارض دارد.",
                request
        );
    }

    // 405 - متد HTTP نامعتبر
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Map<String, Object>> handleMethodError(
            HttpRequestMethodNotSupportedException ex,
            HttpServletRequest request) {

        return buildResponse(
                HttpStatus.METHOD_NOT_ALLOWED,
                "عملیات درخواستی توسط سرور پشتیبانی نمی‌شود.",
                request
        );
    }

    // 500 - Runtime Exception
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> handleRuntime(
            RuntimeException ex,
            HttpServletRequest request) {

        logger.error("Runtime exception", ex);

        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "خطای غیرمنتظره‌ای رخ داده است. لطفاً مجدداً تلاش کنید.",
                request
        );
    }

    // 500 - سایر Exceptionها
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneral(
            Exception ex,
            HttpServletRequest request) {

        logger.error("Unexpected exception", ex);

        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "خطایی در پردازش درخواست رخ داده است.",
                request
        );
    }

    // 401 - عدم احراز هویت در Spring Security
    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException ex)
            throws IOException {

        writeSecurityError(
                response,
                HttpStatus.UNAUTHORIZED,
                "احراز هویت انجام نشد. لطفاً مجدداً وارد سیستم شوید.",
                request.getRequestURI()
        );
    }

    // 403 - عدم مجوز دسترسی در Spring Security
    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException ex)
            throws IOException {

        writeSecurityError(
                response,
                HttpStatus.FORBIDDEN,
                "شما مجوز یا سطح دسترسی لازم برای انجام این عملیات را ندارید.",
                request.getRequestURI()
        );
    }

    // تولید مستقیم JSON برای خطاهای امنیتی
    private void writeSecurityError(
            HttpServletResponse response,
            HttpStatus status,
            String message,
            String path) throws IOException {

        response.setStatus(status.value());

        response.setContentType(
                MediaType.APPLICATION_JSON_VALUE
        );

        response.setCharacterEncoding(
                StandardCharsets.UTF_8.name()
        );

        objectMapper.writeValue(
                response.getOutputStream(),
                createError(status, message, path)
        );
    }
}
