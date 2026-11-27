
package com.proyashedu.identity.application.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String senderEmail;

    @Value("${app.frontend.base-url}")
    private String frontendBaseUrl;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendVerificationEmail(
            String recipientEmail,
            String fullName,
            String rawToken
    ) {

        String verificationLink = frontendBaseUrl
                + "/verify-email?token=" + rawToken;

        String safeName = escapeHtml(fullName);

        String htmlContent = """
                <!DOCTYPE html>
                <html>
                <body style="margin:0;padding:30px;background-color:#f4f6f9;
                             font-family:Arial,sans-serif;">

                    <div style="max-width:600px;margin:auto;background:#ffffff;
                                padding:35px;border-radius:10px;">

                        <h1 style="color:#17365D;text-align:center;">
                            ProyashEdu
                        </h1>

                        <h2 style="color:#333333;">Verify your email address</h2>

                        <p>Hello %s,</p>

                        <p>
                            Thank you for registering with ProyashEdu.
                            Please verify your email address to activate
                            your account.
                        </p>

                        <div style="text-align:center;margin:35px 0;">
                            <a href="%s"
                               style="background-color:#17365D;color:#ffffff;
                                      padding:14px 28px;text-decoration:none;
                                      border-radius:6px;">
                                Verify Email
                            </a>
                        </div>

                        <p>
                            This verification link will expire in 24 hours.
                        </p>

                        <p>
                            If you did not create this account, you can
                            safely ignore this email.
                        </p>

                        <hr style="border:none;border-top:1px solid #eeeeee;">

                        <p style="font-size:12px;color:#888888;">
                            ProyashEdu Team
                        </p>

                    </div>
                </body>
                </html>
                """.formatted(safeName, verificationLink);

        try {
            MimeMessage message = mailSender.createMimeMessage();

            MimeMessageHelper helper = new MimeMessageHelper(
                    message,
                    true,
                    StandardCharsets.UTF_8.name()
            );

            helper.setFrom(senderEmail);
            helper.setTo(recipientEmail);
            helper.setSubject("Verify your ProyashEdu Account");
            helper.setText(htmlContent, true);

            mailSender.send(message);

        } catch (MessagingException exception) {
            throw new IllegalStateException(
                    "Unable to send verification email",
                    exception
            );
        }
    }

    private String escapeHtml(String value) {
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
