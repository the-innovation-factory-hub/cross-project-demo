package com.novacrm.notifications.worker.event;

import java.util.UUID;

public record LeadAssigned(
        UUID leadId,
        UUID userId,
        String leadName,
        String source
) implements CrmEvent {}
