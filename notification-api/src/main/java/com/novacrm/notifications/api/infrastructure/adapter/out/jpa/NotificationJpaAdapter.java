package com.novacrm.notifications.api.infrastructure.adapter.out.jpa;

import com.novacrm.notifications.api.domain.model.Notification;
import com.novacrm.notifications.api.domain.port.NotificationRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class NotificationJpaAdapter implements NotificationRepository {

    private final NotificationJpaRepository jpaRepository;

    public NotificationJpaAdapter(NotificationJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Notification save(Notification notification) {
        return jpaRepository.save(notification);
    }

    @Override
    public List<Notification> findByUserId(UUID userId) {
        return jpaRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Override
    public Optional<Notification> findById(UUID id) {
        return jpaRepository.findById(id);
    }
}
