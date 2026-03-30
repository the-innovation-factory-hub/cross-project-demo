package com.novacrm.notifications.client;

import java.util.Objects;

public record NotificationClientConfig(String baseUrl) {

    public NotificationClientConfig {
        Objects.requireNonNull(baseUrl, "baseUrl must not be null");
        if (baseUrl.endsWith("/")) {
            baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        }
    }
}
