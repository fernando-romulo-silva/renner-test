package br.com.renner.controller;

import static br.com.renner.controller.TransactionController.REST_URL;
import static org.junit.jupiter.api.TestInstance.Lifecycle.PER_CLASS;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

import br.com.renner.config.ServiceConfig;
import br.com.renner.dto.TransferPostRequest;
import br.com.renner.error.RestExceptionHandler;
import br.com.renner.infra.exception.AccountNotFoundException;
import br.com.renner.service.TransactionService;
import lombok.SneakyThrows;

@Tag("unit")
@DisplayName("Test the transaction controller, unhappy path :(")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@TestInstance(PER_CLASS)
@WebMvcTest(TransactionController.class)
@ContextConfiguration(classes = { TransactionController.class, TransactionService.class,
        ServiceConfig.class, RestExceptionHandler.class })
class TransactionControllerUnhappyTest {

    @Autowired
    ObjectMapper mapper;

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    TransactionService transactionService;

    Stream<Arguments> transferInvalidData() {
        final var accountDestinationId = 11L;
        final var accountSourceId = 10L;
        final var clientId = 1L;
        final var value = BigDecimal.valueOf(100);

        return Stream.of(
                Arguments.of(null, accountSourceId, clientId, value, "Account destination ID is required"),
                Arguments.of(accountDestinationId, null, clientId, value, "Account source ID is required"),
                Arguments.of(accountDestinationId, accountSourceId, null, value, "Client ID is required"),
                Arguments.of(accountDestinationId, accountSourceId, clientId, null, "Value is required"),
                Arguments.of(accountDestinationId, accountSourceId, clientId, BigDecimal.valueOf(-1),
                        "Value must be greater than zero"));
    }

    @Order(2)
    @DisplayName("create a transfer with invalid data")
    @ParameterizedTest(name = "Test transfer creation with invalid data: accountDestinationId={0}, accountSourceId={1}, clientId={2}, value={3}")
    @MethodSource("transferInvalidData")
    @SneakyThrows
    void createTransferWithInvalidData(
            final Long accountDestinationId, final Long accountSourceId,
            final Long clientId, final BigDecimal value,
            final String expectedMessage) {
        // given
        final var transactionRequest = new TransferPostRequest(accountDestinationId, accountSourceId, clientId, value);

        final var content = mapper.writeValueAsString(transactionRequest);

        // when
        mockMvc.perform(post(REST_URL + "/transfer").contentType(APPLICATION_JSON).content(content))
                .andDo(print())
                // then
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0]").value(expectedMessage));
    }

    @Test
    @Order(3)
    @DisplayName("create a transfer with non existing account")
    @SneakyThrows
    void createTransferWithNonExistingAccount() {
        // given
        final var accountDestinationId = 999L;
        final var accountSourceId = 10L;
        final var clientId = 1L;
        final var value = BigDecimal.valueOf(100);

        final var transactionRequest = new TransferPostRequest(accountDestinationId, accountSourceId, clientId, value);

        final var content = mapper.writeValueAsString(transactionRequest);

        when(transactionService.transfer(accountDestinationId, accountSourceId, clientId, value))
                .thenThrow(new AccountNotFoundException(accountDestinationId));

        // when
        mockMvc.perform(post(REST_URL + "/transfer").contentType(APPLICATION_JSON).content(content))
                .andDo(print())
                // then
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errors[0]").value("Account not found with id: 999"));
    }
}
