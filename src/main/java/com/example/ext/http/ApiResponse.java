package com.example.ext.http;

import com.example.util.JsonUtils;
import java.nio.charset.StandardCharsets;

public class ApiResponse<T> {
    private static final long MAX_JSON_SIZE = 10 * 1024 * 1024;

    private final int statusCode;
    private final String body;
    private final Class<T> responseType;

    public ApiResponse(int statusCode, String body, Class<T> responseType) {
        this.statusCode = statusCode;
        this.body = body;
        this.responseType = responseType;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getBody() {
        return body;
    }

    public T getBodyAsObject() {
        if (responseType == String.class) {
            return responseType.cast(body);
        }

        long bodyBytes = body.getBytes(StandardCharsets.UTF_8).length;
        if (bodyBytes > MAX_JSON_SIZE) {
            throw new RuntimeException("JSON payload exceeds maximum size limit: " + bodyBytes + " bytes");
        }

        return JsonUtils.fromJson(body, responseType);
    }
}
