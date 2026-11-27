package com.proyashedu.identity.application.event;
import org.springframework.context.ApplicationEventPublisher;
import com.proyashedu.identity.application.event.EmailVerificationRequestedEvent;


public record EmailVerificationRequestedEvent(
        String recipientEmail,
        String fullName,
        String rawToken
) {

}