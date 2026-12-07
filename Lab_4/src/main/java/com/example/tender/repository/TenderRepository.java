package com.example.tender.repository;

import com.example.tender.model.Tender;

import java.util.List;
import java.util.Optional;

public interface TenderRepository {
    List<Tender> findAll();

    Optional<Tender> findById(Long id);

    List<Tender> findByOwnerName(String ownerName);

    Optional<Tender> findByShareToken(String token);

    Tender save(Tender tender);

    void deleteById(Long id);
}
