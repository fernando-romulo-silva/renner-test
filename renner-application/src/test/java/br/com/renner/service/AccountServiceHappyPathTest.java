package br.com.renner.service;

import static java.math.BigDecimal.ZERO;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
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

import br.com.renner.domain.ClientRepository;

@SpringBootTest
@Tag("integration")
@DisplayName("Integration Test for AccountService, happy path :D ")
@DirtiesContext(classMode = ClassMode.AFTER_EACH_TEST_METHOD)
@TestMethodOrder(OrderAnnotation.class)
class AccountServiceHappyPathTest {

    @Autowired
    AccountService accountService;

    @Autowired
    ClientRepository clientRepository;

    @Test
    @Order(1)
    @DisplayName("Should create an account for a client")
    @Sql(statements = "INSERT INTO CLIENT (ID, NAME, CREATED_DATE) VALUES (1, 'John Doe', NOW());")
    void shouldCreateAccountForClient() {
        // Given
        final var client = clientRepository.findById(1L).get();

        // When
        final var account = assertDoesNotThrow(() -> accountService.createAccount(client.getId()));

        // Then
        assertThat(account).isNotNull()
                .satisfies(a -> {
                    assertThat(a.getId()).isNotNull().isEqualTo(1L);
                    assertThat(a.getBalance()).isEqualTo(ZERO);
                });
    }

    @Test
    @Order(2)
    @DisplayName("Should get all accounts for a client")
    @Sql(statements = {
            "INSERT INTO CLIENT (ID, NAME, CREATED_DATE) VALUES (1, 'John Doe', NOW());",
            "INSERT INTO ACCOUNT (ID, CLIENT_ID, CREATED_DATE, BALANCE, VERSION) VALUES (1, 1, NOW(), 1000, 0);",
            "INSERT INTO ACCOUNT (ID, CLIENT_ID, CREATED_DATE, BALANCE, VERSION) VALUES (2, 1, NOW(), 1500, 0);",
    })
    void shouldGetAllAccountsByClient() {
        // Given
        final var client = clientRepository.findById(1L).get();

        // When
        final var accounts = assertDoesNotThrow(() -> accountService.getAllAccountsByClient(client.getId()));

        // Then
        assertThat(accounts)
                .isNotNull()
                .hasSize(2)
                .extracting("id", "balance")
                .containsExactlyInAnyOrder(
                        tuple(1L, new BigDecimal("1000.00")),
                        tuple(2L, new BigDecimal("1500.00")));
    }
}
