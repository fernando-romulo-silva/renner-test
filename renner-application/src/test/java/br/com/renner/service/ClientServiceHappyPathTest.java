package br.com.renner.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.annotation.DirtiesContext.ClassMode;

@SpringBootTest
@Tag("integration")
@DisplayName("Integration Test for ClientService, happy path :D ")
@DirtiesContext(classMode = ClassMode.AFTER_EACH_TEST_METHOD)
@TestMethodOrder(OrderAnnotation.class)
class ClientServiceHappyPathTest {

    @Autowired
    ClientService clientService;

    @Test
    @DisplayName("Should create a client")
    void shouldCreateClient() {
        // Given
        final var name = "John Doe";

        // When
        final var client = assertDoesNotThrow(() -> clientService.createClient(name));

        // Then
        assertThat(client).isNotNull()
                .satisfies(c -> {
                    assertThat(c.getId()).isNotNull().isEqualTo(1L);
                    assertThat(c.getName()).isEqualTo(name);
                });
    }

}
