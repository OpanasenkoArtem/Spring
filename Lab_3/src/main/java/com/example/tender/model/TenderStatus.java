package com.example.tender.model;

public enum TenderStatus {
    DRAFT("Чернетка"),
    ACTIVE("Запущений"),
    STOPPED("Зупинений");

    private final String label;

    TenderStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
