package com.ceiba.pruebaTecnica.adapter.out.http;

import com.ceiba.pruebaTecnica.domain.model.Account;
import com.ceiba.pruebaTecnica.domain.model.Fund;
import com.ceiba.pruebaTecnica.domain.model.TransactionRecord;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.rest.api.v2010.account.MessageCreator;
import com.twilio.type.PhoneNumber;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    JavaMailSender mailSender;

    private final String twilioSid = "sid";
    private final String twilioToken = "token";
    private final String twilioPhone = "+123456789";

    @Test
    void sendNotification_shouldSendEmail_whenNotificationMethodIsEmail() {
        // Arrange
        NotificationService service = new NotificationService(mailSender, twilioSid, twilioToken, twilioPhone);

        Account account = new Account();
        account.setEmail("test@example.com");
        account.setName("Test User");

        Fund fund = new Fund();
        fund.setName("Fondo Email");

        TransactionRecord tx = new TransactionRecord();
        tx.setId("tx001");
        tx.setNotificationMethod("EMAIL");

        // Act
        service.sendNotification(account, fund, tx);

        // Assert
        verify(mailSender, times(1)).send(any(SimpleMailMessage.class));
    }

    @Test
    void sendNotification_shouldSendSms_whenNotificationMethodIsSms() {
        // Arrange
        NotificationService service = new NotificationService(mailSender, twilioSid, twilioToken, twilioPhone);

        Account account = new Account();
        account.setPhone("+987654321");
        account.setName("Test User");

        Fund fund = new Fund();
        fund.setName("Fondo SMS");

        TransactionRecord tx = new TransactionRecord();
        tx.setId("tx002");
        tx.setNotificationMethod("sms");

        try (MockedStatic<Message> messageStaticMock = mockStatic(Message.class)) {
            MessageCreator messageCreator = mock(MessageCreator.class);
            Message fakeMessage = mock(Message.class);
            messageStaticMock.when(() ->
                    Message.creator(any(PhoneNumber.class), any(PhoneNumber.class), anyString())
            ).thenReturn(messageCreator);
            when(messageCreator.create()).thenReturn(fakeMessage);

            // Act
            service.sendNotification(account, fund, tx);

            // Assert
            messageStaticMock.verify(() ->
                    Message.creator(
                            new PhoneNumber("+987654321"),
                            new PhoneNumber(twilioPhone),
                            "Suscrito a Fondo SMS"
                    ), times(1)
            );

            verify(messageCreator, times(1)).create();
        }
    }
}
