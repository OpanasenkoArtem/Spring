package com.example.tender.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class TenderLinkGenerator {

    private final String baseUrl;

    public TenderLinkGenerator(@Value("${app.base-url:http://localhost:8080}") String baseUrl) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    public String generateToken() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 12);
    }

    public String buildUrl(String token) {
        return baseUrl + "/t/" + token;
    }
}
