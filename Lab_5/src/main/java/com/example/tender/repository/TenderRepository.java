package com.example.tender.repository;

import com.example.tender.model.Tender;
import java.util.List;
import java.util.Optional;

public interface TenderRepository {
    Long create(Tender tender);
    Optional<Tender> findById(Long id);
    List<Tender> findAll();
    boolean update(Tender tender);
    void deleteById(Long id);
    List<Tender> findByOwnerName(String ownerName);
    Optional<Tender> findByShareToken(String token);

    default Tender save(Tender tender) {
        if (tender.getId() == null) tender.setId(create(tender));
        else update(tender);
        return tender;
    }
}
