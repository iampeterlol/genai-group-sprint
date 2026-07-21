package com.fx.transfers;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@RestController
public class TransferController {

    private static final String DEFAULT_STATUS = "COMPLETED";

    private final TransferRepository repo;

    public TransferController(TransferRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/api/transfers")
    public List<Transfer> all() {
        return repo.findAllNewestFirst();
    }

    @PostMapping("/api/transfers")
    @ResponseStatus(HttpStatus.CREATED)
    public Transfer add(@RequestBody TransferCreateRequest request) {
        validate(request);

        LocalDateTime executedAt = LocalDateTime.now();
        BigDecimal normalizedAmount = request.amount().setScale(2, RoundingMode.HALF_UP);
        String normalizedCurrency = request.currencyCode().toUpperCase(Locale.ROOT);

        TransferCreateRequest normalizedRequest = new TransferCreateRequest(
                request.fromAccount(),
                request.toAccount(),
                normalizedAmount,
                normalizedCurrency);

        repo.add(normalizedRequest, executedAt, DEFAULT_STATUS);

        return new Transfer(
                null,
                normalizedRequest.fromAccount(),
                normalizedRequest.toAccount(),
                normalizedRequest.amount(),
                normalizedRequest.currencyCode(),
                executedAt,
                DEFAULT_STATUS
        );
    }

    private static void validate(TransferCreateRequest request) {
        if (request == null
                || request.fromAccount() == null
                || request.toAccount() == null
                || request.amount() == null
                || request.currencyCode() == null
                || request.currencyCode().isBlank()) {
            throw new IllegalArgumentException("fromAccount, toAccount, amount and currencyCode are required");
        }
        if (request.fromAccount() <= 0 || request.toAccount() <= 0) {
            throw new IllegalArgumentException("fromAccount and toAccount must be positive");
        }
        if (request.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("amount must be greater than 0");
        }
    }
}

