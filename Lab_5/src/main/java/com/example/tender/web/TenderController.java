package com.example.tender.web;

import com.example.tender.model.Tender;
import com.example.tender.service.ProposalService;
import com.example.tender.service.TenderService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.NoSuchElementException;

@Controller
public class TenderController {

    private final TenderService tenderService;
    private final ProposalService proposalService;

    public TenderController(TenderService tenderService, ProposalService proposalService) {
        this.tenderService = tenderService;
        this.proposalService = proposalService;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/tenders";
    }

    @GetMapping("/tenders")
    public String list(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("tenders", tenderService.search(q));
        model.addAttribute("q", q);
        return "tenders";
    }

    @GetMapping("/tenders/new")
    public String newTenderForm() {
        return "tender-form";
    }

    @PostMapping("/tenders")
    public String createTender(@RequestParam String title,
                               @RequestParam(required = false) String description,
                               @RequestParam String ownerName,
                               @RequestParam BigDecimal budget,
                               @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate deadline,
                               RedirectAttributes redirect) {
        try {
            Tender created = tenderService.createTender(title, description, ownerName, budget, deadline);
            redirect.addAttribute("owner", created.getOwnerName());
            redirect.addFlashAttribute("success",
                    "Тендер створено як чернетку. Запустіть його, щоб користувачі могли подавати пропозиції");
            return "redirect:/owner/tenders/" + created.getId();
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/tenders/new";
        }
    }

    @GetMapping("/tenders/{id}")
    public String details(@PathVariable Long id, Model model) {
        Tender tender = tenderService.getById(id);
        model.addAttribute("tender", tender);
        model.addAttribute("active", tenderService.isActive(tender));
        return "tender-details";
    }

    @GetMapping("/t/{token}")
    public String byLink(@PathVariable String token) {
        Tender tender = tenderService.getByShareToken(token);
        return "redirect:/tenders/" + tender.getId();
    }

    @PostMapping("/tenders/{id}/proposals")
    public String createProposal(@PathVariable Long id,
                                 @RequestParam String bidderName,
                                 @RequestParam BigDecimal amount,
                                 @RequestParam(required = false) String message,
                                 RedirectAttributes redirect) {
        try {
            proposalService.createProposal(id, bidderName, amount, message);
            redirect.addFlashAttribute("success", "Пропозицію подано");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/tenders/" + id;
    }

    @ExceptionHandler(NoSuchElementException.class)
    public String notFound(NoSuchElementException e, RedirectAttributes redirect) {
        redirect.addFlashAttribute("error", e.getMessage());
        return "redirect:/tenders";
    }
}
