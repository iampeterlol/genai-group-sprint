package com.fx.transfers;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public class TransferRepository {

    private final JdbcTemplate jdbc;

    private static final RowMapper<Transfer> MAPPER = (rs, rowNum) -> new Transfer(
            rs.getInt("id"),
            rs.getInt("fromAccount"),
            rs.getInt("toAccount"),
            rs.getBigDecimal("amount"),
            rs.getString("currencyCode"),
            rs.getTimestamp("executedAt").toLocalDateTime(),
            rs.getString("status"));

    public TransferRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public int add(TransferCreateRequest request, LocalDateTime executedAt, String status) {
        return jdbc.update("""
                INSERT INTO transfer (from_account, to_account, amount, currency_code, executed_at, status)
                VALUES (?, ?, ?, ?, ?, ?)
                """, request.fromAccount(), request.toAccount(), request.amount(),
                request.currencyCode(), executedAt, status);
    }

    public List<Transfer> findAllNewestFirst() {
        return jdbc.query("""
                SELECT id,
                       from_account AS fromAccount,
                       to_account AS toAccount,
                       amount,
                       currency_code AS currencyCode,
                       executed_at AS executedAt,
                       status
                FROM transfer
                ORDER BY executed_at DESC, id DESC
                """, MAPPER);
    }
}

