package com.example.tender.config;

import com.example.tender.service.ProposalReference;
import com.example.tender.service.TenderSearchEngine;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

import java.time.Clock;
import java.time.LocalDateTime;

@Configuration
public class AppConfig {

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    public TenderSearchEngine tenderSearchEngine() {
        return new TenderSearchEngine();
    }

    @Bean
    @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
    public ProposalReference proposalReference(Clock clock) {
        return new ProposalReference(LocalDateTime.now(clock));
    }
}
