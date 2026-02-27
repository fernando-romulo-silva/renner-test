package br.com.renner.domain;

import static br.com.renner.domain.TransactionType.DEPOSIT;
import static br.com.renner.domain.TransactionType.TRANSFER;
import static br.com.renner.domain.TransactionType.WITHDRAWAL;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.TestInstance.Lifecycle.PER_CLASS;

import java.math.BigDecimal;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import br.com.renner.infra.exception.InsufficientBalanceException;

@Tag("unit")
@DisplayName("Test the Transaction entity, unhappy Path :(")
@TestInstance(PER_CLASS)
@TestMethodOrder(OrderAnnotation.class)
class TransactionUnhappyPathTest {

    Stream<Arguments> apolicyInvalidData() {
        final var client = new Client("John Doe");
        final var value = BigDecimal.valueOf(100);
        final var type = TRANSFER;
        final var accountSource = new Account(client);
        final var accountDestination = new Account(client);

        return Stream.of(
                Arguments.of(null, type, value, accountDestination, accountSource),
                Arguments.of(client, null, value, accountDestination, accountSource),
                Arguments.of(client, type, null, accountDestination, accountSource),
                Arguments.of(client, type, value, null, accountSource),
                Arguments.of(client, type, value, accountDestination, null));
    }

    @Order(1)
    @DisplayName("Test the Transaction creation with invalid values")
    @ParameterizedTest(name = "Test Transaction creation with invalid data: {index} - client: {0}, type: {1}, value: {2}, accountDestination: {3}, accountSource: {4}")
    @MethodSource("apolicyInvalidData")
    void createInvalidTransactionTest(
            // given
            final Client client,
            final TransactionType type,
            final BigDecimal value,
            final Account accountDestination,
            final Account accountSource) {

        // when & then
        assertThrows(IllegalArgumentException.class,
                () -> new Transaction.Builder().with($ -> {
                    $.client = client;
                    $.type = type;
                    $.value = value;
                    $.accountDestination = accountDestination;
                    $.accountSource = accountSource;
                }).build());
    }

    @Test
    @Order(2)
    @DisplayName("Try to create a WITHDRAWAL transaction with null accountSource")
    void createWithdrawalTransactionWithNullAccountSourceTest() {
        // given
        final var client = new Client("John Doe");
        final var value = BigDecimal.valueOf(100);
        final var type = WITHDRAWAL;
        final var accountSource = (Account) null;

        // when & then
        assertThrows(IllegalArgumentException.class,
                () -> new Transaction.Builder().with($ -> {
                    $.client = client;
                    $.type = type;
                    $.value = value;
                    $.accountSource = accountSource;
                }).build());
    }

    @Test
    @Order(3)
    @DisplayName("Try to create a DEPOSIT transaction with null accountDestination")
    void createDepositTransactionWithNullAccountDestinationTest() {
        // given
        final var client = new Client("John Doe");
        final var value = BigDecimal.valueOf(100);
        final var type = DEPOSIT;
        final var accountDestination = (Account) null;

        // when & then
        assertThrows(IllegalArgumentException.class,
                () -> new Transaction.Builder().with($ -> {
                    $.client = client;
                    $.type = type;
                    $.value = value;
                    $.accountDestination = accountDestination;
                }).build());
    }

    Stream<Arguments> createTransferTransactionWithNullAccountData() {

        final var client = new Client("Jane Doe");
        final var accountSource = new Account(client);
        final var accountDestination = new Account(client);

        return Stream.of(
                Arguments.of(null, accountSource),
                Arguments.of(accountDestination, null));
    }

    @Order(4)
    @DisplayName("Try to create a TRANSFER transaction with null accountSource or accountDestination")
    @ParameterizedTest(name = "Test TRANSFER Transaction creation with null account: {index} - accountSource: {0}, accountDestination: {1}")
    @MethodSource("createTransferTransactionWithNullAccountData")
    void createTransferTransactionWithNullAccountTest(final Account accountSource, final Account accountDestination) {
        // given
        final var client = new Client("John Doe");
        final var value = BigDecimal.valueOf(100);
        final var type = TRANSFER;

        // when & then
        assertThrows(IllegalArgumentException.class,
                () -> new Transaction.Builder().with($ -> {
                    $.client = client;
                    $.type = type;
                    $.value = value;
                    $.accountSource = accountSource;
                    $.accountDestination = accountDestination;
                }).build());
    }

    @Test
    @Order(5)
    @DisplayName("Try to create a TRANSFER transaction with accountSource having insufficient balance")
    void createTransferTransactionAccountSourceWithInsufficientBalanceTest() {
        // given
        final var client = new Client("John Doe");
        final var value = BigDecimal.valueOf(100);
        final var type = TRANSFER;
        final var accountSource = new Account(client);
        final var accountDestination = new Account(client);

        // when & then
        assertThrows(IllegalArgumentException.class,
                () -> new Transaction.Builder().with($ -> {
                    $.client = client;
                    $.type = type;
                    $.value = value;
                    $.accountSource = accountSource;
                    $.accountDestination = accountDestination;
                }).build());
    }

    @Test
    @Order(6)
    @DisplayName("Try to create a WITHDRAWAL transaction with accountSource having insufficient balance")
    void createWithdrawalTransactionWithInsufficientBalanceTest() {
        // given
        final var client = new Client("John Doe");
        final var value = BigDecimal.valueOf(100);
        final var type = WITHDRAWAL;
        final var accountSource = new Account(client);

        // when & then
        assertThrows(InsufficientBalanceException.class,
                () -> new Transaction.Builder().with($ -> {
                    $.client = client;
                    $.type = type;
                    $.value = value;
                    $.accountSource = accountSource;
                }).build());
    }

    @Test
    @Order(7)
    @DisplayName("Try to create a transaction with negative value")
    void createTransactionWithNegativeValueTest() {
        // given
        final var client = new Client("John Doe");
        final var value = BigDecimal.valueOf(-100);
        final var type = DEPOSIT;
        final var accountDestination = new Account(client);

        // when & then
        assertThrows(IllegalArgumentException.class,
                () -> new Transaction.Builder().with($ -> {
                    $.client = client;
                    $.type = type;
                    $.value = value;
                    $.accountDestination = accountDestination;
                }).build());
    }
}
