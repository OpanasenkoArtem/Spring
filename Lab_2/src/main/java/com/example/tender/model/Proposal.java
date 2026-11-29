package com.example.tender.model;

import java.math.BigDecimal;

public class Proposal {
    private Long id;
    private Long tenderId;
    private String bidderName;
    private BigDecimal amount;
    private String message;
    private String referenceCode;

    public Proposal() {
    }

    public Proposal(Long tenderId, String bidderName, BigDecimal amount, String message, String referenceCode) {
        this.tenderId = tenderId;
        this.bidderName = bidderName;
        this.amount = amount;
        this.message = message;
        this.referenceCode = referenceCode;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getTenderId() { return tenderId; }
    public void setTenderId(Long tenderId) { this.tenderId = tenderId; }
    public String getBidderName() { return bidderName; }
    public void setBidderName(String bidderName) { this.bidderName = bidderName; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getReferenceCode() { return referenceCode; }
    public void setReferenceCode(String referenceCode) { this.referenceCode = referenceCode; }
}
