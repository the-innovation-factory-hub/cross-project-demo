package com.novacrm.notifications.api.infrastructure.config;

import com.novacrm.notifications.api.domain.port.NotificationRepository;
import com.novacrm.notifications.api.domain.port.PreferencesRepository;
import com.novacrm.notifications.api.domain.service.NotificationService;
import com.novacrm.notifications.api.domain.service.PreferencesService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfig {

    @Bean
    public NotificationService notificationService(NotificationRepository notificationRepository,
                                                    PreferencesRepository preferencesRepository) {
        return new NotificationService(notificationRepository, preferencesRepository);
    }

    @Bean
    public PreferencesService preferencesService(PreferencesRepository preferencesRepository) {
        return new PreferencesService(preferencesRepository);
    }
}
