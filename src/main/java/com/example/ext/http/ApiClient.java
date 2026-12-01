package com.example.ext.http;

import java.io.IOException;
import java.io.InputStream;
import java.net.http.HttpClient;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ApiClient {
    private static final int MAX_RESPONSE_SIZE_IN_BYTE = 10 * 1024 * 1024; // 10 MB
    private static final Duration CONNECTION_TIMEOUT = Duration.ofSeconds(5);
    private final HttpClient httpClient;

    public ApiClient() {
        this.httpClient = HttpClient.newBuilder().connectTimeout(CONNECTION_TIMEOUT).build();
    }

    public ApiClient(HttpClient httpClient) {
        this.httpClient = httpClient;
    }

    public <T> ApiResponse<T> request(ApiRequest request, Class<T> responseType) {
        HttpResponse<InputStream> response = sendRequest(request);
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            String errorBody = readErrorBody(response.body());
            throw new ApiHttpException("Http request failed with status " + response.statusCode(),
                    response.statusCode(), errorBody);
        }
        InputStream body = response.body();
        try {
            byte[] bytes = body.readNBytes(MAX_RESPONSE_SIZE_IN_BYTE + 1);
            if (bytes.length > MAX_RESPONSE_SIZE_IN_BYTE) {
                throw new ApiResponseSizeException("Api response exceeded " + MAX_RESPONSE_SIZE_IN_BYTE + " bytes");
            }
            String bodyText = new String(bytes, StandardCharsets.UTF_8);
            return new ApiResponse<>(response.statusCode(), bodyText, responseType);
        } catch (IOException e) {
            throw new ApiResponseException("Failed to read response body", e);
        } finally {
            try {
                body.close();
            } catch (IOException e) {
                // Silently ignore
            }
        }
    }

    private String readErrorBody(InputStream stream) {
        try {
            byte[] bytes = stream.readNBytes(1024);
            return new String(bytes, StandardCharsets.UTF_8);
        } catch (IOException e) {
            return "";
        }
    }

    private HttpResponse<InputStream> sendRequest(ApiRequest request) {
        try {
            return httpClient.send(request.toHttpRequest(), HttpResponse.BodyHandlers.ofInputStream());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiRequestException("Api request interrupted", e);
        } catch (IOException e) {
            throw new ApiRequestException("Api request failed", e);
        }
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
