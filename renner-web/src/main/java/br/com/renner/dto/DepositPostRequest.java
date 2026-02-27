package br.com.renner.dto;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Schema(name = "DepositPostRequest", description = "Request structure to create a deposit")
public record DepositPostRequest(
        @NotNull(message = "Account ID is required") //

        @Schema(name = "accountId", description = "The account identification", requiredMode = Schema.RequiredMode.REQUIRED, example = "1") //
        Long accountId,

        @NotNull(message = "Client ID is required") //
        @Schema(name = "clientId", description = "The client identification", requiredMode = Schema.RequiredMode.REQUIRED, example = "1") //
        Long clientId,

        @NotNull(message = "Value is required") //
        @Min(value = 1, message = "Value must be bigger than zero") //
        @Schema(name = "value", description = "The deposit value", requiredMode = Schema.RequiredMode.REQUIRED, example = "100.00") //
        BigDecimal value) {

}
