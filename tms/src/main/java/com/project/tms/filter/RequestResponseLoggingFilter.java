package com.project.tms.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.Collections;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Component
@Order(1)
public class RequestResponseLoggingFilter extends OncePerRequestFilter {
    private static final Logger logger = LogManager.getLogger(RequestResponseLoggingFilter.class);

    // Most request bytes kept for logging; larger bodies are still passed through in full, only the log is cut off.
    private static final int MAX_LOGGED_REQUEST_BODY_BYTES = 10 * 1024;

    static final String MASK = "****";

    // Headers whose values are credentials (compared case-insensitively).
    private static final Set<String> SENSITIVE_HEADERS = Set.of(
            "authorization", "proxy-authorization", "cookie", "set-cookie", "x-api-key");

    /*
     * A JSON string field whose name contains password, token or secret (any case), e.g.
     * "password":"...", "token":"...", "refreshToken":"...", "clientSecret":"...".
     * The value may contain escaped quotes, and may be cut off without its closing quote
     * when the body is longer than the logging limit.
     */
    private static final Pattern SENSITIVE_JSON_FIELD = Pattern.compile(
            "(\"[^\"]*(?i:password|passwd|token|secret)[^\"]*\"\\s*:\\s*)\"(?:[^\"\\\\]|\\\\.)*\"?");

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        ContentCachingRequestWrapper requestWrapper = new ContentCachingRequestWrapper(request, MAX_LOGGED_REQUEST_BODY_BYTES);
        ContentCachingResponseWrapper responseWrapper = new ContentCachingResponseWrapper(response);

        long startTime = System.currentTimeMillis();

        filterChain.doFilter(requestWrapper, responseWrapper);

        long timeTaken = System.currentTimeMillis() - startTime;

        //log request
        String requestBody = maskBody(getStringValue(requestWrapper.getContentAsByteArray(), request.getCharacterEncoding()));
        String queryString = request.getQueryString() == null ? "" : "?" + request.getQueryString();

        logger.info("""
                REQ:
                Method: {}
                Path: {}{}
                Headers: {}
                Body: {}
                """, request.getMethod(), request.getRequestURI(), queryString, getHeaders(request), requestBody);

        //log response
        String responseBody = maskBody(getStringValue(responseWrapper.getContentAsByteArray(), responseWrapper.getCharacterEncoding()));

        logger.info("""
                RES: [{}ms]
                Status: {}
                Headers: {}
                Body: {}
                """, timeTaken, response.getStatus(), getResponseHeaders(responseWrapper), responseBody);

        responseWrapper.copyBodyToResponse();
    }

    private String getHeaders(HttpServletRequest request){
        return Collections.list(request.getHeaderNames()).stream()
                .map(headerName -> headerName + ": " + maskHeader(headerName, request.getHeader(headerName)))
                .collect(Collectors.joining(","));

    }

    private String getResponseHeaders(HttpServletResponse response){
        return response.getHeaderNames().stream()
                .map(headerName -> headerName + ": " + maskHeader(headerName, response.getHeader(headerName)))
                .collect(Collectors.joining(","));
    }

    /**
     * Hides the value of credential headers. For "Bearer ..." and "Basic ..." the scheme is kept,
     * so the log still shows which kind of credential was sent.
     */
    static String maskHeader(String headerName, String value) {
        if (value == null || !SENSITIVE_HEADERS.contains(headerName.toLowerCase())) {
            return value;
        }
        int space = value.indexOf(' ');
        if (space > 0 && headerName.toLowerCase().endsWith("authorization")) {
            return value.substring(0, space) + " " + MASK;
        }
        return MASK;
    }

    /**
     * Replaces the values of password, token and secret fields in a JSON body with a mask.
     */
    static String maskBody(String body) {
        if (body == null || body.isEmpty()) {
            return body;
        }
        return SENSITIVE_JSON_FIELD.matcher(body).replaceAll("$1\"" + MASK + "\"");
    }

    private String getStringValue(byte[] contentAsByteArray, String characterEncoding){
        try{
            return new String(contentAsByteArray, characterEncoding);
        }catch (UnsupportedEncodingException e){
            logger.error("Error getting string value from byte array", e);
            return "";
        }
    }
}
