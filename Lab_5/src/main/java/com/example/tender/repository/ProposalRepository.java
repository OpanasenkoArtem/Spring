package com.example.tender.repository;

import com.example.tender.model.Proposal;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ProposalRepository {
    Long create(Proposal proposal);
    Optional<Proposal> findById(Long id);
    boolean update(Proposal proposal);
    boolean deleteById(Long id);
    List<Proposal> findByTenderId(Long tenderId);
    List<Proposal> findByMaxAmount(BigDecimal max);
    void deleteByTenderId(Long tenderId);
    boolean markWinner(Long tenderId, Long proposalId);

    default Proposal save(Proposal p) {
        if (p.getId() == null) p.setId(create(p));
        else update(p);
        return p;
    }
}
