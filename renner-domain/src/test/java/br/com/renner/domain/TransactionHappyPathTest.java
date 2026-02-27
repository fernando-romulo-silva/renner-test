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
import org.springframework.test.util.ReflectionTestUtils;

import com.jparams.verifier.tostring.ToStringVerifier;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import nl.jqno.equalsverifier.EqualsVerifier;

@Tag("unit")
@DisplayName("Test the Transaction entity, happy Path :)")
@TestInstance(PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class TransactionHappyPathTest {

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
    @DisplayName("Create a transaction with type DEPOSIT")
    void createTransactionWithTypeDeposit() {
        // given
        final var client = new Client("John Doe");
        final var account = new Account(client);
        final var value = BigDecimal.valueOf(100);
        final var type = TransactionType.DEPOSIT;

        // when
        final var transaction = assertDoesNotThrow(() -> new Transaction.Builder().with($ -> {
            $.type = type;
            $.value = value;
            $.client = client;
            $.accountDestination = account;
        }).build());

        // then
        assertThat(transaction)
                .returns(type, Transaction::getType)
                .returns(value, Transaction::getValue)
                .returns(client, Transaction::getClient)
                .returns(account, Transaction::getAccountDestination)
                .returns(null, Transaction::getAccountSource)
                .extracting(Transaction::getCreatedAt)
                .satisfies(createAt -> assertThat(createAt)
                        .isNotNull()
                        .isCloseTo(LocalDateTime.now(), within(10, ChronoUnit.SECONDS)));

        assertThat(account)
                .returns(new BigDecimal("0").add(value), Account::getBalance);
    }

    @Test
    @Order(4)
    @DisplayName("Create a transaction with type WITHDRAWAL")
    void createTransactionWithTypeWithdraw() {
        // given
        final var client = new Client("John Doe");
        final var account = new Account(client);
        ReflectionTestUtils.setField(account, "balance", new BigDecimal("1000"));

        final var value = BigDecimal.valueOf(100);
        final var type = TransactionType.WITHDRAWAL;

        // when
        final var transaction = assertDoesNotThrow(() -> new Transaction.Builder().with($ -> {
            $.type = type;
            $.value = value;
            $.client = client;
            $.accountSource = account;
        }).build());

        // then
        assertThat(transaction)
                .returns(type, Transaction::getType)
                .returns(value, Transaction::getValue)
                .returns(client, Transaction::getClient)
                .returns(account, Transaction::getAccountSource)
                .returns(null, Transaction::getAccountDestination)
                .extracting(Transaction::getCreatedAt)
                .satisfies(createAt -> assertThat(createAt)
                        .isNotNull()
                        .isCloseTo(LocalDateTime.now(), within(10, ChronoUnit.SECONDS)));

        assertThat(account)
                .returns(new BigDecimal("1000").subtract(value), Account::getBalance);
    }

    @Test
    @Order(5)
    @DisplayName("Create a transaction with type TRANSFER")
    void createTransactionWithTypeTransfer() {
        // given
        final var client = new Client("John Doe");

        final var accountSource = new Account(client);
        ReflectionTestUtils.setField(accountSource, "balance", new BigDecimal("1000"));
        ReflectionTestUtils.setField(accountSource, "id", 1L);

        final var accountDestination = new Account(client);
        ReflectionTestUtils.setField(accountDestination, "id", 2L);
        ReflectionTestUtils.setField(accountDestination, "balance", new BigDecimal("1000"));

        final var value = BigDecimal.valueOf(100);
        final var type = TransactionType.TRANSFER;

        // when
        final var transaction = assertDoesNotThrow(() -> new Transaction.Builder().with($ -> {
            $.type = type;
            $.value = value;
            $.client = client;
            $.accountSource = accountSource;
            $.accountDestination = accountDestination;
        }).build());

        // then
        assertThat(transaction)
                .returns(type, Transaction::getType)
                .returns(value, Transaction::getValue)
                .returns(client, Transaction::getClient)
                .returns(accountSource, Transaction::getAccountSource)
                .returns(accountDestination, Transaction::getAccountDestination)
                .extracting(Transaction::getCreatedAt)
                .satisfies(createAt -> assertThat(createAt)
                        .isNotNull()
                        .isCloseTo(LocalDateTime.now(), within(10, ChronoUnit.SECONDS)));

        assertThat(accountDestination)
                .returns(new BigDecimal("1000").add(value), Account::getBalance);

        assertThat(accountSource)
                .returns(new BigDecimal("1000").subtract(value), Account::getBalance);
    }

}
