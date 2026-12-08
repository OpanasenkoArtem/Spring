package com.example.tender.service;

import com.example.tender.model.Tender;

import java.util.Locale;

public class TenderSearchEngine {

    public boolean matches(Tender tender, String keywords) {
        if (keywords == null || keywords.isBlank()) {
            return true;
        }
        String haystack = (tender.getTitle() + " " + tender.getDescription()).toLowerCase(Locale.ROOT);
        for (String word : keywords.toLowerCase(Locale.ROOT).trim().split("\\s+")) {
            if (!haystack.contains(word)) {
                return false;
            }
        }
        return true;
    }
}
