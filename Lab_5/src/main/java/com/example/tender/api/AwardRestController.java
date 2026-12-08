package com.example.tender.api;

import com.example.tender.service.AwardService;
import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@Tag(name = "Award", description = "Визначення переможця тендеру")
public class AwardRestController {
    private final AwardService service;

    public AwardRestController(AwardService service) { this.service = service; }

    @Operation(summary = "Визначити переможця",
            description = "В одній транзакції зупиняє тендер і позначає пропозицію переможною. "
                    + "Якщо пропозиція не належить тендеру, обидві зміни відкочуються.")
    @ApiResponse(responseCode = "204", description = "Переможця визначено")
    @ApiResponse(responseCode = "400", description = "Некоректний ідентифікатор")
    @ApiResponse(responseCode = "404", description = "Тендер або пропозицію не знайдено")
    @ApiResponse(responseCode = "409", description = "Тендер не запущено")
    @ApiResponse(responseCode = "500", description = "Помилка сервера або БД")
    @PostMapping("/api/tenders/{tenderId}/winner/{proposalId}")
    public ResponseEntity<Void> award(
            @Parameter(description = "Ідентифікатор тендеру", example = "1") @PathVariable Long tenderId,
            @Parameter(description = "Ідентифікатор пропозиції", example = "1") @PathVariable Long proposalId) {
        service.award(tenderId, proposalId);
        return ResponseEntity.noContent().build();
    }
}
