package br.com.renner.dto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.TestInstance.Lifecycle.PER_CLASS;

import java.math.BigDecimal;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

@Tag("unit")
@DisplayName("Test the TransferPostRequest dto, unhappy path :( ")
@TestInstance(PER_CLASS)
@TestMethodOrder(OrderAnnotation.class)
class TransferPostRequestUnhappyTest {

    ValidatorFactory validatorFactory;
    Validator validator;

    @BeforeAll
    void beforeAll() {
        final var messageSource = new ReloadableResourceBundleMessageSource();
        messageSource.setBasename("classpath:messages");
        messageSource.setDefaultEncoding("UTF-8");

        validatorFactory = Validation.buildDefaultValidatorFactory();

        validator = validatorFactory.getValidator();
    }

    @AfterAll
    void afterAll() {
        validatorFactory.close();
    }

    Stream<Arguments> transferPostRequestInvalidData() {
        final var accountDestinationId = 1L;
        final var accountSourceId = 2L;
        final var clientId = 1L;
        final var value = new BigDecimal("100.00");

        return Stream.of(
                Arguments.of(null, accountSourceId, clientId, value, "Account destination ID is required"),
                Arguments.of(accountDestinationId, null, clientId, value, "Account source ID is required"),
                Arguments.of(accountDestinationId, accountSourceId, null, value, "Client ID is required"),
                Arguments.of(accountDestinationId, accountSourceId, clientId, null, "Value is required"),
                Arguments.of(accountDestinationId, accountSourceId, clientId, new BigDecimal("-100.00"),
                        "Value must be greater than zero"));
    }

    @Order(1)
    @DisplayName("Test the TransferPostRequest creation with invalid values")
    @ParameterizedTest(name = "Test TransferPostRequest creation with invalid data: accountDestinationId={0}, accountSourceId={1}, clientId={2}, value={3}")
    @MethodSource("transferPostRequestInvalidData")
    void createInvalidTransferPostRequestTest(
            // given
            final Long accountDestinationId,
            final Long accountSourceId,
            final Long clientId,
            final BigDecimal value,
            final String expectedMessage) {

        // when
        final var violations = assertDoesNotThrow(
                () -> validator
                        .validate(new TransferPostRequest(accountDestinationId, accountSourceId, clientId, value)));

        // then
        assertThat(violations)
                .isNotEmpty()
                .extracting(ConstraintViolation::getMessage)
                .containsExactlyInAnyOrder(expectedMessage);
    }
}
