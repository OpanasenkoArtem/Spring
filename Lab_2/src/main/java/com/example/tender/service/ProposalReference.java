package com.example.tender.service;

import java.time.LocalDateTime;
import java.util.UUID;

public class ProposalReference {

    private final String code = "PRP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    private final LocalDateTime issuedAt;

    public ProposalReference(LocalDateTime issuedAt) {
        this.issuedAt = issuedAt;
    }

    public String getCode() { return code; }
    public LocalDateTime getIssuedAt() { return issuedAt; }
}
