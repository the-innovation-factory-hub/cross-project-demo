package com.novacrm.notifications.worker.config;

import com.novacrm.notifications.client.NotificationClient;
import com.novacrm.notifications.client.NotificationClientConfig;
import com.novacrm.notifications.client.NotificationPreferencesClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class WorkerConfig {

    @Value("${novacrm.notification-api.base-url}")
    private String baseUrl;

    @Bean
    public NotificationClientConfig notificationClientConfig() {
        return new NotificationClientConfig(baseUrl);
    }

    @Bean
    public NotificationClient notificationClient(NotificationClientConfig config) {
        return new NotificationClient(config);
    }

    @Bean
    public NotificationPreferencesClient notificationPreferencesClient(NotificationClientConfig config) {
        return new NotificationPreferencesClient(config);
    }
}
