package evgenygl907v1.notification.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private JavaMailSender mailSender;

    @InjectMocks
    private NotificationService notificationService;

    @Test
    void shouldSendEmailOnCreateEvent() {
        notificationService.handleUserEvent("{\"operation\":\"CREATE\",\"email\":\"test@test.com\"}");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender, times(1)).send(captor.capture());

        SimpleMailMessage sentMessage = captor.getValue();
        assertEquals("test@test.com", sentMessage.getTo()[0]);
        assertTrue(sentMessage.getText().contains("успешно создан"));
    }

    @Test
    void shouldSendEmailOnDeleteEvent() {
        notificationService.handleUserEvent("{\"operation\":\"DELETE\",\"email\":\"test@test.com\"}");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender, times(1)).send(captor.capture());

        SimpleMailMessage sentMessage = captor.getValue();
        assertEquals("test@test.com", sentMessage.getTo()[0]);
        assertTrue(sentMessage.getText().contains("удалён"));
    }

    @Test
    void shouldNotSendEmailForUnknownOperation() {
        notificationService.handleUserEvent("{\"operation\":\"UPDATE\",\"email\":\"test@test.com\"}");

        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }
}