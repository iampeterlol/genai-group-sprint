package com.fx.rates;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class RateRepository {

	private final JdbcTemplate jdbc;

	private static final RowMapper<Rate> MAPPER = (rs, rowNum) -> new Rate(
			rs.getString("base"),
			rs.getString("quote"),
			rs.getBigDecimal("rate"),
			rs.getDate("rateDate").toLocalDate());

	public RateRepository(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public List<Rate> findLatestPerPair() {
		return jdbc.query("""
				SELECT base_code AS base, quote_code AS quote, rate, rate_date AS rateDate
				FROM (
					SELECT base_code, quote_code, rate, rate_date,
						   ROW_NUMBER() OVER (
							   PARTITION BY base_code, quote_code
							   ORDER BY rate_date DESC, id DESC
						   ) AS rn
					FROM fx_rate
				) ranked
				WHERE rn = 1
				ORDER BY base_code, quote_code
				""", MAPPER);
	}

	public Optional<Rate> findLatestByPair(String base, String quote) {
		List<Rate> rates = jdbc.query("""
				SELECT base_code AS base, quote_code AS quote, rate, rate_date AS rateDate
				FROM fx_rate
				WHERE base_code = ? AND quote_code = ?
				ORDER BY rate_date DESC, id DESC
				LIMIT 1
				""", MAPPER, base, quote);
		return rates.stream().findFirst();
	}
}

