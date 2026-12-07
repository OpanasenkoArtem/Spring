package com.example.tender.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Сторінка результатів")
public record PageResponse<T>(
        @Schema(description = "Елементи поточної сторінки") List<T> content,
        @Schema(description = "Номер сторінки (з 0)", example = "0") int page,
        @Schema(description = "Розмір сторінки", example = "10") int size,
        @Schema(description = "Загальна кількість елементів після фільтрації", example = "4") long totalElements,
        @Schema(description = "Загальна кількість сторінок", example = "1") int totalPages
) {
}
