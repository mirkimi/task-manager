package com.project.tms.handler;

import com.project.tms.constant.MessageConst;
import com.project.tms.enums.StatusEnum;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Turns request errors from any controller into the project's standard error response.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LogManager.getLogger(GlobalExceptionHandler.class);

    /**
     * A {@code @Valid} request body broke one of its constraints, e.g. {@code @NotBlank} or {@code @Size}.
     * Responds 400 with the message of the first broken constraint.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Object> handleValidationFailure(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getAllErrors().stream()
                .findFirst()
                .map(ObjectError::getDefaultMessage)
                .orElse(MessageConst.INVALID_REQUEST_BODY);
        return ResponseHandler.responseError(StatusEnum.FAILED.code, StatusEnum.FAILED.status, message,
                HttpStatus.BAD_REQUEST);
    }

    /**
     * The request body is missing or isn't valid JSON for the target class, so it never reached validation.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Object> handleUnreadableBody(HttpMessageNotReadableException e) {
        // Logged without the exception itself, whose message can quote part of the body
        logger.info("Unreadable request body: {}", e.getClass().getSimpleName());
        return ResponseHandler.responseError(StatusEnum.FAILED.code, StatusEnum.FAILED.status,
                MessageConst.INVALID_REQUEST_BODY, HttpStatus.BAD_REQUEST);
    }
}
