package com.ecommerce.notification_service.provider.impl;

import com.ecommerce.notification_service.provider.EmailProvider;
import jakarta.mail.Message;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@ConditionalOnProperty(name = "app.email.provider", havingValue = "smtp")
@RequiredArgsConstructor
public class SmtpEmailProvider implements EmailProvider {

    private final JavaMailSender mailSender;

    @Value("${app.mail.from:}")
    private String fromAddress;

    @Value("${app.mail.from.name:}")
    private String fromName;

    @Override
    public void send(String to, String subject, String body) {
        send(to, subject, body, (String[]) null);
    }

    @Override
    public void send(String to, String subject, String body, String... cc) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            if (fromAddress != null && !fromAddress.isBlank()) {
                if (fromName != null && !fromName.isBlank()) {
                    message.setFrom(new InternetAddress(fromAddress, fromName));
                } else {
                    message.setFrom(new InternetAddress(fromAddress));
                }
            }
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to, false));
            if (cc != null && cc.length > 0) {
                // filter out null/blank
                StringBuilder sb = new StringBuilder();
                boolean first = true;
                for (String c : cc) {
                    if (c == null) continue;
                    String trimmed = c.trim();
                    if (trimmed.isEmpty()) continue;
                    if (!first) sb.append(',');
                    sb.append(trimmed);
                    first = false;
                }
                if (sb.length() > 0) {
                    message.setRecipients(Message.RecipientType.CC, InternetAddress.parse(sb.toString(), false));
                }
            }
            message.setSubject(subject, "UTF-8");
            message.setContent(body, "text/html; charset=UTF-8");
            mailSender.send(message);
            log.info("[EMAIL][SMTP] sent to={}, cc={}, subject={}", to, cc, subject);
        } catch (Exception e) {
            log.error("[EMAIL][SMTP] failed to send to {}: {}", to, e.getMessage(), e);
        }
    }
}
