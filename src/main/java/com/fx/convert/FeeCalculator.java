package com.fx.convert;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class FeeCalculator {

    private static final BigDecimal TIER_ONE_RATE = new BigDecimal("0.0100");
    private static final BigDecimal TIER_TWO_RATE = new BigDecimal("0.0050");
    private static final BigDecimal TIER_THREE_RATE = new BigDecimal("0.0025");
    private static final BigDecimal TIER_ONE_LIMIT = new BigDecimal("1000");
    private static final BigDecimal TIER_TWO_LIMIT = new BigDecimal("10000");
    private static final BigDecimal MIN_FEE = new BigDecimal("1.00");

    public BigDecimal calculate(BigDecimal amount) {
        BigDecimal rate = feeRateFor(amount);
        BigDecimal fee = amount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
        if (fee.compareTo(MIN_FEE) < 0) {
            return MIN_FEE;
        }
        return fee;
    }

    private BigDecimal feeRateFor(BigDecimal amount) {
        if (amount.compareTo(TIER_ONE_LIMIT) < 0) {
            return TIER_ONE_RATE;
        }
        if (amount.compareTo(TIER_TWO_LIMIT) < 0) {
            return TIER_TWO_RATE;
        }
        return TIER_THREE_RATE;
    }
}

