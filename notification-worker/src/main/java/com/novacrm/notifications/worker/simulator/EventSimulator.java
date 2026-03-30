package com.novacrm.notifications.worker.simulator;

import com.novacrm.notifications.worker.event.CrmEvent;
import com.novacrm.notifications.worker.event.DealStageChanged;
import com.novacrm.notifications.worker.event.LeadAssigned;
import com.novacrm.notifications.worker.handler.NotificationHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Component
public class EventSimulator implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(EventSimulator.class);

    private final NotificationHandler notificationHandler;

    private static final UUID DEMO_USER_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    public EventSimulator(NotificationHandler notificationHandler) {
        this.notificationHandler = notificationHandler;
    }

    @Override
    public void run(String... args) {
        log.info("Starting event simulation for demo user {}", DEMO_USER_ID);

        List<CrmEvent> events = List.of(
                new LeadAssigned(UUID.randomUUID(), DEMO_USER_ID, "Acme Corp", "website"),
                new LeadAssigned(UUID.randomUUID(), DEMO_USER_ID, "GlobalTech Inc", "referral"),
                new DealStageChanged(UUID.randomUUID(), DEMO_USER_ID, "Project Alpha", "Qualification", "Proposal", new BigDecimal("50000")),
                new DealStageChanged(UUID.randomUUID(), DEMO_USER_ID, "Project Beta", "Proposal", "Negotiation", new BigDecimal("120000"))
        );

        for (var event : events) {
            log.info("Simulating event: {} for user {}", event.getClass().getSimpleName(), event.userId());
            notificationHandler.handle(event);
        }

        log.info("Event simulation completed — {} events processed", events.size());
    }
}
