package com.fx.convert;

import com.fx.rates.Rate;
import com.fx.rates.RateNotFoundException;
import com.fx.rates.RateRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

@Service
public class ConversionService {

    private final RateRepository rates;
    private final FeeCalculator feeCalculator;

    public ConversionService(RateRepository rates, FeeCalculator feeCalculator) {
        this.rates = rates;
        this.feeCalculator = feeCalculator;
    }

    public ConversionResult convert(String base, String quote, BigDecimal amount) {
        String normalizedBase = base.toUpperCase(Locale.ROOT);
        String normalizedQuote = quote.toUpperCase(Locale.ROOT);

        Rate rate = rates.findLatestByPair(normalizedBase, normalizedQuote)
                .orElseThrow(() -> new RateNotFoundException(normalizedBase, normalizedQuote));

        BigDecimal converted = amount.multiply(rate.rate()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal fee = feeCalculator.calculate(amount);
        BigDecimal total = amount.add(fee).setScale(2, RoundingMode.HALF_UP);

        return new ConversionResult(
                amount.setScale(2, RoundingMode.HALF_UP),
                rate.rate(),
                converted,
                fee,
                total
        );
    }
}

