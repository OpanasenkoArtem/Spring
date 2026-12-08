package com.example.tender.service;

import com.example.tender.api.error.ConflictException;
import com.example.tender.model.*;
import com.example.tender.repository.*;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransactionalAwardService implements AwardService {
    private final TenderRepository tenders;
    private final ProposalRepository proposals;

    public TransactionalAwardService(TenderRepository tenders, ProposalRepository proposals) {
        this.tenders = tenders;
        this.proposals = proposals;
    }

    @Override
    @Transactional
    public void award(Long tenderId, Long proposalId) {
        Tender tender = tenders.findById(tenderId)
                .orElseThrow(() -> new NoSuchElementException("Тендер не знайдено: " + tenderId));
        if (!tender.isRunning()) throw new ConflictException("Тендер не запущено");
        tender.setStatus(TenderStatus.STOPPED);
        tenders.update(tender);                      // крок 1
        if (!proposals.markWinner(tenderId, proposalId)) {   // крок 2
            // RuntimeException -> відкочується і крок 1
            throw new NoSuchElementException("Пропозицію не знайдено в цьому тендері: " + proposalId);
        }
    }
}
