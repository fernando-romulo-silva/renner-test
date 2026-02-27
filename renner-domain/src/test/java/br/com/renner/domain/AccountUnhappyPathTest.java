package br.com.renner.domain;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.TestInstance.Lifecycle.PER_CLASS;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.test.util.ReflectionTestUtils;

import br.com.renner.infra.exception.InsufficientBalanceException;
import br.com.renner.infra.exception.InvalidValueException;

@Tag("unit")
@DisplayName("Test the account entity, unhappy Path :(")
@TestInstance(PER_CLASS)
@TestMethodOrder(OrderAnnotation.class)
class AccountUnhappyPathTest {

    @Test
    @Order(1)
    @DisplayName("Try to create an account with null client")
    void tryCreateAccountWithNullClient() {
        // given
        final var client = (Client) null;
        // when and then
        assertThrows(IllegalArgumentException.class, () -> new Account(client));
    }

    @Test
    @Order(2)
    void tryToSubtractBalanceWithNullValue() {
        // given
        final var account = new Account(new Client("John Doe"));
        // when and then
        assertThrows(IllegalArgumentException.class, () -> account.subtractBalance(null));
    }

    @Test
    @Order(3)
    void tryToSubtractBalanceWithValueGreaterThanBalance() {
        // given
        final var account = new Account(new Client("John Doe"));
        ReflectionTestUtils.setField(account, "balance", BigDecimal.valueOf(0));

        // when and then
        assertThrows(InsufficientBalanceException.class,
                () -> account.subtractBalance(account.getBalance().add(BigDecimal.ONE)));
    }

    @Test
    @Order(4)
    void tryToSubtractNegativeValue() {
        // given
        final var account = new Account(new Client("John Doe"));
        // when and then
        assertThrows(InvalidValueException.class, () -> account.subtractBalance(BigDecimal.valueOf(-1)));
    }

    @Test
    @Order(5)
    void tryToAddBalanceWithNullValue() {
        // given
        final var account = new Account(new Client("John Doe"));
        // when and then
        assertThrows(IllegalArgumentException.class, () -> account.addBalance(null));
    }

    @Test
    @Order(6)
    void tryToAddBalanceWithNegativeValue() {
        // given
        final var account = new Account(new Client("John Doe"));
        // when and then
        assertThrows(InvalidValueException.class, () -> account.addBalance(BigDecimal.valueOf(-1)));
    }
}
