package evgenygl907v1.notification.controller;

import evgenygl907v1.notification.dto.EmailRequest;
import evgenygl907v1.notification.service.NotificationService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notify")
public class NotificationController {
    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping
    public void sendEmail(@RequestBody EmailRequest request) {
        notificationService.sendEmail(request.getEmail(), "Прямое уведомление", request.getText());
    }
}