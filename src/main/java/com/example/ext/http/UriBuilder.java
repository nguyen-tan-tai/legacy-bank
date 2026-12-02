package com.example.ext.http;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

public class UriBuilder {
    private final String baseUrl;
    private final Map<String, String> queryParams;

    public UriBuilder(String baseUrl) {
        if (baseUrl == null || baseUrl.trim().isEmpty()) {
            throw new IllegalArgumentException("Base URL cannot be null or empty");
        }

        String trimmedUrl = baseUrl.trim();
        if (!trimmedUrl.startsWith("http://") && !trimmedUrl.startsWith("https://")) {
            throw new IllegalArgumentException("URL must use http:// or https:// scheme");
        }

        this.baseUrl = trimmedUrl;
        this.queryParams = new LinkedHashMap<>();
    }

    public UriBuilder addParam(String key, String value) {
        if (key == null || key.trim().isEmpty()) {
            throw new IllegalArgumentException("Parameter key cannot be null or empty");
        }
        queryParams.put(key, value);
        return this;
    }

    public UriBuilder addParams(Map<String, String> params) {
        if (params != null) {
            params.forEach(this::addParam);
        }
        return this;
    }

    public URI build() {
        if (queryParams.isEmpty()) {
            return URI.create(baseUrl);
        }

        StringBuilder urlBuilder = new StringBuilder(baseUrl);
        boolean isFirstParam = !baseUrl.contains("?");

        for (Map.Entry<String, String> entry : queryParams.entrySet()) {
            urlBuilder.append(isFirstParam ? "?" : "&");
            urlBuilder.append(encodeParam(entry.getKey()));

            if (entry.getValue() != null) {
                urlBuilder.append("=").append(encodeParam(entry.getValue()));
            }

            isFirstParam = false;
        }

        return URI.create(urlBuilder.toString());
    }

    private static String encodeParam(String param) {
        try {
            return URLEncoder.encode(param, StandardCharsets.UTF_8.name());
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to encode parameter: " + param, e);
        }
    }

    @Override
    public String toString() {
        return build().toString();
    }

    public static UriBuilder of(String baseUrl) {
        return new UriBuilder(baseUrl);
    }
}
