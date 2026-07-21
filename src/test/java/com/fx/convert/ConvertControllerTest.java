package com.fx.convert;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ConvertController.class)
class ConvertControllerTest {

    @Autowired
    MockMvc mvc;

    @MockBean
    ConversionService conversions;

    @Test
    void returnsConvertedAmountFeeAndTotal() throws Exception {
        when(conversions.convert("EUR", "USD", new BigDecimal("100"))).thenReturn(
                new ConversionResult(
                        new BigDecimal("100.00"),
                        new BigDecimal("1.0818"),
                        new BigDecimal("108.18"),
                        new BigDecimal("1.00"),
                        new BigDecimal("101.00")
                ));

        mvc.perform(get("/api/convert")
                        .param("base", "EUR")
                        .param("quote", "USD")
                        .param("amount", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(100.00))
                .andExpect(jsonPath("$.rate").value(1.0818))
                .andExpect(jsonPath("$.converted").value(108.18))
                .andExpect(jsonPath("$.fee").value(1.00))
                .andExpect(jsonPath("$.total").value(101.00));
    }

    @Test
    void rejectsNonPositiveAmount() throws Exception {
        mvc.perform(get("/api/convert")
                        .param("base", "EUR")
                        .param("quote", "USD")
                        .param("amount", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("amount must be greater than 0"));

        verifyNoInteractions(conversions);
    }
}

