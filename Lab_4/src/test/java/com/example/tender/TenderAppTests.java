package com.example.tender;

import com.example.tender.model.Proposal;
import com.example.tender.model.Tender;
import com.example.tender.service.ProposalReference;
import com.example.tender.service.ProposalService;
import com.example.tender.service.TenderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class TenderAppTests {

    @Autowired TenderService tenderService;
    @Autowired ProposalService proposalService;
    @Autowired ApplicationContext context;

    private Tender draft(String title) {
        return tenderService.createTender(title, "опис", "Art", new BigDecimal("100"), LocalDate.now().plusDays(5));
    }

    @Test
    void expiredTenderIsNotActive() {
        assertTrue(tenderService.getActiveTenders().stream()
                .noneMatch(t -> t.getTitle().contains("завершений")));
    }

    @Test
    void searchFindsTenderByKeyword() {
        assertEquals(1, tenderService.search("ноутбуків").size());
        assertTrue(tenderService.search("неіснуюче слово").isEmpty());
    }

    @Test
    void creatorBecomesOwnerAndTenderIsDraft() {
        Tender t = draft("Чернетка");
        assertEquals("Art", t.getOwnerName());
        assertFalse(tenderService.isActive(t));
        assertTrue(tenderService.search("Чернетка").isEmpty());
    }

    @Test
    void startMakesTenderActiveAndStopHidesIt() {
        Tender t = draft("Запуск і зупинка");
        tenderService.startTender(t.getId(), "Art");
        assertTrue(tenderService.isActive(t));
        assertEquals(1, tenderService.search("Запуск і зупинка").size());

        tenderService.stopTender(t.getId(), "Art");
        assertFalse(tenderService.isActive(t));
        assertTrue(tenderService.search("Запуск і зупинка").isEmpty());
    }

    @Test
    void onlyOwnerCanManageTender() {
        Tender t = draft("Чужий тендер");
        assertThrows(IllegalArgumentException.class, () -> tenderService.startTender(t.getId(), "Bob"));
        assertThrows(IllegalArgumentException.class, () -> tenderService.deleteTender(t.getId(), "Bob"));
        assertThrows(IllegalArgumentException.class, () -> proposalService.getProposalsForOwner(t.getId(), "Bob"));
    }

    @Test
    void ownerCannotBidOnOwnTender() {
        Tender t = draft("Власний тендер");
        tenderService.startTender(t.getId(), "Art");
        assertThrows(IllegalArgumentException.class,
                () -> proposalService.createProposal(t.getId(), "Art", new BigDecimal("50"), ""));
    }

    @Test
    void cannotBidOnDraftTender() {
        Tender t = draft("Незапущений");
        assertThrows(IllegalArgumentException.class,
                () -> proposalService.createProposal(t.getId(), "Bob", new BigDecimal("50"), ""));
    }

    @Test
    void proposalGetsReferenceCodeAndOwnerSeesIt() {
        Tender t = draft("З пропозицією");
        tenderService.startTender(t.getId(), "Art");
        Proposal p = proposalService.createProposal(t.getId(), "Bob", new BigDecimal("50"), "ok");
        assertTrue(p.getReferenceCode().startsWith("PRP-"));
        assertEquals(1, proposalService.getProposalsForOwner(t.getId(), "Art").size());
    }

    @Test
    void shareUrlLeadsToTender() {
        Tender t = draft("З посиланням");
        String url = tenderService.generateShareUrl(t.getId(), "Art");
        assertTrue(url.contains("/t/"));
        String token = url.substring(url.lastIndexOf('/') + 1);
        assertEquals(t.getId(), tenderService.getByShareToken(token).getId());
        assertEquals(url, tenderService.generateShareUrl(t.getId(), "Art")); // токен не змінюється
    }

    @Test
    void deleteRemovesTenderAndItsProposals() {
        Tender t = draft("На видалення");
        tenderService.startTender(t.getId(), "Art");
        proposalService.createProposal(t.getId(), "Bob", new BigDecimal("50"), "ok");
        tenderService.deleteTender(t.getId(), "Art");
        assertThrows(NoSuchElementException.class, () -> tenderService.getById(t.getId()));
    }

    @Test
    void singletonIsSameAndPrototypeIsNew() {
        assertSame(context.getBean(TenderService.class), context.getBean(TenderService.class));
        assertNotSame(context.getBean(ProposalReference.class), context.getBean(ProposalReference.class));
    }
}
