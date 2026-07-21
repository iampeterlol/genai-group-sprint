package com.fx.convert;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
public class ConvertController {

    private final ConversionService conversions;

    public ConvertController(ConversionService conversions) {
        this.conversions = conversions;
    }

    @GetMapping("/api/convert")
    public ConversionResult convert(@RequestParam String base,
                                    @RequestParam String quote,
                                    @RequestParam BigDecimal amount) {
        if (base.isBlank() || quote.isBlank()) {
            throw new IllegalArgumentException("base and quote are required");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("amount must be greater than 0");
        }
        return conversions.convert(base, quote, amount);
    }
}

