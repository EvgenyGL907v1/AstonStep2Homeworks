package evgenygl907v1.notification.listener;

import evgenygl907v1.notification.service.NotificationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserEventListenerTest {

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private UserEventListener userEventListener;

    @Test
    void shouldCallNotificationServiceOnCreateEvent() {
        userEventListener.handleUserEvent("{\"operation\":\"CREATE\",\"email\":\"test@test.com\"}");

        verify(notificationService).sendEmail(eq("test@test.com"), anyString(), contains("успешно создан"));
    }

    @Test
    void shouldCallNotificationServiceOnDeleteEvent() {
        userEventListener.handleUserEvent("{\"operation\":\"DELETE\",\"email\":\"test@test.com\"}");

        verify(notificationService).sendEmail(eq("test@test.com"), anyString(), contains("удалён"));
    }

    @Test
    void shouldNotSendEmailForUnknownOperation() {
        userEventListener.handleUserEvent("{\"operation\":\"UPDATE\",\"email\":\"test@test.com\"}");

        verify(notificationService, never()).sendEmail(anyString(), anyString(), anyString());
    }
}