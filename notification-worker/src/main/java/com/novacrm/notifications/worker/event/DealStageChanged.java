package com.novacrm.notifications.worker.event;

import java.math.BigDecimal;
import java.util.UUID;

public record DealStageChanged(
        UUID dealId,
        UUID userId,
        String dealName,
        String fromStage,
        String toStage,
        BigDecimal amount
) implements CrmEvent {}
