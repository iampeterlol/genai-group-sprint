package com.fx.transfers;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TransferController.class)
class TransferControllerTest {

    @Autowired
    MockMvc mvc;

    @MockBean
    TransferRepository repo;

    @Test
    void returnsTransfersNewestFirst() throws Exception {
        when(repo.findAllNewestFirst()).thenReturn(List.of(
                new Transfer(202, 1, 4, new BigDecimal("108.18"), "USD",
                        LocalDateTime.parse("2026-01-12T11:30:00"), "COMPLETED"),
                new Transfer(201, 1, 4, new BigDecimal("80.00"), "USD",
                        LocalDateTime.parse("2026-01-12T11:20:00"), "COMPLETED")));

        mvc.perform(get("/api/transfers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(202))
                .andExpect(jsonPath("$[0].amount").value(108.18))
                .andExpect(jsonPath("$[0].currencyCode").value("USD"))
                .andExpect(jsonPath("$[1].id").value(201));
    }

    @Test
    void createsTransferRecord() throws Exception {
        when(repo.add(any(TransferCreateRequest.class), any(LocalDateTime.class), eq("COMPLETED"))).thenReturn(1);

        mvc.perform(post("/api/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fromAccount":1,"toAccount":4,"amount":108.18,"currencyCode":"USD"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fromAccount").value(1))
                .andExpect(jsonPath("$.toAccount").value(4))
                .andExpect(jsonPath("$.amount").value(108.18))
                .andExpect(jsonPath("$.currencyCode").value("USD"))
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        verify(repo).add(any(TransferCreateRequest.class), any(LocalDateTime.class), eq("COMPLETED"));
    }

    @Test
    void rejectsNonPositiveAmount() throws Exception {
        mvc.perform(post("/api/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fromAccount":1,"toAccount":4,"amount":0,"currencyCode":"USD"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("amount must be greater than 0"));
    }
}

