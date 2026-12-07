package com.example.tender.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(name = "TenderRequest",
        description = "Дані тендеру, які задає клієнт (створення, повна заміна, а також документ, до якого застосовується PATCH)")
public record TenderRequest(
        @Schema(description = "Назва тендеру", example = "Закупівля проєкторів")
        @NotBlank @Size(max = 200) String title,

        @Schema(description = "Опис тендеру (необов'язково)", example = "10 проєкторів для аудиторій, гарантія 2 роки", nullable = true)
        @Size(max = 2000) String description,

        @Schema(description = "Ім'я хазяїна тендеру", example = "ФІОТ")
        @NotBlank @Size(max = 100) String ownerName,

        @Schema(description = "Бюджет, строго більший за нуль", example = "250000")
        @NotNull @Positive BigDecimal budget,

        @Schema(description = "Дедлайн у форматі ISO-8601 (yyyy-MM-dd); при створенні не може бути в минулому",
                example = "2027-01-31", type = "string", format = "date")
        @NotNull LocalDate deadline
) {
}
