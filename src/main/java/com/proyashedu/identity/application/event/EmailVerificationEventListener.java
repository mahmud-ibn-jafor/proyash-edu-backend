package com.proyashedu.identity.application.event;

import com.proyashedu.identity.application.service.EmailService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class EmailVerificationEventListener {

    private final EmailService emailService;

    public EmailVerificationEventListener(EmailService emailService) {
        this.emailService = emailService;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleEmailVerificationRequested(
            EmailVerificationRequestedEvent event
    ) {
        emailService.sendVerificationEmail(
                event.recipientEmail(),
                event.fullName(),
                event.rawToken()
        );
    }
}