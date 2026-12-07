package com.example.tender.repository;

import com.example.tender.model.Proposal;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryProposalRepository implements ProposalRepository {

    private final List<Proposal> storage = new CopyOnWriteArrayList<>();
    private final AtomicLong sequence = new AtomicLong();

    @Override
    public List<Proposal> findByTenderId(Long tenderId) {
        List<Proposal> result = new ArrayList<>();
        for (Proposal p : storage) {
            if (p.getTenderId().equals(tenderId)) {
                result.add(p);
            }
        }
        return result;
    }

    @Override
    public Proposal save(Proposal proposal) {
        proposal.setId(sequence.incrementAndGet());
        storage.add(proposal);
        return proposal;
    }

    @Override
    public void deleteByTenderId(Long tenderId) {
        storage.removeIf(p -> p.getTenderId().equals(tenderId));
    }
}
