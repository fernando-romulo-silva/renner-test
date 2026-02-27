package br.com.renner.controller;

import static br.com.renner.controller.TransactionController.REST_URL;
import static org.junit.jupiter.api.TestInstance.Lifecycle.PER_CLASS;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

import br.com.renner.config.ServiceConfig;
import br.com.renner.domain.Account;
import br.com.renner.domain.Client;
import br.com.renner.domain.Transaction;
import br.com.renner.domain.TransactionType;
import br.com.renner.dto.DepositPostRequest;
import br.com.renner.dto.TransferPostRequest;
import br.com.renner.service.TransactionService;
import lombok.SneakyThrows;

@Tag("unit")
@DisplayName("Test the transaction controller, happy path :D ")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@TestInstance(PER_CLASS)
@WebMvcTest(TransactionController.class)
@ContextConfiguration(classes = { TransactionController.class, TransactionService.class, ServiceConfig.class })
public class TransactionControllerHappyTest {

    @Autowired
    ObjectMapper mapper;

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    TransactionService transactionService;

    @Test
    @Order(1)
    @DisplayName("find a transactions by client id")
    @SneakyThrows
    void findTransactionByClientTest() {
        // given
        final var clientId = 1L;

        final var client = new Client("John Doe");
        ReflectionTestUtils.setField(client, "id", clientId);

        final var account = new Account(client);
        final var value = BigDecimal.valueOf(100);
        final var type = TransactionType.DEPOSIT;

        // when
        final var transaction = new Transaction.Builder().with($ -> {
            $.type = type;
            $.value = value;
            $.client = client;
            $.accountDestination = account;
        }).build();

        final var idTransaction = 14L;
        ReflectionTestUtils.setField(transaction, "id", idTransaction);

        when(transactionService.getAllTransactionsByClient(clientId)).thenReturn(List.of(transaction));

        // when
        mockMvc.perform(get(REST_URL + "/{id}", clientId).accept(APPLICATION_JSON))
                .andDo(print())
                // then
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(idTransaction))
                .andExpect(jsonPath("$[0].type").value("DEPOSIT"))
                .andExpect(jsonPath("$[0].value").value(100));
    }

    @Test
    @Order(2)
    @DisplayName("deposit a transaction")
    @SneakyThrows
    void depositTest() {

        // given
        final var clientId = 1L;

        final var client = new Client("John Doe");
        ReflectionTestUtils.setField(client, "id", clientId);

        final var account = new Account(client);
        final var accountId = 10L;
        ReflectionTestUtils.setField(account, "id", accountId);

        final var value = BigDecimal.valueOf(100);
        final var type = TransactionType.DEPOSIT;

        final var transactionId = 14L;
        final var transaction = new Transaction.Builder().with($ -> {
            $.type = type;
            $.value = value;
            $.client = client;
            $.accountDestination = account;
        }).build();
        ReflectionTestUtils.setField(transaction, "id", transactionId);

        final var request = new DepositPostRequest(accountId, clientId, value);

        final var content = mapper.writeValueAsString(request);

        when(transactionService.deposit(account.getId(), client.getId(), value)).thenReturn(transaction);

        // when
        mockMvc.perform(post(REST_URL + "/deposit").contentType(APPLICATION_JSON).content(content))
                .andDo(print())
                // then
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", REST_URL + "/" + transactionId));
    }

    @Test
    @Order(3)
    @DisplayName("transfer a transaction")
    @SneakyThrows
    void transferTest() {

        // given
        final var clientId = 1L;

        final var client = new Client("John Doe");
        ReflectionTestUtils.setField(client, "id", clientId);

        final var accountSource = new Account(client);
        final var accountSourceId = 10L;
        ReflectionTestUtils.setField(accountSource, "id", accountSourceId);
        ReflectionTestUtils.setField(accountSource, "balance", new BigDecimal("1000.00"));

        final var accountDestination = new Account(client);
        final var accountDestinationId = 11L;
        ReflectionTestUtils.setField(accountDestination, "id", accountDestinationId);

        final var value = BigDecimal.valueOf(100);
        final var type = TransactionType.TRANSFER;

        final var transactionId = 14L;
        final var transaction = new Transaction.Builder().with($ -> {
            $.type = type;
            $.value = value;
            $.client = client;
            $.accountSource = accountSource;
            $.accountDestination = accountDestination;
        }).build();
        ReflectionTestUtils.setField(transaction, "id", transactionId);

        final var request = new TransferPostRequest(
                accountDestinationId, accountSourceId, clientId, value);

        final var content = mapper.writeValueAsString(request);

        when(transactionService.transfer(
                accountDestinationId,
                accountSourceId,
                clientId, value))
                .thenReturn(transaction);

        // when
        mockMvc.perform(post(REST_URL + "/transfer").contentType(APPLICATION_JSON).content(content))
                .andDo(print())
                // then
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", REST_URL + "/" + transactionId));
    }
}
