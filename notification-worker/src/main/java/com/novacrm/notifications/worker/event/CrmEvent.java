package com.novacrm.notifications.worker.event;

import java.util.UUID;

public sealed interface CrmEvent permits LeadAssigned, DealStageChanged {

    UUID userId();
}
