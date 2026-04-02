package com.novacrm.notifications.api.infrastructure.adapter.in.rest;

import com.novacrm.notifications.api.domain.model.NotificationType;
import com.novacrm.notifications.api.domain.model.Priority;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class NotificationControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private static final UUID USER_ID = UUID.randomUUID();

    @Test
    void createNotification_withHighPriority_returnsPriorityInResponse() throws Exception {
        mockMvc.perform(post("/api/v1/notifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "userId": "%s",
                                    "type": "SYSTEM",
                                    "title": "Test",
                                    "message": "Test message",
                                    "content": "Test content",
                                    "priority": "HIGH"
                                }
                                """.formatted(USER_ID)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.priority").value("HIGH"));
    }

    @Test
    void createNotification_withoutPriority_defaultsToLow() throws Exception {
        mockMvc.perform(post("/api/v1/notifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "userId": "%s",
                                    "type": "SYSTEM",
                                    "title": "Test",
                                    "message": "Test message",
                                    "content": "Test content"
                                }
                                """.formatted(USER_ID)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.priority").value("LOW"));
    }

    @Test
    void createNotification_withNullPriority_defaultsToLow() throws Exception {
        mockMvc.perform(post("/api/v1/notifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "userId": "%s",
                                    "type": "SYSTEM",
                                    "title": "Test",
                                    "message": "Test message",
                                    "content": "Test content",
                                    "priority": null
                                }
                                """.formatted(USER_ID)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.priority").value("LOW"));
    }

    @Test
    void getNotifications_returnsPriorityField() throws Exception {
        // Create a notification first
        mockMvc.perform(post("/api/v1/notifications")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "userId": "%s",
                            "type": "SYSTEM",
                            "title": "Test",
                            "message": "Test message",
                            "content": "Test content",
                            "priority": "HIGH"
                        }
                        """.formatted(USER_ID)));

        // Verify GET returns priority
        mockMvc.perform(get("/api/v1/notifications")
                        .param("userId", USER_ID.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].priority").value("HIGH"));
    }

    @Test
    void createNotification_withContent_returnsContentInResponse() throws Exception {
        mockMvc.perform(post("/api/v1/notifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "userId": "%s",
                                    "type": "SYSTEM",
                                    "title": "Test",
                                    "message": "Test message",
                                    "content": "My notification content"
                                }
                                """.formatted(USER_ID)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.content").value("My notification content"));
    }

    @Test
    void createNotification_withoutContent_returns400() throws Exception {
        mockMvc.perform(post("/api/v1/notifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "userId": "%s",
                                    "type": "SYSTEM",
                                    "title": "Test",
                                    "message": "Test message"
                                }
                                """.formatted(USER_ID)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createNotification_withContentTooLong_returns400() throws Exception {
        var longContent = "a".repeat(256);
        mockMvc.perform(post("/api/v1/notifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "userId": "%s",
                                    "type": "SYSTEM",
                                    "title": "Test",
                                    "message": "Test message",
                                    "content": "%s"
                                }
                                """.formatted(USER_ID, longContent)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getNotifications_returnsContentField() throws Exception {
        var contentUserId = UUID.randomUUID();
        mockMvc.perform(post("/api/v1/notifications")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "userId": "%s",
                            "type": "SYSTEM",
                            "title": "Test",
                            "message": "Test message",
                            "content": "Content for GET test"
                        }
                        """.formatted(contentUserId)));

        mockMvc.perform(get("/api/v1/notifications")
                        .param("userId", contentUserId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].content").value("Content for GET test"));
    }

    @Test
    void markAsRead_returnsContentField() throws Exception {
        var readUserId = UUID.randomUUID();
        var result = mockMvc.perform(post("/api/v1/notifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "userId": "%s",
                                    "type": "SYSTEM",
                                    "title": "Test",
                                    "message": "Test message",
                                    "content": "Content for read test"
                                }
                                """.formatted(readUserId)))
                .andExpect(status().isCreated())
                .andReturn();

        var responseBody = result.getResponse().getContentAsString();
        var id = new com.fasterxml.jackson.databind.ObjectMapper().readTree(responseBody).get("id").asText();

        mockMvc.perform(put("/api/v1/notifications/{id}/read", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").value("Content for read test"))
                .andExpect(jsonPath("$.read").value(true));
    }
}
