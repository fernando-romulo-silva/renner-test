package br.com.renner.dto;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;

import br.com.renner.domain.TransactionType;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "TransactionGetByClientResponse", description = "Response structure to find Transaction by Client Id")
public record TransactionGetByClientResponse(

		@Schema(name = "id", description = "The transaction identification", requiredMode = Schema.RequiredMode.REQUIRED, example = "3") //
		@JsonProperty(value = "id", required = true) //
		Long id,

		@Schema(name = "value", description = "The transaction value", requiredMode = Schema.RequiredMode.REQUIRED, example = "1000.00") //
		@JsonProperty(value = "value", required = true) //
		BigDecimal value,

		@Schema(name = "type", description = "The transaction type", requiredMode = Schema.RequiredMode.REQUIRED, example = "DEPOSIT") //
		@JsonProperty(value = "type", required = true) //
		TransactionType type) {

}
