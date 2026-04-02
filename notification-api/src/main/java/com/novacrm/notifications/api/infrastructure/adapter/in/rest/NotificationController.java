package com.novacrm.notifications.api.infrastructure.adapter.in.rest;

import com.novacrm.notifications.api.domain.model.Notification;
import com.novacrm.notifications.api.domain.service.NotificationService;
import com.novacrm.notifications.api.infrastructure.adapter.in.rest.dto.CreateNotificationRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public List<Notification> getNotifications(@RequestParam UUID userId) {
        return notificationService.getByUserId(userId);
    }

    @PostMapping
    public ResponseEntity<Notification> createNotification(@RequestBody CreateNotificationRequest request) {
        var notification = notificationService.create(
                request.userId(), request.type(), request.title(), request.message(), request.content(), request.priority());
        return ResponseEntity.status(HttpStatus.CREATED).body(notification);
    }

    @PutMapping("/{id}/read")
    public Notification markAsRead(@PathVariable UUID id) {
        return notificationService.markAsRead(id);
    }

    @ExceptionHandler(NotificationService.NotificationNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleNotFound(NotificationService.NotificationNotFoundException ex) {
        var problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Not Found");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(problem);
    }

    @ExceptionHandler(NotificationService.NotificationTypeDisabledException.class)
    public ResponseEntity<ProblemDetail> handleTypeDisabled(NotificationService.NotificationTypeDisabledException ex) {
        var problem = ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage());
        problem.setTitle("Notification Type Disabled");
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(problem);
    }

    @ExceptionHandler(NotificationService.InvalidContentException.class)
    public ResponseEntity<ProblemDetail> handleInvalidContent(NotificationService.InvalidContentException ex) {
        var problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problem.setTitle("Invalid Content");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(problem);
    }
}
