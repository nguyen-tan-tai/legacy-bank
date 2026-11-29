package com.example.ext.http;

import java.net.http.HttpRequest;
import java.util.Map;

public class ApiGetRequest extends ApiRequest {

    @Override
    public HttpRequest toHttpRequest() {
        return createRequestBuilder().GET().build();
    }

    public ApiGetRequest url(String url) {
        setUrl(url);
        return this;
    }

    public ApiGetRequest queryParams(Map<String, String> params) {
        setQueryParams(params);
        return this;
    }

    public ApiGetRequest headers(Map<String, String> headers) {
        setHeaders(headers);
        return this;
    }

    public static ApiGetRequest of(String url) {
        return new ApiGetRequest().url(url);
    }
}
