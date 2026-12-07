package com.example.tender.api.dto;

import com.example.tender.model.Proposal;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(name = "ProposalResponse", description = "Тендерна пропозиція у відповіді сервера")
public record ProposalResponse(
        @Schema(description = "Ідентифікатор пропозиції", example = "1") Long id,
        @Schema(description = "Ідентифікатор тендеру", example = "1") Long tenderId,
        @Schema(description = "Ім'я учасника") String bidderName,
        @Schema(description = "Сума пропозиції") BigDecimal amount,
        @Schema(description = "Коментар", nullable = true) String message,
        @Schema(description = "Реєстраційний номер пропозиції", example = "PRP-1A2B3C4D") String referenceCode
) {
    public static ProposalResponse of(Proposal p) {
        return new ProposalResponse(p.getId(), p.getTenderId(), p.getBidderName(),
                p.getAmount(), p.getMessage(), p.getReferenceCode());
    }
}
