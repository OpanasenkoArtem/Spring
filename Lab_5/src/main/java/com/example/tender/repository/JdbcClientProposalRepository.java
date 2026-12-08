package com.example.tender.repository;

import com.example.tender.model.Proposal;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcClientProposalRepository implements ProposalRepository {
    private final JdbcClient jdbc;

    public JdbcClientProposalRepository(JdbcClient jdbc) { this.jdbc = jdbc; }

    public Long create(Proposal p) {
        GeneratedKeyHolder keys = new GeneratedKeyHolder();
        jdbc.sql("INSERT INTO proposals(tender_id,bidder_name,amount,message,reference_code) "
                        + "VALUES (:tenderId,:bidderName,:amount,:message,:referenceCode)")
                .paramSource(p).update(keys, "id");
        return keys.getKey().longValue();
    }

    public boolean update(Proposal p) {
        return jdbc.sql("UPDATE proposals SET bidder_name=:bidderName,amount=:amount,message=:message WHERE id=:id")
                .paramSource(p).update() == 1;
    }

    public Optional<Proposal> findById(Long id) {
        return jdbc.sql("SELECT * FROM proposals WHERE id=?").param(id).query(Proposal.class).optional();
    }

    public List<Proposal> findByTenderId(Long tenderId) {
        return jdbc.sql("SELECT * FROM proposals WHERE tender_id=? ORDER BY id")
                .param(tenderId).query(Proposal.class).list();
    }

    public List<Proposal> findByMaxAmount(BigDecimal max) {
        return jdbc.sql("SELECT * FROM proposals WHERE amount<=? ORDER BY amount")
                .param(max).query(Proposal.class).list();
    }

    public boolean deleteById(Long id) {
        return jdbc.sql("DELETE FROM proposals WHERE id=?").param(id).update() == 1;
    }

    public void deleteByTenderId(Long tenderId) {
        jdbc.sql("DELETE FROM proposals WHERE tender_id=?").param(tenderId).update();
    }

    public boolean markWinner(Long tenderId, Long proposalId) {
        return jdbc.sql("UPDATE proposals SET winner=TRUE WHERE id=? AND tender_id=?")
                .params(proposalId, tenderId).update() == 1;
    }
}
