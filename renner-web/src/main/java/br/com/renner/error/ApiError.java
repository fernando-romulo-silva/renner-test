package br.com.renner.error;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
@Schema(name = "ApiError", description = "Error response structure")
public record ApiError(

        @JsonFormat(pattern = "dd-MM-yyyy HH:mm:ss") //
        @Schema(name = "timestamp", description = "The error timestamp", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "26-05-2024 10:30:00") //
        LocalDateTime timestamp,

        @Schema(name = "code", description = "The error code", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "400") //
        Integer code,

        @Schema(name = "status", description = "The error status", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "Bad Request") //
        String status,

        @Schema(name = "errors", description = "The error messages", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "[\"Error 1\", \"Error 2\"]") //
        List<String> errors) {
}
