package com.project.tms.controller;

import com.project.tms.constant.MessageConst;
import com.project.tms.constant.ResConst;
import com.project.tms.enums.StatusEnum;
import com.project.tms.handler.ResponseHandler;
import com.project.tms.exception.UsernameAlreadyExistsException;
import com.project.tms.request.AuthRequest;
import com.project.tms.request.RegisterRequest;
import com.project.tms.service.AuthService;
import com.project.tms.util.JwtUtil;
import jakarta.validation.Valid;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private static final Logger logger = LogManager.getLogger(AuthController.class);

    private final AuthService authService;
    private final JwtUtil jwtUtil;

    public AuthController(AuthService authService, JwtUtil jwtUtil) {
        this.authService = authService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public ResponseEntity<Object> login(@Valid @RequestBody AuthRequest authRequest) {
        try {
            String token = authService.getToken(authRequest);

            HashMap<String, Object> response = new HashMap<>();
            response.put(ResConst.TOKEN, token);
            response.put(ResConst.TOKEN_TYPE, "Bearer");
            response.put(ResConst.EXPIRES_IN, jwtUtil.getExpiresInSeconds());
            response.put(ResConst.MESSAGE, MessageConst.LOGIN_SUCCESSFUL);
            return ResponseHandler.responseSuccess(StatusEnum.SUCCESS.code, StatusEnum.SUCCESS.status, response);
        } catch (AuthenticationException e) {
            logger.info("Login failed for user {}: {}", authRequest.getUsername(), e.getMessage());
            return ResponseHandler.responseError(StatusEnum.FAILED.code, StatusEnum.FAILED.status,
                    MessageConst.INVALID_CREDENTIALS, HttpStatus.UNAUTHORIZED);
        } catch (Exception e) {
            logger.error("Login error for user {}", authRequest.getUsername(), e);
            return ResponseHandler.responseError(StatusEnum.FAILED.code, StatusEnum.FAILED.status,
                    MessageConst.EXCEPTION_ENCOUNTERED, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/register")
    public ResponseEntity<Object> register(@Valid @RequestBody RegisterRequest registerRequest) {
        try {
            authService.register(registerRequest);

            HashMap<String, Object> response = new HashMap<>();
            response.put(ResConst.USERNAME, registerRequest.getUsername());
            response.put(ResConst.MESSAGE, MessageConst.REGISTER_SUCCESSFUL);
            return ResponseHandler.responseSuccess(StatusEnum.SUCCESS.code, StatusEnum.SUCCESS.status, response,
                    HttpStatus.CREATED);
        } catch (UsernameAlreadyExistsException e) {
            logger.info("Registration refused: username {} already exists", registerRequest.getUsername());
            return ResponseHandler.responseError(StatusEnum.FAILED.code, StatusEnum.FAILED.status,
                    MessageConst.USERNAME_ALREADY_EXISTS, HttpStatus.CONFLICT);
        } catch (IllegalArgumentException e) {
            return ResponseHandler.responseError(StatusEnum.FAILED.code, StatusEnum.FAILED.status,
                    e.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            logger.error("Registration error for user {}", registerRequest.getUsername(), e);
            return ResponseHandler.responseError(StatusEnum.FAILED.code, StatusEnum.FAILED.status,
                    MessageConst.EXCEPTION_ENCOUNTERED, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
