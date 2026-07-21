package com.fx.transfers;

import java.math.BigDecimal;

public record TransferCreateRequest(Integer fromAccount,
                                    Integer toAccount,
                                    BigDecimal amount,
                                    String currencyCode) {
}

