package com.novacrm.notifications.client;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.novacrm.notifications.client.model.CreateNotificationRequest;
import com.novacrm.notifications.client.model.Notification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.UUID;

public class NotificationClient {

    private static final Logger log = LoggerFactory.getLogger(NotificationClient.class);

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final String baseUrl;

    public NotificationClient(NotificationClientConfig config) {
        this.baseUrl = config.baseUrl();
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    public List<Notification> getNotifications(UUID userId) {
        var uri = URI.create(baseUrl + "/api/v1/notifications?userId=" + userId);
        var request = HttpRequest.newBuilder(uri).GET().build();

        log.debug("GET {}", uri);
        var body = send(request);
        try {
            return objectMapper.readValue(body, new TypeReference<>() {});
        } catch (IOException e) {
            throw new NotificationClientException("Failed to deserialize notifications", e);
        }
    }

    public Notification createNotification(CreateNotificationRequest createRequest) {
        var uri = URI.create(baseUrl + "/api/v1/notifications");
        try {
            var json = objectMapper.writeValueAsString(createRequest);
            var request = HttpRequest.newBuilder(uri)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            log.debug("POST {} with body {}", uri, json);
            var body = send(request);
            return objectMapper.readValue(body, Notification.class);
        } catch (IOException e) {
            throw new NotificationClientException("Failed to create notification", e);
        }
    }

    public Notification markAsRead(UUID notificationId) {
        var uri = URI.create(baseUrl + "/api/v1/notifications/" + notificationId + "/read");
        var request = HttpRequest.newBuilder(uri)
                .PUT(HttpRequest.BodyPublishers.noBody())
                .build();

        log.debug("PUT {}", uri);
        var body = send(request);
        try {
            return objectMapper.readValue(body, Notification.class);
        } catch (IOException e) {
            throw new NotificationClientException("Failed to deserialize notification", e);
        }
    }

    private String send(HttpRequest request) {
        try {
            var response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 400) {
                throw new NotificationClientException(
                        "HTTP " + response.statusCode() + " from " + request.uri() + ": " + response.body());
            }
            return response.body();
        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            throw new NotificationClientException("Request to " + request.uri() + " failed", e);
        }
    }

    public static class NotificationClientException extends RuntimeException {
        public NotificationClientException(String message) { super(message); }
        public NotificationClientException(String message, Throwable cause) { super(message, cause); }
    }
}
