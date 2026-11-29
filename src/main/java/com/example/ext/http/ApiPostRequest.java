package com.example.ext.http;

import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublisher;
import java.net.http.HttpRequest.BodyPublishers;
import java.util.Map;

public class ApiPostRequest extends ApiRequest {

    private String postBody;

    @Override
    public HttpRequest toHttpRequest() {
        BodyPublisher body = postBody != null ? BodyPublishers.ofString(postBody) : BodyPublishers.noBody();
        return createRequestBuilder().POST(body).build();
    }

    public ApiPostRequest url(String url) {
        setUrl(url);
        return this;
    }

    public ApiPostRequest queryParams(Map<String, String> params) {
        setQueryParams(params);
        return this;
    }

    public ApiPostRequest headers(Map<String, String> headers) {
        setHeaders(headers);
        return this;
    }

    public ApiPostRequest body(String body) {
        this.postBody = body;
        return this;
    }

    public static ApiPostRequest of(String url) {
        return new ApiPostRequest().url(url);
    }
}
