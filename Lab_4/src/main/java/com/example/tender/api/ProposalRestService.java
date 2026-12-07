package com.example.tender.api;

import com.example.tender.api.dto.ProposalRequest;
import com.example.tender.api.error.ConflictException;
import com.example.tender.model.Proposal;
import com.example.tender.model.Tender;
import com.example.tender.repository.ProposalRepository;
import com.example.tender.service.ProposalService;
import com.example.tender.service.TenderService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class ProposalRestService {

    private final TenderService tenderService;
    private final ProposalService proposalService;
    private final ProposalRepository proposalRepository;

    public ProposalRestService(TenderService tenderService,
                               ProposalService proposalService,
                               ProposalRepository proposalRepository) {
        this.tenderService = tenderService;
        this.proposalService = proposalService;
        this.proposalRepository = proposalRepository;
    }

    public List<Proposal> list(Long tenderId) {
        tenderService.getById(tenderId);
        return proposalRepository.findByTenderId(tenderId);
    }

    public Proposal get(Long tenderId, Long proposalId) {
        return list(tenderId).stream()
                .filter(p -> p.getId().equals(proposalId))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Пропозицію не знайдено: " + proposalId));
    }

    public Proposal create(Long tenderId, ProposalRequest r) {
        Tender tender = tenderService.getById(tenderId);
        if (!tenderService.isActive(tender)) {
            throw new ConflictException("Тендер не приймає пропозицій (не запущений, зупинений або завершений)");
        }
        return proposalService.createProposal(tenderId, r.bidderName(), r.amount(), r.message());
    }
}
