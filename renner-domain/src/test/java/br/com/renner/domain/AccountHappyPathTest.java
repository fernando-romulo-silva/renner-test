package br.com.renner.domain;

import static com.jparams.verifier.tostring.NameStyle.SIMPLE_NAME;
import static nl.jqno.equalsverifier.Warning.NONFINAL_FIELDS;
import static nl.jqno.equalsverifier.Warning.REFERENCE_EQUALITY;
import static nl.jqno.equalsverifier.Warning.STRICT_INHERITANCE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.TestInstance.Lifecycle.PER_CLASS;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;

import com.jparams.verifier.tostring.ToStringVerifier;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import nl.jqno.equalsverifier.EqualsVerifier;

@Tag("unit")
@DisplayName("Test the account entity, happy Path :)")
@TestInstance(PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AccountHappyPathTest {

    @Test
    @Order(1)
    @DisplayName("Test the equals And HashCode Contract")
    void tryEqualsAndHashCodeContractTest() {
        EqualsVerifier.forClass(Account.class)
                .suppress(NONFINAL_FIELDS, STRICT_INHERITANCE, REFERENCE_EQUALITY)
                .withIgnoredAnnotations(Entity.class, Id.class, Column.class, Table.class, GeneratedValue.class)
                .withOnlyTheseFields("id") //
                .verify();
    }

    @Test
    @Order(2)
    @DisplayName("Test the toString method")
    void tryToStringTest() {
        ToStringVerifier.forClass(Account.class)
                .withClassName(SIMPLE_NAME)
                .withIgnoredFields("createdAt", "updatedAt", "version")
                .withFailOnExcludedFields(false)
                .verify();
    }

    @Test
    @Order(3)
    @DisplayName("Test Account creation with valid data")
    void createAccountTest() {
        // Given
        final var client = new Client("John Doe");

        // When
        final var account = assertDoesNotThrow(() -> new Account(client));

        // Then
        assertThat(account)
                .isNotNull()
                .returns(BigDecimal.ZERO, Account::getBalance)
                .returns(client, Account::getClient)
                .extracting(Account::getCreatedAt)
                .satisfies(createAt -> assertThat(createAt)
                        .isNotNull()
                        .isCloseTo(LocalDateTime.now(), within(10, ChronoUnit.SECONDS)));
    }
}
