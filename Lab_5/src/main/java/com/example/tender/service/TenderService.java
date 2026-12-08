package com.example.tender.service;

import com.example.tender.model.Tender;
import com.example.tender.model.TenderStatus;
import com.example.tender.repository.ProposalRepository;
import com.example.tender.repository.TenderRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class TenderService {

    private final TenderRepository tenderRepository;
    private final ProposalRepository proposalRepository;
    private final TenderSearchEngine searchEngine;
    private final TenderLinkGenerator linkGenerator;
    private final Clock clock;

    public TenderService(TenderRepository tenderRepository,
                         ProposalRepository proposalRepository,
                         TenderSearchEngine searchEngine,
                         TenderLinkGenerator linkGenerator,
                         Clock clock) {
        this.tenderRepository = tenderRepository;
        this.proposalRepository = proposalRepository;
        this.searchEngine = searchEngine;
        this.linkGenerator = linkGenerator;
        this.clock = clock;
    }


    public boolean isActive(Tender tender) {
        return tender.isRunning() && !tender.getDeadline().isBefore(LocalDate.now(clock));
    }

    public List<Tender> getActiveTenders() {
        return tenderRepository.findAll().stream().filter(this::isActive).toList();
    }

    public List<Tender> search(String keywords) {
        return getActiveTenders().stream()
                .filter(t -> searchEngine.matches(t, keywords))
                .toList();
    }

    public Tender getById(Long id) {
        return tenderRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Тендер не знайдено: " + id));
    }

    public Tender getByShareToken(String token) {
        return tenderRepository.findByShareToken(token)
                .orElseThrow(() -> new NoSuchElementException("Посилання недійсне або тендер видалено"));
    }

    public Tender createTender(String title, String description, String ownerName,
                               BigDecimal budget, LocalDate deadline) {
        if (isBlank(title) || isBlank(ownerName) || budget == null || deadline == null) {
            throw new IllegalArgumentException("Заповніть назву, ім'я хазяїна, бюджет і дедлайн");
        }
        if (budget.signum() <= 0) {
            throw new IllegalArgumentException("Бюджет має бути більшим за нуль");
        }
        if (deadline.isBefore(LocalDate.now(clock))) {
            throw new IllegalArgumentException("Дедлайн не може бути в минулому");
        }
        return tenderRepository.save(new Tender(title.trim(), isBlank(description) ? null : description.trim(),
                ownerName.trim(), budget, deadline));
    }


    public List<Tender> getTendersByOwner(String ownerName) {
        return tenderRepository.findByOwnerName(ownerName);
    }

    public Tender requireOwner(Long id, String requester) {
        Tender tender = getById(id);
        if (isBlank(requester) || !requester.trim().equalsIgnoreCase(tender.getOwnerName())) {
            throw new IllegalArgumentException("Керувати тендером може лише його хазяїн");
        }
        return tender;
    }

    public Tender startTender(Long id, String requester) {
        Tender tender = requireOwner(id, requester);
        if (tender.isRunning()) {
            throw new IllegalArgumentException("Тендер уже запущено");
        }
        if (tender.getDeadline().isBefore(LocalDate.now(clock))) {
            throw new IllegalArgumentException("Дедлайн минув, запустити тендер неможливо");
        }
        tender.setStatus(TenderStatus.ACTIVE);
        return tenderRepository.save(tender);
    }

    public Tender stopTender(Long id, String requester) {
        Tender tender = requireOwner(id, requester);
        if (!tender.isRunning()) {
            throw new IllegalArgumentException("Тендер не запущено");
        }
        tender.setStatus(TenderStatus.STOPPED);
        return tenderRepository.save(tender);
    }

    @org.springframework.transaction.annotation.Transactional
    public void deleteTender(Long id, String requester) {
        requireOwner(id, requester);
        proposalRepository.deleteByTenderId(id);
        tenderRepository.deleteById(id);
    }

    public String generateShareUrl(Long id, String requester) {
        Tender tender = requireOwner(id, requester);
        if (tender.getShareToken() == null) {
            tender.setShareToken(linkGenerator.generateToken());
            tenderRepository.save(tender);
        }
        return linkGenerator.buildUrl(tender.getShareToken());
    }

    public String getShareUrl(Tender tender) {
        return tender.getShareToken() == null ? null : linkGenerator.buildUrl(tender.getShareToken());
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
