package com.example.tender.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Schema(name = "ProposalRequest", description = "Дані для подання тендерної пропозиції")
public record ProposalRequest(
        @Schema(description = "Ім'я учасника", example = "ТОВ «Техно»")
        @NotBlank @Size(max = 100) String bidderName,

        @Schema(description = "Запропонована сума, строго більша за нуль", example = "1400000")
        @NotNull @Positive BigDecimal amount,

        @Schema(description = "Коментар (необов'язково)", example = "Доставка включена", nullable = true)
        @Size(max = 2000) String message
) {
}
