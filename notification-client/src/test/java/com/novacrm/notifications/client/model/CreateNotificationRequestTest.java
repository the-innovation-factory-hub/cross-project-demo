package com.novacrm.notifications.client.model;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class CreateNotificationRequestTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void shouldSerializeWithPriority() throws Exception {
        var request = new CreateNotificationRequest(
                UUID.fromString("550e8400-e29b-41d4-a716-446655440001"),
                NotificationType.NEW_LEAD,
                "New lead",
                "You have a new lead",
                Priority.HIGH
        );

        String json = objectMapper.writeValueAsString(request);

        assertTrue(json.contains("\"priority\":\"HIGH\""));
    }

    @Test
    void shouldOmitPriorityWhenNull() throws Exception {
        var request = new CreateNotificationRequest(
                UUID.fromString("550e8400-e29b-41d4-a716-446655440001"),
                NotificationType.NEW_LEAD,
                "New lead",
                "You have a new lead",
                null
        );

        String json = objectMapper.writeValueAsString(request);

        assertFalse(json.contains("priority"));
    }
}
