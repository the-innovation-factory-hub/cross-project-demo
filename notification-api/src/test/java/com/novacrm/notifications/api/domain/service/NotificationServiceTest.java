package com.novacrm.notifications.api.domain.service;

import com.novacrm.notifications.api.domain.model.Notification;
import com.novacrm.notifications.api.domain.model.NotificationType;
import com.novacrm.notifications.api.domain.model.Priority;
import com.novacrm.notifications.api.domain.port.NotificationRepository;
import com.novacrm.notifications.api.domain.port.PreferencesRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class NotificationServiceTest {

    private NotificationRepository notificationRepository;
    private PreferencesRepository preferencesRepository;
    private NotificationService service;

    @BeforeEach
    void setUp() {
        notificationRepository = mock(NotificationRepository.class);
        preferencesRepository = mock(PreferencesRepository.class);
        service = new NotificationService(notificationRepository, preferencesRepository);

        when(preferencesRepository.findByUserId(any())).thenReturn(Optional.empty());
        when(notificationRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void create_withNullPriority_defaultsToLow() {
        var result = service.create(UUID.randomUUID(), NotificationType.SYSTEM, "Title", "Message", "Some content", null);

        assertThat(result.getPriority()).isEqualTo(Priority.LOW);
    }

    @Test
    void create_withHighPriority_usesHigh() {
        var result = service.create(UUID.randomUUID(), NotificationType.SYSTEM, "Title", "Message", "Some content", Priority.HIGH);

        assertThat(result.getPriority()).isEqualTo(Priority.HIGH);
    }

    @Test
    void create_withLowPriority_usesLow() {
        var result = service.create(UUID.randomUUID(), NotificationType.SYSTEM, "Title", "Message", "Some content", Priority.LOW);

        assertThat(result.getPriority()).isEqualTo(Priority.LOW);
    }

    @Test
    void create_withValidContent_setsContentOnNotification() {
        var result = service.create(UUID.randomUUID(), NotificationType.SYSTEM, "Title", "Message", "Valid content", Priority.LOW);

        assertThat(result.getContent()).isEqualTo("Valid content");
    }

    @Test
    void create_withNullContent_throwsInvalidContentException() {
        assertThatThrownBy(() -> service.create(UUID.randomUUID(), NotificationType.SYSTEM, "Title", "Message", null, Priority.LOW))
                .isInstanceOf(NotificationService.InvalidContentException.class)
                .hasMessage("Content must not be blank");
    }

    @Test
    void create_withBlankContent_throwsInvalidContentException() {
        assertThatThrownBy(() -> service.create(UUID.randomUUID(), NotificationType.SYSTEM, "Title", "Message", "   ", Priority.LOW))
                .isInstanceOf(NotificationService.InvalidContentException.class)
                .hasMessage("Content must not be blank");
    }

    @Test
    void create_withContentExceeding255Chars_throwsInvalidContentException() {
        var longContent = "a".repeat(256);
        assertThatThrownBy(() -> service.create(UUID.randomUUID(), NotificationType.SYSTEM, "Title", "Message", longContent, Priority.LOW))
                .isInstanceOf(NotificationService.InvalidContentException.class)
                .hasMessage("Content must not exceed 255 characters");
    }

    @Test
    void create_withContentExactly255Chars_succeeds() {
        var content255 = "a".repeat(255);
        var result = service.create(UUID.randomUUID(), NotificationType.SYSTEM, "Title", "Message", content255, Priority.LOW);

        assertThat(result.getContent()).isEqualTo(content255);
    }
}
