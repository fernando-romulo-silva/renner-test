package br.com.renner.domain;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.TestInstance.Lifecycle.PER_CLASS;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;

@Tag("unit")
@DisplayName("Test the client entity, unhappy Path :(")
@TestInstance(PER_CLASS)
@TestMethodOrder(OrderAnnotation.class)
public class ClientUnhappyPathTest {

    @Test
    @Order(1)
    @DisplayName("Try to create a client with null name")
    void tryCreateClientWithNullName() {
        // given
        final var name = (String) null;
        // when and then
        assertThrows(IllegalArgumentException.class, () -> new Client(name));
    }
}
