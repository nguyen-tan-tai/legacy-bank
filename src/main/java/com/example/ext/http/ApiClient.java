package com.example.ext.http;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ApiClient {
    private static final GuardedStringBodyHandler GUARD_STRING_HANDLER = new GuardedStringBodyHandler(1024 * 1024);
    private static final Duration CONNECTION_TIMEOUT = Duration.ofSeconds(5);
    private final HttpClient httpClient;

    public ApiClient() {
        this.httpClient = HttpClient.newBuilder().connectTimeout(CONNECTION_TIMEOUT).build();
    }

    public ApiClient(HttpClient httpClient) {
        this.httpClient = httpClient;
    }

    public ApiResponse request(HttpRequest request) {
        try {
            HttpResponse<String> response = httpClient.send(request, GUARD_STRING_HANDLER);
            int statusCode = response.statusCode();
            String responseBody = response.body();
            return new ApiResponse(statusCode, responseBody);
        } catch (IOException e) {
            throw new ApiRequestException("Failed to send HTTP request", e);
        } catch (InterruptedException e) {
            throw new ApiRequestException("HTTP request was interrupted", e);
        }
    }

    public static HttpResponse.BodyHandler<String> stringResponseWithGuardSizeHandler(int maxResponseSize) {
        return new GuardedStringBodyHandler(maxResponseSize);
    }

    public static abstract class ApiException extends RuntimeException {
        public ApiException(String message) {
            super(message);
        }

        public ApiException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    public static class ApiRequestException extends ApiException {
        public ApiRequestException(String message) {
            super(message);
        }

        public ApiRequestException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    public static class ApiResponseException extends ApiException {
        public ApiResponseException(String message) {
            super(message);
        }

        public ApiResponseException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    public static class ApiResponseSizeException extends ApiResponseException {
        public ApiResponseSizeException(String message) {
            super(message);
        }

        public ApiResponseSizeException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    public static class ApiHttpException extends ApiException {
        private final int statusCode;
        private final String responseBody;

        public ApiHttpException(String message, int statusCode, String responseBody) {
            super(message);
            this.statusCode = statusCode;
            this.responseBody = responseBody;
        }

        public int getStatusCode() {
            return statusCode;
        }

        public String getResponseBody() {
            return responseBody;
        }

        public boolean isClientError() {
            return statusCode >= 400 && statusCode < 500;
        }

        public boolean isServerError() {
            return statusCode >= 500 && statusCode < 600;
        }
    }
}
