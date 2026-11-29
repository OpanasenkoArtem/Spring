package com.example.tender.repository;

import com.example.tender.model.Tender;
import com.example.tender.model.TenderStatus;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryTenderRepository implements TenderRepository {

    private final Map<Long, Tender> storage = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    public InMemoryTenderRepository() {
        LocalDate today = LocalDate.now();
        seed("Закупівля ноутбуків для університету",
                "Потрібно 50 ноутбуків для комп'ютерних класів, гарантія від 2 років.",
                "KPI FIOT", "1500000", today.plusDays(20));
        seed("Ремонт даху гуртожитку",
                "Капітальний ремонт даху, матеріали та робота входять у вартість.",
                "Адміністрація гуртожитку", "800000", today.plusDays(10));
        seed("Розроблення мобільного застосунку",
                "Мобільний застосунок для розкладу занять (Android та iOS).",
                "Студентська рада", "300000", today.plusDays(30));
        seed("Постачання канцелярії (завершений)",
                "Папір, ручки, маркери для факультету.",
                "Деканат", "50000", today.minusDays(5));
    }

    private void seed(String title, String description, String owner, String budget, LocalDate deadline) {
        Tender tender = new Tender(title, description, owner, new BigDecimal(budget), deadline);
        tender.setStatus(TenderStatus.ACTIVE);
        save(tender);
    }

    @Override
    public List<Tender> findAll() {
        List<Tender> result = new ArrayList<>(storage.values());
        result.sort((a, b) -> Long.compare(a.getId(), b.getId()));
        return result;
    }

    @Override
    public Optional<Tender> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Tender> findByOwnerName(String ownerName) {
        return findAll().stream()
                .filter(t -> t.getOwnerName().equalsIgnoreCase(ownerName.trim()))
                .toList();
    }

    @Override
    public Optional<Tender> findByShareToken(String token) {
        return storage.values().stream()
                .filter(t -> token != null && token.equals(t.getShareToken()))
                .findFirst();
    }

    @Override
    public Tender save(Tender tender) {
        if (tender.getId() == null) {
            tender.setId(sequence.incrementAndGet());
        }
        storage.put(tender.getId(), tender);
        return tender;
    }

    @Override
    public void deleteById(Long id) {
        storage.remove(id);
    }
}
