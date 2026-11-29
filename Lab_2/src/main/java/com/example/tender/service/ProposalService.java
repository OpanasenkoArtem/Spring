package com.example.tender.service;

import com.example.tender.model.Proposal;
import com.example.tender.model.Tender;
import com.example.tender.repository.ProposalRepository;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProposalService {

    @Autowired
    private TenderService tenderService;

    private ProposalRepository proposalRepository;

    private final ObjectProvider<ProposalReference> referenceProvider;

    public ProposalService(ObjectProvider<ProposalReference> referenceProvider) {
        this.referenceProvider = referenceProvider;
    }

    @Autowired
    public void setProposalRepository(ProposalRepository proposalRepository) {
        this.proposalRepository = proposalRepository;
    }

    public List<Proposal> getProposalsForOwner(Long tenderId, String requester) {
        tenderService.requireOwner(tenderId, requester);
        return proposalRepository.findByTenderId(tenderId);
    }

    public Proposal createProposal(Long tenderId, String bidderName, BigDecimal amount, String message) {
        Tender tender = tenderService.getById(tenderId);

        if (!tenderService.isActive(tender)) {
            throw new IllegalArgumentException("Тендер не приймає пропозицій (не запущений, зупинений або завершений)");
        }
        if (bidderName == null || bidderName.isBlank() || amount == null) {
            throw new IllegalArgumentException("Вкажіть ім'я та суму пропозиції");
        }
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("Сума має бути більшою за нуль");
        }
        if (bidderName.trim().equalsIgnoreCase(tender.getOwnerName())) {
            throw new IllegalArgumentException("Хазяїн тендеру не може подавати пропозицію на власний тендер");
        }

        ProposalReference reference = referenceProvider.getObject();
        return proposalRepository.save(
                new Proposal(tenderId, bidderName.trim(), amount, message, reference.getCode()));
    }
}
