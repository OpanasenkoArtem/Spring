package com.example.tender.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Tender {
    private Long id;
    private String title;
    private String description;
    private String ownerName;
    private BigDecimal budget;
    private LocalDate deadline;
    private TenderStatus status = TenderStatus.DRAFT;
    private String shareToken;

    public Tender() {
    }

    public Tender(String title, String description, String ownerName, BigDecimal budget, LocalDate deadline) {
        this.title = title;
        this.description = description;
        this.ownerName = ownerName;
        this.budget = budget;
        this.deadline = deadline;
    }

    public boolean isRunning() {
        return status == TenderStatus.ACTIVE;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }
    public BigDecimal getBudget() { return budget; }
    public void setBudget(BigDecimal budget) { this.budget = budget; }
    public LocalDate getDeadline() { return deadline; }
    public void setDeadline(LocalDate deadline) { this.deadline = deadline; }
    public TenderStatus getStatus() { return status; }
    public void setStatus(TenderStatus status) { this.status = status; }
    public String getShareToken() { return shareToken; }
    public void setShareToken(String shareToken) { this.shareToken = shareToken; }
}
