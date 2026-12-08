package com.example.tender.web;

import com.example.tender.model.Tender;
import com.example.tender.service.ProposalService;
import com.example.tender.service.TenderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.NoSuchElementException;

@Controller
@RequestMapping("/owner")
public class OwnerController {

    private final TenderService tenderService;
    private final ProposalService proposalService;

    public OwnerController(TenderService tenderService, ProposalService proposalService) {
        this.tenderService = tenderService;
        this.proposalService = proposalService;
    }

    @GetMapping
    public String cabinet(@RequestParam(required = false) String owner, Model model) {
        model.addAttribute("owner", owner);
        if (owner != null && !owner.isBlank()) {
            model.addAttribute("tenders", tenderService.getTendersByOwner(owner));
        }
        return "owner";
    }

    @GetMapping("/tenders/{id}")
    public String manage(@PathVariable Long id,
                         @RequestParam(required = false) String owner,
                         Model model,
                         RedirectAttributes redirect) {
        try {
            Tender tender = tenderService.requireOwner(id, owner);
            model.addAttribute("tender", tender);
            model.addAttribute("owner", owner);
            model.addAttribute("active", tenderService.isActive(tender));
            model.addAttribute("proposals", proposalService.getProposalsForOwner(id, owner));
            model.addAttribute("shareUrl", tenderService.getShareUrl(tender));
            return "owner-tender";
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/owner";
        }
    }

    @PostMapping("/tenders/{id}/start")
    public String start(@PathVariable Long id, @RequestParam String owner, RedirectAttributes redirect) {
        return perform(id, owner, redirect, () -> tenderService.startTender(id, owner), "Тендер запущено");
    }

    @PostMapping("/tenders/{id}/stop")
    public String stop(@PathVariable Long id, @RequestParam String owner, RedirectAttributes redirect) {
        return perform(id, owner, redirect, () -> tenderService.stopTender(id, owner), "Тендер зупинено");
    }

    @PostMapping("/tenders/{id}/link")
    public String link(@PathVariable Long id, @RequestParam String owner, RedirectAttributes redirect) {
        return perform(id, owner, redirect, () -> tenderService.generateShareUrl(id, owner), "Посилання згенеровано");
    }

    @PostMapping("/tenders/{id}/delete")
    public String delete(@PathVariable Long id, @RequestParam String owner, RedirectAttributes redirect) {
        redirect.addAttribute("owner", owner);
        try {
            tenderService.deleteTender(id, owner);
            redirect.addFlashAttribute("success", "Тендер видалено");
            return "redirect:/owner";
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/owner/tenders/" + id;
        }
    }

    private String perform(Long id, String owner, RedirectAttributes redirect, Runnable action, String okMessage) {
        try {
            action.run();
            redirect.addFlashAttribute("success", okMessage);
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        redirect.addAttribute("owner", owner);
        return "redirect:/owner/tenders/" + id;
    }

    @ExceptionHandler(NoSuchElementException.class)
    public String notFound(NoSuchElementException e, RedirectAttributes redirect) {
        redirect.addFlashAttribute("error", e.getMessage());
        return "redirect:/owner";
    }
}
