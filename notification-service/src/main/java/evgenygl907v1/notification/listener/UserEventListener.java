package evgenygl907v1.notification.listener;

import evgenygl907v1.notification.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class UserEventListener {
    private static final Logger log = LoggerFactory.getLogger(UserEventListener.class);
    private final NotificationService notificationService;

    public UserEventListener(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @KafkaListener(topics = "user-events", groupId = "notification-group")
    public void handleUserEvent(String message) {
        log.info("Получено сообщение из Kafka: {}", message);

        String operation = extractValue(message, "operation");
        String email = extractValue(message, "email");

        if (operation == null || email == null) {
            log.warn("Некорректное сообщение: {}", message);
            return;
        }

        String text;
        if ("CREATE".equals(operation)) {
            text = "Здравствуйте! Ваш аккаунт на сайте ваш сайт был успешно создан.";
        } else if ("DELETE".equals(operation)) {
            text = "Здравствуйте! Ваш аккаунт был удалён.";
        } else {
            log.warn("Неизвестная операция: {}", operation);
            return;
        }

        notificationService.sendEmail(email, "Уведомление", text);
    }

    private String extractValue(String json, String key) {
        String pattern = "\"" + key + "\":\"";
        int start = json.indexOf(pattern);
        if (start == -1) return null;
        start += pattern.length();
        int end = json.indexOf("\"", start);
        if (end == -1) return null;
        return json.substring(start, end);
    }
}