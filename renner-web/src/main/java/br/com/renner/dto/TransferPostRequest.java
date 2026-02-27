package br.com.renner.dto;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Schema(name = "TransferPostRequest", description = "Request structure to create a transfer")
public record TransferPostRequest(

		@NotNull(message = "Account destination ID is required") //
		@Schema(name = "accountDestinationId", description = "The account destination identification", requiredMode = Schema.RequiredMode.REQUIRED, example = "1") //
		Long accountDestinationId,

		@NotNull(message = "Account source ID is required") //
		@Schema(name = "accountSourceId", description = "The account source identification", requiredMode = Schema.RequiredMode.REQUIRED, example = "1") //
		Long accountSourceId,

		@NotNull(message = "Client ID is required") //
		@Schema(name = "clientId", description = "The client identification", requiredMode = Schema.RequiredMode.REQUIRED, example = "1") //
		Long clientId,

		@NotNull(message = "Value is required") //
		@Min(value = 1, message = "Value must be greater than zero") //
		@Schema(name = "value", description = "The transfer value", requiredMode = Schema.RequiredMode.REQUIRED, example = "100.00") //
		BigDecimal value) {
}
