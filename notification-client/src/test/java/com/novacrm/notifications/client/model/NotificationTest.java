package com.novacrm.notifications.client.model;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NotificationTest {

    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    @Test
    void shouldDeserializeWithPriority() throws Exception {
        String json = """
                {
                    "id": "550e8400-e29b-41d4-a716-446655440000",
                    "userId": "550e8400-e29b-41d4-a716-446655440001",
                    "type": "NEW_LEAD",
                    "title": "New lead",
                    "message": "You have a new lead",
                    "read": false,
                    "createdAt": "2026-03-30T10:00:00Z",
                    "priority": "HIGH"
                }
                """;

        Notification notification = objectMapper.readValue(json, Notification.class);

        assertEquals(Priority.HIGH, notification.priority());
        assertEquals("New lead", notification.title());
    }

    @Test
    void shouldDeserializeWithoutPriorityField() throws Exception {
        String json = """
                {
                    "id": "550e8400-e29b-41d4-a716-446655440000",
                    "userId": "550e8400-e29b-41d4-a716-446655440001",
                    "type": "NEW_LEAD",
                    "title": "New lead",
                    "message": "You have a new lead",
                    "read": false,
                    "createdAt": "2026-03-30T10:00:00Z"
                }
                """;

        Notification notification = objectMapper.readValue(json, Notification.class);

        assertNull(notification.priority());
        assertEquals("New lead", notification.title());
    }
}
