package com.example.ext.http;

import java.net.URI;
import java.net.http.HttpRequest;
import java.time.Duration;
import java.util.Collections;
import java.util.Map;

public abstract class ApiRequest {
    private static final Duration MAX_READ_TIMEOUT = Duration.ofSeconds(60);
    private String url;
    private Map<String, String> queryParams;
    private Map<String, String> headers;
    private Duration readTimeout = Duration.ofSeconds(30);

    public String getUrl() {
        return url;
    }

    protected void setUrl(String url) {
        this.url = url;
    }

    public Map<String, String> getQueryParams() {
        return queryParams != null ? Collections.unmodifiableMap(queryParams) : null;
    }

    protected void setQueryParams(Map<String, String> queryParams) {
        this.queryParams = queryParams;
    }

    public Map<String, String> getHeaders() {
        return headers != null ? Collections.unmodifiableMap(headers) : null;
    }

    protected void setHeaders(Map<String, String> headers) {
        this.headers = headers;
    }

    protected URI buildUri() {
        UriBuilder uriBuilder = new UriBuilder(getUrl());
        if (getQueryParams() != null) {
            uriBuilder.addParams(getQueryParams());
        }
        return uriBuilder.build();
    }

    protected HttpRequest.Builder createRequestBuilder() {
        HttpRequest.Builder builder = HttpRequest.newBuilder().uri(buildUri());
        if (getHeaders() != null) {
            getHeaders().forEach(builder::header);
        }
        if (readTimeout != null && readTimeout.compareTo(MAX_READ_TIMEOUT) > 0) {
            throw new IllegalArgumentException(
                    "Read timeout cannot exceed " + MAX_READ_TIMEOUT.getSeconds() + " seconds");
        }
        builder.timeout(readTimeout);
        return builder;
    }

    public abstract HttpRequest toHttpRequest();
}
