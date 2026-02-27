package br.com.renner.dto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.TestInstance.Lifecycle.PER_CLASS;

import java.math.BigDecimal;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

@Tag("unit")
@DisplayName("Test the TransferPostRequest dto, happy Path :)")
@TestInstance(PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class TransferPostRequestHappyTest {

    ValidatorFactory validatorFactory;
    Validator validator;

    @BeforeAll
    void beforeAll() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    void afterAll() {
        validatorFactory.close();
    }

    @Test
    @Order(1)
    @DisplayName("Test TransferPostRequest dto creation with valid data")
    void transferCreationTest() {
        // given
        final var accountDestinationId = 1L;
        final var accountSourceId = 2L;
        final var clientId = 1L;
        final var value = new BigDecimal("100.00");

        final var transfer = new TransferPostRequest(accountDestinationId, accountSourceId, clientId, value);

        // when
        final var violations = assertDoesNotThrow(() -> validator.validate(transfer));

        // then
        assertThat(violations).isEmpty();

        assertThat(transfer)
                .returns(accountDestinationId, TransferPostRequest::accountDestinationId)
                .returns(accountSourceId, TransferPostRequest::accountSourceId)
                .returns(clientId, TransferPostRequest::clientId)
                .returns(value, TransferPostRequest::value);
    }
}
