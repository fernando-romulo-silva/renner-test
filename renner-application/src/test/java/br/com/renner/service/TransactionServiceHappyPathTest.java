package br.com.renner.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.annotation.DirtiesContext.ClassMode;
import org.springframework.test.context.jdbc.Sql;

import br.com.renner.domain.AccountRepository;
import br.com.renner.domain.ClientRepository;

@SpringBootTest
@Tag("integration")
@DisplayName("Integration Test for TransactionService, happy path :D ")
@DirtiesContext(classMode = ClassMode.AFTER_EACH_TEST_METHOD)
@TestMethodOrder(OrderAnnotation.class)
class TransactionServiceHappyPathTest {

    @Autowired
    TransactionService transactionService;

    @Autowired
    ClientRepository clientRepository;

    @Autowired
    AccountRepository accountRepository;

    @Test
    @Order(1)
    @DisplayName("Should transfer money between accounts")
    @Sql(statements = {
            "INSERT INTO CLIENT (ID, NAME, CREATED_DATE) VALUES (1, 'John Doe', NOW());",
            "INSERT INTO ACCOUNT (ID, CLIENT_ID, CREATED_DATE, BALANCE, VERSION) VALUES (1, 1, NOW(), 1000, 0);",
            "INSERT INTO ACCOUNT (ID, CLIENT_ID, CREATED_DATE, BALANCE, VERSION) VALUES (2, 1, NOW(), 1000, 0);",
    })
    void shouldTransferTest() {
        // Given
        final var clientId = 1L;

        final var sourceAccountId = 1L;
        final var destinationAccountId = 2L;

        // When
        final var transaction = assertDoesNotThrow(() -> transactionService.transfer(
                destinationAccountId,
                sourceAccountId,
                clientId,
                BigDecimal.valueOf(100)));

        // Then
        assertThat(transaction).isNotNull()
                .satisfies(t -> {
                    assertThat(t.getId()).isNotNull();
                    assertThat(t.getAccountSource().getId()).isEqualTo(sourceAccountId);
                    assertThat(t.getAccountDestination().getId()).isEqualTo(destinationAccountId);
                    assertThat(t.getValue()).isEqualTo(BigDecimal.valueOf(100));
                });

        final var sourceAccount = accountRepository.findById(1L).get();
        final var destinationAccount = accountRepository.findById(2L).get();

        assertThat(sourceAccount.getBalance()).isEqualTo(new BigDecimal("900.00"));
        assertThat(destinationAccount.getBalance()).isEqualTo(new BigDecimal("1100.00"));

    }

    @Test
    @Order(2)
    @DisplayName("Should deposit money into an account")
    @Sql(statements = {
            "INSERT INTO CLIENT (ID, NAME, CREATED_DATE) VALUES (1, 'John Doe', NOW());",
            "INSERT INTO ACCOUNT (ID, CLIENT_ID, CREATED_DATE, BALANCE, VERSION) VALUES (1, 1, NOW(), 1000, 0);",
    })
    void shouldDepositTest() {
        // Given
        final var clientId = 1L;
        final var destinationAccountId = 1L;

        // When
        final var transaction = assertDoesNotThrow(() -> transactionService.deposit(
                destinationAccountId,
                clientId,
                BigDecimal.valueOf(100)));

        // Then
        assertThat(transaction).isNotNull()
                .satisfies(t -> {
                    assertThat(t.getId()).isNotNull();
                    assertThat(t.getAccountDestination().getId()).isEqualTo(destinationAccountId);
                    assertThat(t.getValue()).isEqualTo(BigDecimal.valueOf(100));
                });

        final var destinationAccount = accountRepository.findById(1L).get();
        assertThat(destinationAccount.getBalance()).isEqualTo(new BigDecimal("1100.00"));
    }

    @Test
    @Order(3)
    @DisplayName("Should withdraw money from an account")
    @Sql(statements = {
            "INSERT INTO CLIENT (ID, NAME, CREATED_DATE) VALUES (1, 'John Doe', NOW());",
            "INSERT INTO ACCOUNT (ID, CLIENT_ID, CREATED_DATE, BALANCE, VERSION) VALUES (1, 1, NOW(), 1000, 0);",
    })
    void shouldWithdrawTest() {
        // Given
        final var clientId = 1L;
        final var sourceAccountId = 1L;

        // When
        final var transaction = assertDoesNotThrow(() -> transactionService.withdraw(
                sourceAccountId,
                clientId,
                BigDecimal.valueOf(100)));

        // Then
        assertThat(transaction).isNotNull()
                .satisfies(t -> {
                    assertThat(t.getId()).isNotNull();
                    assertThat(t.getAccountSource().getId()).isEqualTo(sourceAccountId);
                    assertThat(t.getValue()).isEqualTo(BigDecimal.valueOf(100));
                });

        final var sourceAccount = accountRepository.findById(1L).get();
        assertThat(sourceAccount.getBalance()).isEqualTo(new BigDecimal("900.00"));
    }

    @Test
    @Order(4)
    @DisplayName("Should get all transactions by client id")
    @Sql(statements = {
            "INSERT INTO CLIENT (ID, NAME, CREATED_DATE) VALUES (1, 'John Doe', NOW());",
            "INSERT INTO ACCOUNT (ID, CLIENT_ID, CREATED_DATE, BALANCE, VERSION) VALUES (1, 1, NOW(), 1000, 0);",
            "INSERT INTO TRANSACTION (ID_TRANSACTION, TRANSACTION_TYPE, TRANSACTION_VALUE, ACCOUNT_DESTINATION_ID, CLIENT_ID, CREATED_DATE) VALUES (1, 'DEPOSIT', 100, 1, 1, NOW());",
            "INSERT INTO TRANSACTION (ID_TRANSACTION, TRANSACTION_TYPE, TRANSACTION_VALUE, ACCOUNT_DESTINATION_ID, CLIENT_ID, CREATED_DATE) VALUES (2, 'DEPOSIT', 100, 1, 1, NOW());",
            "INSERT INTO TRANSACTION (ID_TRANSACTION, TRANSACTION_TYPE, TRANSACTION_VALUE, ACCOUNT_DESTINATION_ID, CLIENT_ID, CREATED_DATE) VALUES (3, 'DEPOSIT', 100, 1, 1, NOW());",
    })
    void getTransactionsByClient() {
        // Given
        final var clientId = 1L;

        // When
        final var transactions = transactionService.getAllTransactionsByClient(clientId);

        // Then
        assertThat(transactions)
                .isNotNull()
                .hasSize(3);
    }
}
