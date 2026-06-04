package com.antidev.be.serviceImpl;

import com.antidev.be.dto.request.user.CreateUsersRequest;
import com.antidev.be.entity.TemporaryRegistration;
import com.antidev.be.repository.TemporaryRegistrationRepository;
import com.antidev.be.service.EmailService;
import jakarta.mail.internet.MimeMessage;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.mail.autoconfigure.MailProperties;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Random;

@Service
@Slf4j
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender javaMailSender;
    private final MailProperties mailProperties;
    private final TemporaryRegistrationRepository temporaryRegistrationRepository;

    @PersistenceContext
    private EntityManager entityManager;

    public EmailServiceImpl(JavaMailSender javaMailSender,
                            MailProperties mailProperties,
                            TemporaryRegistrationRepository temporaryRegistrationRepository) {
        this.javaMailSender = javaMailSender;
        this.mailProperties = mailProperties;
        this.temporaryRegistrationRepository = temporaryRegistrationRepository;
    }

    @Override
    public void sendResetPasswordEmail(String toEmail, String resetUrl) {
        try {
            String subject = "Password Reset Request - Skill Exchange Platform";
            String text = "Hello,\n\n"
                    + "You have requested a password reset. Please click the link below to continue:\n\n"
                    + resetUrl + "\n\n"
                    + "This link will expire after 15 minutes.\n"
                    + "If you did not request this, please ignore this email.";

            sendEmail(toEmail, subject, text);
            log.info("Reset password email sent to: {}", toEmail);
        } catch (Exception e) {
            log.error("Error sending email: ", e);
        }
    }

    @Transactional
    @Override
    public void sendOtpRegister(CreateUsersRequest user) {
        String otp = String.format("%06d", new Random().nextInt(999999));

        // Delete any existing pending registration first — avoids constraint violation
        temporaryRegistrationRepository.deleteByEmail(user.getEmail());
        entityManager.flush();

        TemporaryRegistration temp = TemporaryRegistration.builder()
                .email(user.getEmail())
                .userName(user.getUserName())
                .gender(user.getGender())
                .password(user.getPassword())
                .phone(user.getPhone())
                .dateOfBirth(user.getDateOfBirth() != null ? user.getDateOfBirth().toString() : null)
                .roleName(user.getRoleName())
                .otp(otp)
                .createdAt(Instant.now())
                .build();

        temporaryRegistrationRepository.save(temp);
        log.info("Saved temporary registration for: {}", user.getEmail());

        sendEmailVerification(user.getEmail(), user.getUserName(), otp);
    }

    @Async
    @Override
    public void sendEmailVerification(String toEmail, String name, String otp) {
        String confirmUrl = "http://localhost:5173/register/confirm?email=" + toEmail + "&otp=" + otp;

        String subject = "Confirm Your Registration - SkillBridge";
        String content = """
                <!DOCTYPE html>
                <html lang="en">
                <head><meta charset="UTF-8"></head>
                <body style="font-family: Arial, sans-serif; line-height: 1.6; color: #333; max-width: 600px; margin: 0 auto; padding: 20px;">
                    <h1>Hello, %s!</h1>
                    <p>Thank you for registering at <strong>SkillBridge</strong>.</p>
                    <p>Please click the button below to verify your account:</p>
                    <div style="text-align: center; margin: 20px 0;">
                        <a href="%s" style="display: inline-block; padding: 15px 30px; background-color: #4da6ff; color: #ffffff; text-decoration: none; border-radius: 8px; font-weight: bold;">VERIFY ACCOUNT</a>
                    </div>
                    <p>If the button doesn't work, copy this link into your browser:</p>
                    <p style="word-break: break-all; color: #4da6ff;">%s</p>
                    <p><strong>Note:</strong> This link expires in <strong>5 minutes</strong>.</p>
                    <hr style="border: 1px solid #eee; margin-top: 30px;">
                    <p style="font-size: 12px; color: #888;">&copy; 2026 Skill Exchange Platform</p>
                </body>
                </html>
                """.formatted(name, confirmUrl, confirmUrl);

        sendEmail(toEmail, subject, content);
    }

    @Transactional
    @Override
    public CreateUsersRequest verifyAndGetPendingUser(String email, String otp) {
        TemporaryRegistration temp = temporaryRegistrationRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Verification request not found or expired."));

        // Check if OTP has expired (5 minutes)
        if (temp.getCreatedAt().plusSeconds(300).isBefore(Instant.now())) {
            temporaryRegistrationRepository.delete(temp);
            throw new RuntimeException("Verification code has expired. Please register again.");
        }

        if (!temp.getOtp().equals(otp)) {
            throw new RuntimeException("Invalid verification code.");
        }

        // Reconstruct CreateUsersRequest from individual fields
        CreateUsersRequest request = new CreateUsersRequest();
        request.setUserName(temp.getUserName());
        request.setEmail(temp.getEmail());
        request.setPassword(temp.getPassword());
        request.setPhone(temp.getPhone());
        request.setGender(temp.getGender());
        if (temp.getDateOfBirth() != null) {
            request.setDateOfBirth(java.time.LocalDate.parse(temp.getDateOfBirth()));
        }
        request.setRoleName(temp.getRoleName());
        return request;
    }

    @Transactional
    @Override
    public void deletePendingUser(String email) {
        temporaryRegistrationRepository.deleteByEmail(email);
    }

    private void sendEmail(String to, String subject, String content) {
        log.info("Preparing to send email to: {}", to);
        MimeMessage message = javaMailSender.createMimeMessage();
        try {
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            String fromEmail = mailProperties.getUsername();
            if (fromEmail == null) {
                log.error("spring.mail.username is not configured!");
                return;
            }
            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(content, true);

            long startTime = System.currentTimeMillis();
            javaMailSender.send(message);
            long endTime = System.currentTimeMillis();
            log.info("Email sent to {} in {}ms", to, (endTime - startTime));
        } catch (org.springframework.mail.MailSendException e) {
            log.error("SMTP connection error. Check port and credentials: {}", e.getMessage());
        } catch (Exception e) {
            log.error("Error sending email: ", e);
        }
    }
}
