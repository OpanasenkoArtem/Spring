package com.example.tender.repository;

import com.example.tender.model.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;
import org.springframework.jdbc.core.*;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcTemplateTenderRepository implements TenderRepository {
    private final JdbcTemplate jdbc;
    private final RowMapper<Tender> mapper = (rs, n) -> {
        Tender t = new Tender(rs.getString("title"), rs.getString("description"), rs.getString("owner_name"),
                rs.getBigDecimal("budget"), rs.getObject("deadline", LocalDate.class));
        t.setId(rs.getLong("id"));
        t.setStatus(TenderStatus.valueOf(rs.getString("status")));
        t.setShareToken(rs.getString("share_token"));
        return t;
    };

    public JdbcTemplateTenderRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public Long create(Tender t) {
        GeneratedKeyHolder keys = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement("INSERT INTO tenders"
                    + "(title,description,owner_name,budget,deadline,status,share_token) VALUES (?,?,?,?,?,?,?)",
                    new String[]{"id"});
            Object[] v = values(t);
            for (int i = 0; i < v.length; i++) ps.setObject(i + 1, v[i]);
            return ps;
        }, keys);
        return keys.getKey().longValue();
    }

    public boolean update(Tender t) {
        List<Object> args = new ArrayList<>(Arrays.asList(values(t)));
        args.add(t.getId());
        return jdbc.update("UPDATE tenders SET title=?,description=?,owner_name=?,budget=?,deadline=?,"
                + "status=?,share_token=? WHERE id=?", args.toArray()) == 1;
    }

    private Object[] values(Tender t) {
        return new Object[]{t.getTitle(), t.getDescription(), t.getOwnerName(), t.getBudget(),
                t.getDeadline(), t.getStatus().name(), t.getShareToken()};
    }

    public Optional<Tender> findById(Long id) {
        return jdbc.query("SELECT * FROM tenders WHERE id=?", mapper, id).stream().findFirst();
    }

    public List<Tender> findAll() {
        return jdbc.query("SELECT * FROM tenders ORDER BY id", mapper);
    }

    public List<Tender> findByOwnerName(String owner) {
        return jdbc.query("SELECT * FROM tenders WHERE LOWER(owner_name)=LOWER(?) ORDER BY id", mapper, owner.trim());
    }

    public Optional<Tender> findByShareToken(String token) {
        return jdbc.query("SELECT * FROM tenders WHERE share_token=?", mapper, token).stream().findFirst();
    }

    public void deleteById(Long id) {
        jdbc.update("DELETE FROM tenders WHERE id=?", id);
    }
}
