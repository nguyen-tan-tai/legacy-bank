package com.example.http;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.example.ext.http.ApiResponse;

public class ApiResponseTest {

    @Test
    public void testStatusCode() {
        ApiResponse<String> response = new ApiResponse<>(200, "OK", String.class);
        assertEquals(200, response.getStatusCode());
    }

    @Test
    public void testGetBody() {
        ApiResponse<String> response = new ApiResponse<>(200, "Hello World", String.class);
        assertEquals("Hello World", response.getBody());
    }

    @Test
    public void testGetBodyAsStringObject() {
        ApiResponse<String> response = new ApiResponse<>(200, "Test Body", String.class);
        String body = response.getBodyAsObject();
        assertEquals("Test Body", body);
    }

    @Test
    public void testGetBodyAsJsonObject() {
        String jsonBody = "{\"name\":\"John\",\"age\":30}";
        ApiResponse<Person> response = new ApiResponse<>(200, jsonBody, Person.class);
        Person person = response.getBodyAsObject();
        assertEquals("John", person.name);
        assertEquals(30, person.age);
    }

    @Test
    public void testErrorStatusCode() {
        ApiResponse<String> response = new ApiResponse<>(404, "Not Found", String.class);
        assertEquals(404, response.getStatusCode());
    }

    @Test
    public void testServerError() {
        ApiResponse<String> response = new ApiResponse<>(500, "Internal Server Error", String.class);
        assertEquals(500, response.getStatusCode());
    }

    @Test
    public void testEmptyBody() {
        ApiResponse<String> response = new ApiResponse<>(204, "", String.class);
        assertEquals("", response.getBody());
    }

    static class Person {
        public String name;
        public int age;
    }
}
