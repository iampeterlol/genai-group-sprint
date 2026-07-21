package com.fx.transfers;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Transfer(Integer id,
                       Integer fromAccount,
                       Integer toAccount,
                       BigDecimal amount,
                       String currencyCode,
                       LocalDateTime executedAt,
                       String status) {
}

