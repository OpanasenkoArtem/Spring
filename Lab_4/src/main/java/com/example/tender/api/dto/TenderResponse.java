package com.example.tender.api.dto;

import com.example.tender.model.Tender;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(name = "TenderResponse", description = "Тендер у відповіді сервера")
public record TenderResponse(
        @Schema(description = "Ідентифікатор", example = "1") Long id,
        @Schema(description = "Назва") String title,
        @Schema(description = "Опис", nullable = true) String description,
        @Schema(description = "Хазяїн тендеру") String ownerName,
        @Schema(description = "Бюджет") BigDecimal budget,
        @Schema(description = "Дедлайн", type = "string", format = "date") LocalDate deadline,
        @Schema(description = "Стан тендеру (лише для читання)", allowableValues = {"DRAFT", "ACTIVE", "STOPPED"}) String status,
        @Schema(description = "Посилання для поширення, якщо хазяїн його згенерував", nullable = true) String shareUrl,
        @Schema(description = "Чи приймає тендер пропозиції зараз (стан ACTIVE і дедлайн не минув)") boolean acceptingProposals
) {
    public static TenderResponse of(Tender t, String shareUrl, boolean accepting) {
        return new TenderResponse(t.getId(), t.getTitle(), t.getDescription(), t.getOwnerName(),
                t.getBudget(), t.getDeadline(), t.getStatus().name(), shareUrl, accepting);
    }
}
