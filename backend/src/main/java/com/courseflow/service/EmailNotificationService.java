package com.courseflow.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@Service
public class EmailNotificationService {

    private static final Logger log = LoggerFactory.getLogger(EmailNotificationService.class);
    private static final URI BREVO_ENDPOINT = URI.create("https://api.brevo.com/v3/smtp/email");

    private final JavaMailSender mailSender;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;
    private final boolean mailEnabled;
    private final String fromAddress;
    private final String brevoApiKey;

    public EmailNotificationService(
            ObjectProvider<JavaMailSender> mailSenderProvider,
            boolean mailEnabled,
            String fromAddress) {
        this(mailSenderProvider, new ObjectMapper(), mailEnabled, fromAddress, "");
    }

    @Autowired
    public EmailNotificationService(
            ObjectProvider<JavaMailSender> mailSenderProvider,
            ObjectMapper objectMapper,
            @Value("${app.mail.enabled:false}") boolean mailEnabled,
            @Value("${app.mail.from:no-reply@courseflow.local}") String fromAddress,
            @Value("${app.mail.brevo-api-key:}") String brevoApiKey) {
        this.mailSender = mailSenderProvider.getIfAvailable();
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(8))
                .build();
        this.mailEnabled = mailEnabled;
        this.fromAddress = fromAddress;
        this.brevoApiKey = brevoApiKey == null ? "" : brevoApiKey.trim();
    }

    public boolean sendProfileChangeApprovedEmail(String toEmail, String previousEmail, String newName, String newEmail) {
        String subject = "CourseFlow: Your Profile Change Request Has Been Approved";
        String body = """
                Hello %s,

                Your profile change request has been approved by the CourseFlow Administrator.

                Updated Account Details:
                - Name: %s
                - Email ID: %s

                Please use your new email ID (%s) the next time you sign in to CourseFlow.

                Regards,
                CourseFlow Admin Team
                """.formatted(newName, newName, newEmail, newEmail);

        boolean sentToNew = sendEmail(toEmail, subject, body);
        if (previousEmail != null && !previousEmail.equalsIgnoreCase(toEmail)) {
            sendEmail(previousEmail, subject, body);
        }
        return sentToNew;
    }

    public boolean sendProfileChangeRejectedEmail(String toEmail, String userName, String reviewNote) {
        String subject = "CourseFlow: Update on Your Profile Change Request";
        String noteLine = (reviewNote != null && !reviewNote.isBlank())
                ? "\nAdmin Note: " + reviewNote + "\n"
                : "\n";
        String body = """
                Hello %s,

                Your profile change request was not approved by the CourseFlow Administrator.%s
                Your existing account name and email remain unchanged.

                Regards,
                CourseFlow Admin Team
                """.formatted(userName, noteLine);

        return sendEmail(toEmail, subject, body);
    }

    public boolean sendPasswordChangedEmail(String toEmail, String userName) {
        String subject = "CourseFlow: Password Changed Confirmation";
        String body = """
                Hello %s,

                Your CourseFlow account password has been updated successfully.
                If you did not make this change, please contact your administrator immediately.

                Regards,
                CourseFlow Security Team
                """.formatted(userName);

        return sendEmail(toEmail, subject, body);
    }

    public boolean isMailEnabled() {
        return !brevoApiKey.isEmpty() || (mailEnabled && mailSender != null);
    }

    public boolean sendRegistrationOtpEmail(String toEmail, String name, String otp) {
        String subject = "CourseFlow: Verify Your Email Address";
        String body = """
                Hello %s,

                Your CourseFlow verification code is:

                %s

                This code expires in 10 minutes. If you did not request this, you can safely ignore this email.

                Regards,
                CourseFlow Team
                """.formatted(name, otp);

        return sendEmail(toEmail, subject, body);
    }

    private boolean sendEmail(String to, String subject, String body) {
        if (!brevoApiKey.isEmpty()) {
            return sendViaBrevoHttp(to, subject, body);
        }
        if (!mailEnabled || mailSender == null) {
            log.info("[MAIL-PREVIEW] To: {} | Subject: {} | Body:\n{}", to, subject, body);
            return false;
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromAddress);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            log.info("Email sent via SMTP to {} with subject '{}'", to, subject);
            return true;
        } catch (Exception ex) {
            log.warn("Failed to send email to {}: {}", to, ex.getMessage());
            return false;
        }
    }

    private boolean sendViaBrevoHttp(String to, String subject, String body) {
        try {
            Map<String, Object> payload = Map.of(
                    "sender", Map.of("name", "CourseFlow", "email", fromAddress),
                    "to", List.of(Map.of("email", to)),
                    "subject", subject,
                    "textContent", body
            );
            String json = objectMapper.writeValueAsString(payload);
            HttpRequest request = HttpRequest.newBuilder(BREVO_ENDPOINT)
                    .timeout(Duration.ofSeconds(10))
                    .header("accept", "application/json")
                    .header("content-type", "application/json")
                    .header("api-key", brevoApiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                log.info("Email sent via Brevo HTTPS API to {} with subject '{}'", to, subject);
                return true;
            }
            log.warn("Brevo API returned status {} for {}: {}", response.statusCode(), to, response.body());
            return false;
        } catch (Exception ex) {
            log.warn("Failed to send email via Brevo HTTPS API to {}: {}", to, ex.getMessage());
            return false;
        }
    }
}
