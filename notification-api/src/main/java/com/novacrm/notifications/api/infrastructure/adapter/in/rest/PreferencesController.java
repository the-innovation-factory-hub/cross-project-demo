package com.novacrm.notifications.api.infrastructure.adapter.in.rest;

import com.novacrm.notifications.api.domain.model.NotificationPreferences;
import com.novacrm.notifications.api.domain.service.PreferencesService;
import com.novacrm.notifications.api.infrastructure.adapter.in.rest.dto.UpdatePreferencesRequest;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users/{userId}/preferences")
public class PreferencesController {

    private final PreferencesService preferencesService;

    public PreferencesController(PreferencesService preferencesService) {
        this.preferencesService = preferencesService;
    }

    @GetMapping
    public NotificationPreferences getPreferences(@PathVariable UUID userId) {
        return preferencesService.getByUserId(userId);
    }

    @PutMapping
    public NotificationPreferences updatePreferences(@PathVariable UUID userId,
                                                      @RequestBody UpdatePreferencesRequest request) {
        return preferencesService.update(userId, request.disabledTypes());
    }
}
