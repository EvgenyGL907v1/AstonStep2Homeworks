package evgenygl907v1.notification.controller;

import evgenygl907v1.notification.dto.EmailRequest;
import evgenygl907v1.notification.service.NotificationService;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/notify")
@Tag(name = "Notification API", description = "API для прямой отправки email")
public class NotificationController {
    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @Operation(summary = "Отправить email напрямую",
            description = "Отправляет письмо на указанный адрес без использования Kafka")
    @PostMapping
    public void sendEmail(@RequestBody EmailRequest request) {
        notificationService.sendEmail(request.getEmail(), "Прямое уведомление", request.getText());
    }
}