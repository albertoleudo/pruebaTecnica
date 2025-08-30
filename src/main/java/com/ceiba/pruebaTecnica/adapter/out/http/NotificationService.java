package com.ceiba.pruebaTecnica.adapter.out.http;

import com.ceiba.pruebaTecnica.application.port.out.NotificationServiceIn;
import com.ceiba.pruebaTecnica.domain.model.Account;
import com.ceiba.pruebaTecnica.domain.model.Fund;
import com.ceiba.pruebaTecnica.domain.model.TransactionRecord;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
public class NotificationService implements NotificationServiceIn {
    private static final  Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final JavaMailSender mailSender;
    private final String twilioSid;
    private final String twilioToken;
    private final String twilioPhone;

    public NotificationService(JavaMailSender mailSender, @Value("${twilio.account.sid}") String twilioSid, @Value("${twilio.auth.token}") String twilioToken, @Value("${twilio.phone.number}") String twilioPhone) {
        this.mailSender = mailSender;
        this.twilioSid = twilioSid;
        this.twilioToken = twilioToken;
        this.twilioPhone = twilioPhone;
    }

    public void sendNotification(Account account, Fund fund, TransactionRecord tx) {
        String msg;
        String message = "Suscrito a " + fund.getName();

        if ("EMAIL".equalsIgnoreCase(tx.getNotificationMethod())) {
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setTo(account.getEmail());
            mail.setSubject("Notification BTG");
            mail.setText(message);
            mailSender.send(mail);
            msg = String.format("[NOTIF-EMAIL] To: %s => Transaction %s for fond %s", account.getName(), tx.getId(), fund.getName());
            log.info(msg);
        } else {
            Twilio.init(twilioSid, twilioToken);
            Message.creator(new PhoneNumber(account.getPhone()), new PhoneNumber(twilioPhone), message).create();
            msg = String.format("[NOTIF-SMS] To: %s => Transaction %s for fond %s", account.getName(), tx.getId(), fund.getName());
            log.info(msg);
        }
    }
}
