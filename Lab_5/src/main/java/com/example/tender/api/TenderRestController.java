package com.example.tender.api;

import com.example.tender.api.dto.PageResponse;
import com.example.tender.api.dto.TenderRequest;
import com.example.tender.api.dto.TenderResponse;
import com.example.tender.model.Tender;
import com.example.tender.model.TenderStatus;
import com.example.tender.service.TenderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/tenders")
@Tag(name = "Tenders", description = "Керування тендерами: CRUD, фільтрація, пагінація, часткове оновлення")
public class TenderRestController {

    static final String JSON_PATCH = "application/json-patch+json";
    static final String MERGE_PATCH = "application/merge-patch+json";

    private final TenderRestService service;
    private final TenderService tenderService;

    public TenderRestController(TenderRestService service, TenderService tenderService) {
        this.service = service;
        this.tenderService = tenderService;
    }

    @Operation(summary = "Список тендерів",
            description = "Повертає сторінку тендерів усіх станів. Підтримує пошук за ключовими словами "
                    + "(кожне слово має бути в назві або описі), фільтри за станом, хазяїном, діапазонами бюджету "
                    + "та дедлайну, сортування й пагінацію. Усі фільтри комбінуються через логічне «І».")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Сторінку результатів отримано (може бути порожньою)"),
            @ApiResponse(responseCode = "400", description = "Некоректні параметри: page < 0, size поза межами 1..100, "
                    + "невідомі sortBy/order/status, неправильний формат числа чи дати, перевернутий діапазон")
    })
    @GetMapping
    public PageResponse<TenderResponse> list(
            @Parameter(description = "Ключові слова через пробіл", example = "ноутбуків") @RequestParam(required = false) String q,
            @Parameter(description = "Фільтр за станом") @RequestParam(required = false) TenderStatus status,
            @Parameter(description = "Фільтр за хазяїном (без урахування регістру)", example = "ФІОТ") @RequestParam(required = false) String ownerName,
            @Parameter(description = "Мінімальний бюджет (включно)", example = "100000") @RequestParam(required = false) BigDecimal minBudget,
            @Parameter(description = "Максимальний бюджет (включно)", example = "2000000") @RequestParam(required = false) BigDecimal maxBudget,
            @Parameter(description = "Дедлайн не раніше за дату (yyyy-MM-dd)", example = "2026-12-01")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate deadlineFrom,
            @Parameter(description = "Дедлайн не пізніше за дату (yyyy-MM-dd)", example = "2027-12-31")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate deadlineTo,
            @Parameter(description = "Номер сторінки, починаючи з 0") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Розмір сторінки, 1..100") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Поле сортування", schema = @Schema(allowableValues = {"id", "title", "budget", "deadline"}))
            @RequestParam(defaultValue = "id") String sortBy,
            @Parameter(description = "Напрям сортування", schema = @Schema(allowableValues = {"asc", "desc"}))
            @RequestParam(defaultValue = "asc") String order) {
        PageResponse<Tender> p = service.search(q, status, ownerName, minBudget, maxBudget,
                deadlineFrom, deadlineTo, page, size, sortBy, order);
        return new PageResponse<>(p.content().stream().map(this::toResponse).toList(),
                p.page(), p.size(), p.totalElements(), p.totalPages());
    }

    @Operation(summary = "Отримати тендер",
            description = "Повертає один тендер за ідентифікатором, незалежно від його стану.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Тендер знайдено"),
            @ApiResponse(responseCode = "400", description = "Ідентифікатор не є числом"),
            @ApiResponse(responseCode = "404", description = "Тендер не знайдено")
    })
    @GetMapping("/{id}")
    public TenderResponse get(@Parameter(description = "Ідентифікатор тендеру", example = "1") @PathVariable Long id) {
        return toResponse(service.get(id));
    }

    @Operation(summary = "Створити тендер",
            description = "Створює тендер у стані DRAFT. Хазяїном стає особа, вказана в ownerName. "
                    + "У заголовку Location повертається адреса створеного ресурсу.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Тендер створено, заголовок Location містить його адресу"),
            @ApiResponse(responseCode = "400", description = "Тіло запиту не є коректним JSON або містить значення неправильного типу/формату"),
            @ApiResponse(responseCode = "415", description = "Content-Type має бути application/json"),
            @ApiResponse(responseCode = "422", description = "Помилка валідації: порожня назва, бюджет ≤ 0, дедлайн у минулому тощо")
    })
    @PostMapping
    public ResponseEntity<TenderResponse> create(@Valid @RequestBody TenderRequest body) {
        Tender created = service.create(body);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.getId()).toUri();
        return ResponseEntity.created(location).body(toResponse(created));
    }

    @Operation(summary = "Повністю замінити тендер",
            description = "Замінює всі редаговані поля тендеру (title, description, ownerName, budget, deadline). "
                    + "Усі обов'язкові поля мають бути передані. Стан, посилання для поширення та пропозиції не змінюються. "
                    + "Дедлайн перевіряється на «не в минулому» лише якщо його змінюють.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Тендер оновлено"),
            @ApiResponse(responseCode = "400", description = "Некоректний JSON або значення неправильного типу"),
            @ApiResponse(responseCode = "404", description = "Тендер не знайдено"),
            @ApiResponse(responseCode = "415", description = "Content-Type має бути application/json"),
            @ApiResponse(responseCode = "422", description = "Помилка валідації даних")
    })
    @PutMapping("/{id}")
    public TenderResponse replace(@Parameter(description = "Ідентифікатор тендеру", example = "1") @PathVariable Long id,
                                  @Valid @RequestBody TenderRequest body) {
        return toResponse(service.replace(id, body));
    }

    @Operation(summary = "Часткове оновлення тендеру (RFC 6902 / RFC 7386)",
            description = "Змінює лише частину полів. Тип patch визначається заголовком Content-Type: "
                    + "`application/json-patch+json` - масив операцій RFC 6902 (add, remove, replace, move, copy, test); "
                    + "`application/merge-patch+json` - JSON Merge Patch RFC 7386 (значення null видаляє поле). "
                    + "Patch застосовується до представлення TenderRequest, тому змінити id, стан чи посилання через PATCH неможливо. "
                    + "Після застосування patch результат повністю валідується.")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Patch-документ", required = true,
            content = {
                    @Content(mediaType = JSON_PATCH, schema = @Schema(type = "array", example =
                            "[{\"op\":\"replace\",\"path\":\"/budget\",\"value\":450000},{\"op\":\"remove\",\"path\":\"/description\"}]")),
                    @Content(mediaType = MERGE_PATCH, schema = @Schema(type = "object"),
                            examples = @ExampleObject(value = "{\"title\":\"Нова назва\",\"description\":null}"))
            })
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Тендер оновлено"),
            @ApiResponse(responseCode = "400", description = "Некоректний patch: не JSON, невідома операція, неіснуючий шлях, "
                    + "невдала операція test, невідоме поле або значення неправильного типу"),
            @ApiResponse(responseCode = "404", description = "Тендер не знайдено"),
            @ApiResponse(responseCode = "415", description = "Content-Type має бути application/json-patch+json або application/merge-patch+json"),
            @ApiResponse(responseCode = "422", description = "Після застосування patch дані не проходять валідацію")
    })
    @PatchMapping(path = "/{id}", consumes = {JSON_PATCH, MERGE_PATCH})
    public TenderResponse patch(@Parameter(description = "Ідентифікатор тендеру", example = "1") @PathVariable Long id,
                                @Parameter(hidden = true) @RequestHeader(HttpHeaders.CONTENT_TYPE) MediaType contentType,
                                @RequestBody String body) {
        TenderRestService.PatchType type = MediaType.parseMediaType(JSON_PATCH).isCompatibleWith(contentType)
                ? TenderRestService.PatchType.JSON_PATCH
                : TenderRestService.PatchType.MERGE_PATCH;
        return toResponse(service.patch(id, type, body));
    }

    @Operation(summary = "Видалити тендер",
            description = "Видаляє тендер разом з усіма його пропозиціями. Повторне видалення повертає 404.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Тендер видалено, тіла відповіді немає"),
            @ApiResponse(responseCode = "400", description = "Ідентифікатор не є числом"),
            @ApiResponse(responseCode = "404", description = "Тендер не знайдено")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@Parameter(description = "Ідентифікатор тендеру", example = "1") @PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    private TenderResponse toResponse(Tender t) {
        return TenderResponse.of(t, tenderService.getShareUrl(t), tenderService.isActive(t));
    }
}
