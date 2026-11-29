package com.example.tender.web;

import com.example.tender.service.ProposalReference;
import com.example.tender.service.TenderService;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class BeanDemoController {

    private final ApplicationContext context;

    public BeanDemoController(ApplicationContext context) {
        this.context = context;
    }

    @GetMapping("/beans")
    public String beans(Model model) {
        // singleton: обидва виклики повертають один і той самий об'єкт
        TenderService s1 = context.getBean(TenderService.class);
        TenderService s2 = context.getBean(TenderService.class);
        // prototype: кожен виклик створює новий об'єкт
        ProposalReference p1 = context.getBean(ProposalReference.class);
        ProposalReference p2 = context.getBean(ProposalReference.class);

        model.addAttribute("singleton1", System.identityHashCode(s1));
        model.addAttribute("singleton2", System.identityHashCode(s2));
        model.addAttribute("singletonSame", s1 == s2);
        model.addAttribute("prototype1", p1.getCode() + " (hash " + System.identityHashCode(p1) + ")");
        model.addAttribute("prototype2", p2.getCode() + " (hash " + System.identityHashCode(p2) + ")");
        model.addAttribute("prototypeSame", p1 == p2);
        return "beans";
    }
}
