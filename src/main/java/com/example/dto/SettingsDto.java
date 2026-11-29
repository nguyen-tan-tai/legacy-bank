package com.example.dto;

import java.io.Serializable;

public class SettingsDto implements Serializable {
    private static final long serialVersionUID = 1L;

    private String endpoint;
    private String greeting;
    private String version;

    public SettingsDto() {
    }

    public SettingsDto(String endpoint, String greeting, String version) {
        this.endpoint = endpoint;
        this.greeting = greeting;
        this.version = version;
    }

    public String getEndpoint() {
        return endpoint;
    }

    public void setEndpoint(String endpoint) {
        this.endpoint = endpoint;
    }

    public String getGreeting() {
        return greeting;
    }

    public void setGreeting(String greeting) {
        this.greeting = greeting;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }
}
