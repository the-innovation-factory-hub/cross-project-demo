package com.novacrm.notifications.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.novacrm.notifications.client.model.NotificationPreferences;
import com.novacrm.notifications.client.model.UpdatePreferencesRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;

public class NotificationPreferencesClient {

    private static final Logger log = LoggerFactory.getLogger(NotificationPreferencesClient.class);

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final String baseUrl;

    public NotificationPreferencesClient(NotificationClientConfig config) {
        this.baseUrl = config.baseUrl();
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    public NotificationPreferences getPreferences(UUID userId) {
        var uri = URI.create(baseUrl + "/api/v1/users/" + userId + "/preferences");
        var request = HttpRequest.newBuilder(uri).GET().build();

        log.debug("GET {}", uri);
        var body = send(request);
        try {
            return objectMapper.readValue(body, NotificationPreferences.class);
        } catch (IOException e) {
            throw new NotificationClient.NotificationClientException("Failed to deserialize preferences", e);
        }
    }

    public NotificationPreferences updatePreferences(UUID userId, UpdatePreferencesRequest updateRequest) {
        var uri = URI.create(baseUrl + "/api/v1/users/" + userId + "/preferences");
        try {
            var json = objectMapper.writeValueAsString(updateRequest);
            var request = HttpRequest.newBuilder(uri)
                    .header("Content-Type", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            log.debug("PUT {} with body {}", uri, json);
            var body = send(request);
            return objectMapper.readValue(body, NotificationPreferences.class);
        } catch (IOException e) {
            throw new NotificationClient.NotificationClientException("Failed to update preferences", e);
        }
    }

    private String send(HttpRequest request) {
        try {
            var response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 400) {
                throw new NotificationClient.NotificationClientException(
                        "HTTP " + response.statusCode() + " from " + request.uri() + ": " + response.body());
            }
            return response.body();
        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            throw new NotificationClient.NotificationClientException("Request to " + request.uri() + " failed", e);
        }
    }
}
