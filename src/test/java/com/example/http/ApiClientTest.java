package com.example.http;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.http.HttpClient;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.example.ext.http.ApiClient;
import com.example.ext.http.ApiGetRequest;
import com.example.ext.http.ApiPostRequest;
import com.example.ext.http.ApiResponse;

public class ApiClientTest {

    private ApiClient apiClient;
    private HttpClient mockHttpClient;

    @BeforeEach
    public void setUp() throws IOException, InterruptedException {
        mockHttpClient = mock(HttpClient.class);
        apiClient = new ApiClient(mockHttpClient);
    }

    @Test
    public void testApiClientCreation() {
        assertNotNull(apiClient);
    }

    @Test
    public void testGetRequest200Success() throws IOException, InterruptedException {
        HttpResponse<InputStream> mockResponse = createMockResponse(200, "{\"status\":\"ok\"}");
        when(mockHttpClient.send(any(), any())).thenReturn((HttpResponse) mockResponse);

        ApiGetRequest request = ApiGetRequest.of("http://localhost.example");
        ApiResponse<String> response = apiClient.request(request, String.class);

        assertEquals(200, response.getStatusCode());
    }

    @Test
    public void testGetRequest404NotFound() throws IOException, InterruptedException {
        HttpResponse<InputStream> mockResponse = createMockResponse(404, "Not Found");
        when(mockHttpClient.send(any(), any())).thenReturn((HttpResponse) mockResponse);

        ApiGetRequest request = ApiGetRequest.of("http://localhost.example/notfound");
        ApiResponse<String> response = apiClient.request(request, String.class);

        assertEquals(404, response.getStatusCode());
    }

    @Test
    public void testGetRequest500ServerError() throws IOException, InterruptedException {
        HttpResponse<InputStream> mockResponse = createMockResponse(500, "Internal Server Error");
        when(mockHttpClient.send(any(), any())).thenReturn((HttpResponse) mockResponse);

        ApiGetRequest request = ApiGetRequest.of("http://localhost.example");
        ApiResponse<String> response = apiClient.request(request, String.class);

        assertEquals(500, response.getStatusCode());
    }

    @Test
    public void testPostRequest201Created() throws IOException, InterruptedException {
        HttpResponse<InputStream> mockResponse = createMockResponse(201, "{\"id\":123}");
        when(mockHttpClient.send(any(), any())).thenReturn((HttpResponse) mockResponse);

        ApiPostRequest request = ApiPostRequest.of("http://localhost.example/users").body("{\"name\":\"John\"}");
        ApiResponse<String> response = apiClient.request(request, String.class);

        assertEquals(201, response.getStatusCode());
    }

    @Test
    public void testPostRequest400BadRequest() throws IOException, InterruptedException {
        HttpResponse<InputStream> mockResponse = createMockResponse(400, "Invalid request");
        when(mockHttpClient.send(any(), any())).thenReturn((HttpResponse) mockResponse);

        ApiPostRequest request = ApiPostRequest.of("http://localhost.example/users").body("{invalid json}");
        ApiResponse<String> response = apiClient.request(request, String.class);

        assertEquals(400, response.getStatusCode());
    }

    @Test
    public void testGetRequestWithHeaders() throws IOException, InterruptedException {
        HttpResponse<InputStream> mockResponse = createMockResponse(200, "OK");
        when(mockHttpClient.send(any(), any())).thenReturn((HttpResponse) mockResponse);

        ApiGetRequest request = ApiGetRequest.of("http://localhost.example")
                .headers(java.util.Map.of("Accept", "application/json"));
        ApiResponse<String> response = apiClient.request(request, String.class);

        assertEquals(200, response.getStatusCode());
    }

    @Test
    public void testPostRequestWithHeaders() throws IOException, InterruptedException {
        HttpResponse<InputStream> mockResponse = createMockResponse(201, "{\"id\":1}");
        when(mockHttpClient.send(any(), any())).thenReturn((HttpResponse) mockResponse);

        ApiPostRequest request = ApiPostRequest.of("http://localhost.example/users")
                .headers(java.util.Map.of("Content-Type", "application/json")).body("{\"name\":\"Alice\"}");
        ApiResponse<String> response = apiClient.request(request, String.class);

        assertEquals(201, response.getStatusCode());
    }

    @Test
    public void testEmptyResponse() throws IOException, InterruptedException {
        HttpResponse<InputStream> mockResponse = createMockResponse(204, "");
        when(mockHttpClient.send(any(), any())).thenReturn((HttpResponse) mockResponse);

        ApiGetRequest request = ApiGetRequest.of("http://localhost.example");
        ApiResponse<String> response = apiClient.request(request, String.class);

        assertEquals(204, response.getStatusCode());
        assertEquals("", response.getBody());
    }

    @Test
    public void testInterruptedRequestPreservesInterruptFlag() throws IOException, InterruptedException {
        when(mockHttpClient.send(any(), any())).thenThrow(new InterruptedException("interrupted"));

        ApiGetRequest request = ApiGetRequest.of("http://localhost.example");

        assertThrows(RuntimeException.class, () -> apiClient.request(request, String.class));
        assertTrue(Thread.currentThread().isInterrupted());
        Thread.interrupted();
    }

    @Test
    public void testResponseSizeExceedsLimit() throws IOException, InterruptedException {
        // Create a response larger than MAX_RESPONSE_SIZE_IN_BYTE (10 MB)
        byte[] largeBody = new byte[11 * 1024 * 1024];
        for (int i = 0; i < largeBody.length; i++) {
            largeBody[i] = 'x';
        }
        
        HttpResponse<InputStream> mockResponse = mock(HttpResponse.class);
        when(mockResponse.statusCode()).thenReturn(200);
        when(mockResponse.body()).thenReturn(new ByteArrayInputStream(largeBody));
        when(mockHttpClient.send(any(), any())).thenReturn((HttpResponse) mockResponse);

        ApiGetRequest request = ApiGetRequest.of("http://localhost.example");
        
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> apiClient.request(request, String.class));
        assertTrue(exception.getMessage().contains("Api response exceeded"));
    }

    @SuppressWarnings("unchecked")
    private HttpResponse<InputStream> createMockResponse(int statusCode, String body) {
        HttpResponse<InputStream> mockResponse = (HttpResponse<InputStream>) mock(HttpResponse.class);
        when(mockResponse.statusCode()).thenReturn(statusCode);
        when(mockResponse.body()).thenReturn(new ByteArrayInputStream(body.getBytes(StandardCharsets.UTF_8)));
        return mockResponse;
    }
}
