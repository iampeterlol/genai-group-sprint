package com.fx.convert;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FeeCalculatorTest {

    private final FeeCalculator fees = new FeeCalculator();

    @Test
    void usesOnePercentBelowOneThousand() {
        assertEquals(new BigDecimal("9.99"), fees.calculate(new BigDecimal("999.00")));
    }

    @Test
    void usesHalfPercentFromOneThousandInclusive() {
        assertEquals(new BigDecimal("5.00"), fees.calculate(new BigDecimal("1000.00")));
    }

    @Test
    void keepsHalfPercentAtUpperTierTwoEdge() {
        assertEquals(new BigDecimal("50.00"), fees.calculate(new BigDecimal("9999.00")));
    }

    @Test
    void usesQuarterPercentFromTenThousandInclusive() {
        assertEquals(new BigDecimal("25.00"), fees.calculate(new BigDecimal("10000.00")));
    }

    @Test
    void appliesMinimumFeeFloor() {
        assertEquals(new BigDecimal("1.00"), fees.calculate(new BigDecimal("10.00")));
    }

    @Test
    void checkpointAmountOneHundredReturnsOneDollarFee() {
        assertEquals(new BigDecimal("1.00"), fees.calculate(new BigDecimal("100.00")));
    }

    @Test
    void checkpointAmountFiveThousandReturnsTwentyFiveDollarFee() {
        assertEquals(new BigDecimal("25.00"), fees.calculate(new BigDecimal("5000.00")));
    }
}

