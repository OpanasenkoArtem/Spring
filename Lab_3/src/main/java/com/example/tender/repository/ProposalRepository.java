package com.example.tender.repository;

import com.example.tender.model.Proposal;

import java.util.List;

public interface ProposalRepository {
    List<Proposal> findByTenderId(Long tenderId);

    Proposal save(Proposal proposal);

    void deleteByTenderId(Long tenderId);
}
