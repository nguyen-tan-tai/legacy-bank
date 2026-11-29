package com.example.http;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.junit.jupiter.api.Test;

import com.example.ext.http.ApiGetRequest;

public class ApiGetRequestTest {

    @Test
    public void testBasicGet() {
        ApiGetRequest request = ApiGetRequest.of("http://example.com");
        assertNotNull(request.toHttpRequest());
        assertEquals("GET", request.toHttpRequest().method());
    }

    @Test
    public void testGetWithHeaders() {
        ApiGetRequest request = ApiGetRequest.of("http://example.com")
                .headers(Map.of("Accept", "application/json"));
        assertNotNull(request.toHttpRequest());
    }

    @Test
    public void testGetWithQueryParams() {
        ApiGetRequest request = ApiGetRequest.of("http://example.com")
                .queryParams(Map.of("id", "123"));
        String url = request.toHttpRequest().uri().toString();
        assertTrue(url.contains("id=123"));
    }

    @Test
    public void testBuilderPattern() {
        ApiGetRequest request = new ApiGetRequest()
                .url("http://example.com/users")
                .queryParams(Map.of("page", "1"))
                .headers(Map.of("Authorization", "Bearer token"));
        
        assertNotNull(request.toHttpRequest());
        assertEquals("GET", request.toHttpRequest().method());
    }

    @Test
    public void testNoBodyInGet() {
        ApiGetRequest request = ApiGetRequest.of("http://example.com");
        assertNull(request.toHttpRequest().bodyPublisher().orElse(null));
    }
}
