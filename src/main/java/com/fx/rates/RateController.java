package com.fx.rates;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.Locale;
import java.util.List;

@RestController
public class RateController {

	private final RateRepository repo;

	public RateController(RateRepository repo) {
		this.repo = repo;
	}

	@GetMapping("/api/rates")
	public List<Rate> all() {
		return repo.findLatestPerPair();
	}

	@GetMapping("/api/rates/{base}/{quote}")
	public Rate one(@PathVariable String base, @PathVariable String quote) {
		String normalizedBase = base.toUpperCase(Locale.ROOT);
		String normalizedQuote = quote.toUpperCase(Locale.ROOT);
		return repo.findLatestByPair(normalizedBase, normalizedQuote)
				.orElseThrow(() -> new RateNotFoundException(normalizedBase, normalizedQuote));
	}
}

