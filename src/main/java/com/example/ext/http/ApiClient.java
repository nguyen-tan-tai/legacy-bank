package com.example.ext.http;

import java.io.IOException;
import java.io.InputStream;
import java.net.SocketTimeoutException;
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
        if (request == null) {
            throw new IllegalArgumentException("ApiRequest cannot be null");
        }
        try {
            HttpResponse<InputStream> response = httpClient.send(request.toHttpRequest(),
                    HttpResponse.BodyHandlers.ofInputStream());
            try (InputStream is = response.body()) {
                byte[] bytes = is.readNBytes(MAX_RESPONSE_SIZE_IN_BYTE + 1);
                if (bytes.length > MAX_RESPONSE_SIZE_IN_BYTE) {
                    throw new RuntimeException("Api response exceeded " + MAX_RESPONSE_SIZE_IN_BYTE + " bytes");
                }
                String body = new String(bytes, StandardCharsets.UTF_8);
                return new ApiResponse<T>(response.statusCode(), body, responseType);
            }
        } catch (SocketTimeoutException e) {
            throw new RuntimeException("Api request timeout", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Api request interrupted", e);
        } catch (IOException e) {
            throw new RuntimeException("Api request failed", e);
        }
    }
}