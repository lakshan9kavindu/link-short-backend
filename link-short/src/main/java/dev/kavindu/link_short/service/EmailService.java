package dev.kavindu.link_short.service;

import dev.kavindu.link_short.exception.EmailSendingException;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

@Slf4j
@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final String fromEmail;
    private final String frontendUrl;
    private final long verificationTokenExpiration;

    public EmailService(
            JavaMailSender mailSender,
            @Value("${spring.mail.from:noreply@yourdomain.com}") String fromEmail,
            @Value("${app.frontend-url:http://localhost:5173}") String frontendUrl,
            @Value("${verification.token.expiration:86400000}") long verificationTokenExpiration) {
        this.mailSender = mailSender;
        this.fromEmail = fromEmail;
        this.frontendUrl = frontendUrl;
        this.verificationTokenExpiration = verificationTokenExpiration;
    }

    public void sendVerificationEmail(String toEmail, String name, String token) {
        String verificationUrl = buildVerificationUrl(token);
        String safeName = HtmlUtils.htmlEscape(name);
        String safeUrl = HtmlUtils.htmlEscape(verificationUrl);
        String validity = formatValidity();
        String subject = "Verify your email address";

        String plainText = """
                Hi %s,

                Thanks for signing up for LinkShort. Please verify your email address by opening the link below:

                %s

                This link is valid for %s. If you did not create an account, you can ignore this email.
                """.formatted(name, verificationUrl, validity);

        String html = """
                <!DOCTYPE html>
                <html>
                <body style="margin:0;padding:24px;background-color:#f8fafc;font-family:Arial,Helvetica,sans-serif;color:#111827;">
                  <div style="max-width:560px;margin:0 auto;background-color:#ffffff;border:1px solid #e5e7eb;border-radius:12px;padding:32px;">
                    <h2 style="margin:0 0 16px;font-size:22px;color:#111827;">Verify your email address</h2>
                    <p style="margin:0 0 12px;font-size:15px;line-height:1.6;">Hi %s,</p>
                    <p style="margin:0 0 20px;font-size:15px;line-height:1.6;">Thanks for signing up for LinkShort. Please verify your email address by clicking the button below.</p>
                    <p style="margin:0 0 24px;">
                      <a href="%s" style="display:inline-block;background-color:#2563eb;color:#ffffff;text-decoration:none;font-weight:bold;padding:12px 24px;border-radius:8px;">Verify Email</a>
                    </p>
                    <p style="margin:0 0 8px;font-size:13px;line-height:1.6;color:#4b5563;">Or copy and paste this link into your browser:</p>
                    <p style="margin:0 0 24px;font-size:13px;line-height:1.6;word-break:break-all;"><a href="%s" style="color:#2563eb;">%s</a></p>
                    <p style="margin:0;font-size:13px;line-height:1.6;color:#6b7280;">This link is valid for %s. If you did not create an account, you can ignore this email.</p>
                  </div>
                </body>
                </html>
                """.formatted(safeName, safeUrl, safeUrl, safeUrl, validity);

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, StandardCharsets.UTF_8.name());
            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(plainText, html);
            mailSender.send(message);
            log.info("Verification email sent to {}", toEmail);
        } catch (MessagingException | MailException ex) {
            log.error("Failed to send verification email to {}", toEmail, ex);
            throw new EmailSendingException("Failed to send verification email", ex);
        }
    }

    private String buildVerificationUrl(String token) {
        String baseUrl = frontendUrl.endsWith("/")
                ? frontendUrl.substring(0, frontendUrl.length() - 1)
                : frontendUrl;
        return baseUrl + "/verify-email?token=" + URLEncoder.encode(token, StandardCharsets.UTF_8);
    }

    private String formatValidity() {
        Duration duration = Duration.ofMillis(verificationTokenExpiration);
        long hours = duration.toHours();
        if (hours >= 1) {
            return hours + (hours == 1 ? " hour" : " hours");
        }
        long minutes = Math.max(1, duration.toMinutes());
        return minutes + (minutes == 1 ? " minute" : " minutes");
    }

}
