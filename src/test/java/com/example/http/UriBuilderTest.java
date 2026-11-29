package com.example.http;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.example.ext.http.UriBuilder;

public class UriBuilderTest {

    @Test
    public void testBasicUrl() {
        UriBuilder builder = new UriBuilder("http://example.com");
        URI uri = builder.build();
        assertEquals("http://example.com", uri.toString());
    }

    @Test
    public void testAddSingleParam() {
        UriBuilder builder = new UriBuilder("http://example.com");
        URI uri = builder.addParam("key", "value").build();
        assertEquals("http://example.com?key=value", uri.toString());
    }

    @Test
    public void testAddMultipleParams() {
        UriBuilder builder = new UriBuilder("http://example.com");
        URI uri = builder.addParam("key1", "value1")
                .addParam("key2", "value2")
                .build();
        assertTrue(uri.toString().contains("key1=value1"));
        assertTrue(uri.toString().contains("key2=value2"));
    }

    @Test
    public void testAddParamsMap() {
        UriBuilder builder = new UriBuilder("http://example.com");
        Map<String, String> params = Map.of("id", "123", "name", "John");
        URI uri = builder.addParams(params).build();
        assertTrue(uri.toString().contains("id=123"));
        assertTrue(uri.toString().contains("name=John"));
    }

    @Test
    public void testUrlEncoding() {
        UriBuilder builder = new UriBuilder("http://example.com");
        URI uri = builder.addParam("key", "hello world").build();
        assertTrue(uri.toString().contains("hello+world") || uri.toString().contains("hello%20world"));
    }

    @Test
    public void testNullBaseUrl() {
        assertThrows(IllegalArgumentException.class, () -> new UriBuilder(null));
    }

    @Test
    public void testEmptyBaseUrl() {
        assertThrows(IllegalArgumentException.class, () -> new UriBuilder(""));
    }

    @Test
    public void testNullParamKey() {
        UriBuilder builder = new UriBuilder("http://example.com");
        assertThrows(IllegalArgumentException.class, () -> builder.addParam(null, "value"));
    }

    @Test
    public void testNullParamValue() {
        UriBuilder builder = new UriBuilder("http://example.com");
        URI uri = builder.addParam("key", null).build();
        assertTrue(uri.toString().contains("key"));
    }

    @Test
    public void testToString() {
        UriBuilder builder = new UriBuilder("http://example.com");
        builder.addParam("key", "value");
        assertEquals(builder.toString(), builder.build().toString());
    }
}
