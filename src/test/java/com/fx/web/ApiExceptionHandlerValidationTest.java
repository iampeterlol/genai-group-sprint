package com.fx.web;

import com.fx.convert.ConversionService;
import com.fx.rates.RateController;
import com.fx.rates.RateRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({RateController.class, ApiExceptionHandler.class})
class ApiExceptionHandlerValidationTest {

    @Autowired
    MockMvc mvc;

    @MockBean
    RateRepository repo;

    @MockBean
    ConversionService conversions;

    @Test
    void missingAmountParamReturns400WithCleanJsonError() throws Exception {
        mvc.perform(get("/api/convert")
                        .param("base", "EUR")
                        .param("quote", "USD"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.error").value("Required parameter 'amount' is missing"));

        verifyNoInteractions(conversions);
    }

    @Test
    void nonNumericAmountReturns400WithCleanJsonError() throws Exception {
        mvc.perform(get("/api/convert")
                        .param("base", "EUR")
                        .param("quote", "USD")
                        .param("amount", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.error").value("Parameter 'amount' must be numeric"));

        verifyNoInteractions(conversions);
    }

    @Test
    void unknownPairReturns404WithCleanJsonError() throws Exception {
        when(repo.findLatestByPair("EUR", "XXX")).thenReturn(Optional.empty());

        mvc.perform(get("/api/rates/EUR/XXX"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.error").value("rate not found for pair EUR/XXX"));
    }
}
