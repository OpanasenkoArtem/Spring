package com.example.tender.api;

import com.example.tender.api.dto.PageResponse;
import com.example.tender.api.dto.TenderRequest;
import com.example.tender.api.error.BadRequestException;
import com.example.tender.api.error.ValidationFailedException;
import com.example.tender.model.Tender;
import com.example.tender.model.TenderStatus;
import com.example.tender.repository.ProposalRepository;
import com.example.tender.repository.TenderRepository;
import com.example.tender.service.TenderSearchEngine;
import com.example.tender.service.TenderService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.json.Json;
import jakarta.json.JsonException;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;
import jakarta.json.JsonValue;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;

import java.io.StringReader;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class TenderRestService {

    public enum PatchType { JSON_PATCH, MERGE_PATCH }

    private final TenderRepository tenderRepository;
    private final ProposalRepository proposalRepository;
    private final TenderSearchEngine searchEngine;
    private final TenderService tenderService;
    private final Validator validator;
    private final Clock clock;
    private final ObjectMapper mapper;
    private final ObjectMapper strictMapper;

    public TenderRestService(TenderRepository tenderRepository,
                             ProposalRepository proposalRepository,
                             TenderSearchEngine searchEngine,
                             TenderService tenderService,
                             Validator validator,
                             Clock clock,
                             ObjectMapper mapper) {
        this.tenderRepository = tenderRepository;
        this.proposalRepository = proposalRepository;
        this.searchEngine = searchEngine;
        this.tenderService = tenderService;
        this.validator = validator;
        this.clock = clock;
        this.mapper = mapper;
        this.strictMapper = mapper.copy().enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    }

    public PageResponse<Tender> search(String q, TenderStatus status, String ownerName,
                                       BigDecimal minBudget, BigDecimal maxBudget,
                                       LocalDate deadlineFrom, LocalDate deadlineTo,
                                       int page, int size, String sortBy, String order) {
        if (page < 0) {
            throw new BadRequestException("Параметр page має бути не меншим за 0");
        }
        if (size < 1 || size > 100) {
            throw new BadRequestException("Параметр size має бути в межах від 1 до 100");
        }
        if (minBudget != null && maxBudget != null && minBudget.compareTo(maxBudget) > 0) {
            throw new BadRequestException("minBudget не може бути більшим за maxBudget");
        }
        if (deadlineFrom != null && deadlineTo != null && deadlineFrom.isAfter(deadlineTo)) {
            throw new BadRequestException("deadlineFrom не може бути пізніше за deadlineTo");
        }

        Comparator<Tender> comparator = switch (sortBy) {
            case "id" -> Comparator.comparing(Tender::getId);
            case "title" -> Comparator.comparing(Tender::getTitle, String.CASE_INSENSITIVE_ORDER);
            case "budget" -> Comparator.comparing(Tender::getBudget);
            case "deadline" -> Comparator.comparing(Tender::getDeadline);
            default -> throw new BadRequestException("sortBy має бути одним із: id, title, budget, deadline");
        };
        if ("desc".equalsIgnoreCase(order)) {
            comparator = comparator.reversed();
        } else if (!"asc".equalsIgnoreCase(order)) {
            throw new BadRequestException("order має бути asc або desc");
        }

        List<Tender> filtered = tenderRepository.findAll().stream()
                .filter(t -> searchEngine.matches(t, q))
                .filter(t -> status == null || t.getStatus() == status)
                .filter(t -> ownerName == null || ownerName.isBlank()
                        || t.getOwnerName().equalsIgnoreCase(ownerName.trim()))
                .filter(t -> minBudget == null || t.getBudget().compareTo(minBudget) >= 0)
                .filter(t -> maxBudget == null || t.getBudget().compareTo(maxBudget) <= 0)
                .filter(t -> deadlineFrom == null || !t.getDeadline().isBefore(deadlineFrom))
                .filter(t -> deadlineTo == null || !t.getDeadline().isAfter(deadlineTo))
                .sorted(comparator)
                .toList();

        long total = filtered.size();
        int from = (int) Math.min((long) page * size, total);
        int to = (int) Math.min((long) from + size, total);
        int totalPages = (int) Math.ceil(total / (double) size);
        return new PageResponse<>(filtered.subList(from, to), page, size, total, totalPages);
    }

    public Tender get(Long id) {
        return tenderService.getById(id);
    }

    public Tender create(TenderRequest r) {
        requireDeadlineNotInPast(r.deadline());
        return tenderRepository.save(new Tender(r.title().trim(), blankToNull(r.description()),
                r.ownerName().trim(), r.budget(), r.deadline()));
    }

    public Tender replace(Long id, TenderRequest r) {
        Tender tender = get(id);
        return apply(tender, r);
    }

    @org.springframework.transaction.annotation.Transactional
    public void delete(Long id) {
        get(id);
        proposalRepository.deleteByTenderId(id);
        tenderRepository.deleteById(id);
    }


    public Tender patch(Long id, PatchType type, String body) {
        Tender tender = get(id);
        JsonObject target = toJson(toRequest(tender));

        JsonValue result;
        try {
            JsonValue document = parse(body);
            if (type == PatchType.JSON_PATCH) {
                if (document.getValueType() != JsonValue.ValueType.ARRAY) {
                    throw new BadRequestException("JSON Patch (RFC 6902) має бути масивом операцій");
                }
                result = Json.createPatch(document.asJsonArray()).apply(target);
            } else {
                result = Json.createMergePatch(document).apply(target);
            }
        } catch (JsonException | IllegalArgumentException e) {
            throw new BadRequestException("Некоректний patch: " + e.getMessage());
        }
        if (result.getValueType() != JsonValue.ValueType.OBJECT) {
            throw new BadRequestException("Результат patch має бути JSON-об'єктом");
        }

        TenderRequest patched;
        try {
            patched = strictMapper.readValue(result.toString(), TenderRequest.class);
        } catch (JsonProcessingException e) {
            throw new BadRequestException("Результат patch не відповідає моделі TenderRequest: " + e.getOriginalMessage());
        }

        Set<ConstraintViolation<TenderRequest>> violations = validator.validate(patched);
        if (!violations.isEmpty()) {
            throw new ValidationFailedException(violations.stream()
                    .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                    .sorted()
                    .collect(Collectors.joining("; ")));
        }
        return apply(tender, patched);
    }


    private Tender apply(Tender tender, TenderRequest r) {
        if (!r.deadline().equals(tender.getDeadline())) {
            requireDeadlineNotInPast(r.deadline());
        }
        tender.setTitle(r.title().trim());
        tender.setDescription(blankToNull(r.description()));
        tender.setOwnerName(r.ownerName().trim());
        tender.setBudget(r.budget());
        tender.setDeadline(r.deadline());
        return tenderRepository.save(tender);
    }

    private void requireDeadlineNotInPast(LocalDate deadline) {
        if (deadline.isBefore(LocalDate.now(clock))) {
            throw new ValidationFailedException("deadline: дедлайн не може бути в минулому");
        }
    }

    private TenderRequest toRequest(Tender t) {
        return new TenderRequest(t.getTitle(), t.getDescription(), t.getOwnerName(), t.getBudget(), t.getDeadline());
    }

    private JsonObject toJson(TenderRequest request) {
        try (JsonReader reader = Json.createReader(new StringReader(mapper.writeValueAsString(request)))) {
            return reader.readObject();
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Не вдалося серіалізувати тендер", e);
        }
    }

    private JsonValue parse(String body) {
        try (JsonReader reader = Json.createReader(new StringReader(body == null ? "" : body))) {
            return reader.readValue();
        } catch (JsonException e) {
            throw new BadRequestException("Тіло запиту не є коректним JSON");
        }
    }

    private String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
