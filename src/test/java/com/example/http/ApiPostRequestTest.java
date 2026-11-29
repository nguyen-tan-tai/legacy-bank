package com.example.http;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.junit.jupiter.api.Test;

import com.example.ext.http.ApiPostRequest;

public class ApiPostRequestTest {

    @Test
    public void testBasicPost() {
        ApiPostRequest request = ApiPostRequest.of("http://example.com");
        assertNotNull(request.toHttpRequest());
        assertEquals("POST", request.toHttpRequest().method());
    }

    @Test
    public void testPostWithBody() {
        String jsonBody = "{\"name\":\"John\"}";
        ApiPostRequest request = ApiPostRequest.of("http://example.com")
                .body(jsonBody);
        assertNotNull(request.toHttpRequest());
        assertTrue(request.toHttpRequest().bodyPublisher().isPresent());
    }

    @Test
    public void testPostWithHeaders() {
        ApiPostRequest request = ApiPostRequest.of("http://example.com")
                .headers(Map.of("Content-Type", "application/json"));
        assertNotNull(request.toHttpRequest());
    }

    @Test
    public void testPostWithQueryParams() {
        ApiPostRequest request = ApiPostRequest.of("http://example.com")
                .queryParams(Map.of("id", "123"))
                .body("{\"status\":\"active\"}");
        
        String url = request.toHttpRequest().uri().toString();
        assertTrue(url.contains("id=123"));
    }

    @Test
    public void testPostWithoutBody() {
        ApiPostRequest request = ApiPostRequest.of("http://example.com");
        assertTrue(request.toHttpRequest().bodyPublisher().isPresent());
    }

    @Test
    public void testBuilderPattern() {
        ApiPostRequest request = new ApiPostRequest()
                .url("http://example.com/users")
                .headers(Map.of("Content-Type", "application/json"))
                .body("{\"name\":\"Alice\"}");
        
        assertEquals("POST", request.toHttpRequest().method());
    }
}
