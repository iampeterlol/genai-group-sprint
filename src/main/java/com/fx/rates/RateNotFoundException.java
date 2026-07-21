package com.fx.rates;

public class RateNotFoundException extends RuntimeException {

	public RateNotFoundException(String base, String quote) {
		super("rate not found for pair " + base + "/" + quote);
	}
}

