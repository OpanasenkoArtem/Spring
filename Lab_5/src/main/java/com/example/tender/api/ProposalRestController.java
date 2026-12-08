package com.example.tender.api;

import com.example.tender.api.dto.ProposalRequest;
import com.example.tender.api.dto.ProposalResponse;
import com.example.tender.model.Proposal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/tenders/{tenderId}/proposals")
@Tag(name = "Proposals", description = "Тендерні пропозиції (вкладений ресурс тендеру)")
public class ProposalRestController {

    private final ProposalRestService service;

    public ProposalRestController(ProposalRestService service) {
        this.service = service;
    }

    @Operation(summary = "Список пропозицій тендеру",
            description = "Повертає всі пропозиції, подані до вказаного тендеру, у порядку подання.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Список отримано (може бути порожнім)"),
            @ApiResponse(responseCode = "404", description = "Тендер не знайдено")
    })
    @GetMapping
    public List<ProposalResponse> list(@Parameter(description = "Ідентифікатор тендеру", example = "1") @PathVariable Long tenderId) {
        return service.list(tenderId).stream().map(ProposalResponse::of).toList();
    }

    @Operation(summary = "Отримати пропозицію",
            description = "Повертає одну пропозицію тендеру за її ідентифікатором.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Пропозицію знайдено"),
            @ApiResponse(responseCode = "404", description = "Тендер або пропозицію не знайдено")
    })
    @GetMapping("/{proposalId}")
    public ProposalResponse get(@Parameter(description = "Ідентифікатор тендеру", example = "1") @PathVariable Long tenderId,
                                @Parameter(description = "Ідентифікатор пропозиції", example = "1") @PathVariable Long proposalId) {
        return ProposalResponse.of(service.get(tenderId, proposalId));
    }

    @Operation(summary = "Подати пропозицію",
            description = "Створює пропозицію до тендеру й видає їй реєстраційний номер. Пропозиції приймає лише активний тендер "
                    + "(стан ACTIVE, дедлайн не минув). Хазяїн не може подавати пропозицію на власний тендер.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Пропозицію створено, заголовок Location містить її адресу"),
            @ApiResponse(responseCode = "400", description = "Некоректний JSON або значення неправильного типу"),
            @ApiResponse(responseCode = "404", description = "Тендер не знайдено"),
            @ApiResponse(responseCode = "409", description = "Тендер не приймає пропозицій (не запущений, зупинений або завершений)"),
            @ApiResponse(responseCode = "415", description = "Content-Type має бути application/json"),
            @ApiResponse(responseCode = "422", description = "Помилка валідації або порушено бізнес-правило (сума ≤ 0, порожнє ім'я, учасник є хазяїном тендеру)")
    })
    @PostMapping
    public ResponseEntity<ProposalResponse> create(@Parameter(description = "Ідентифікатор тендеру", example = "1") @PathVariable Long tenderId,
                                                   @Valid @RequestBody ProposalRequest body) {
        Proposal created = service.create(tenderId, body);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.getId()).toUri();
        return ResponseEntity.created(location).body(ProposalResponse.of(created));
    }
}
