package com.altech.expensetracker.service;

import com.altech.expensetracker.dto.NotificationDtos.MonthlySummaryRequest;
import com.altech.expensetracker.entity.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailPreparationException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.HtmlUtils;
import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.MessagingException;

import java.nio.charset.StandardCharsets;

@Service
public class NotificationService {
    private final JavaMailSender mailSender;
    private final CurrentUserService currentUser;
    private final String fromAddress;

    public NotificationService(
        JavaMailSender mailSender,
        CurrentUserService currentUser,
        @Value("${spring.mail.username}")
        String fromAddress
    ) {
        this.mailSender = mailSender;
        this.currentUser = currentUser;
        this.fromAddress = fromAddress;
    }

    public void sendMonthlySummary(MonthlySummaryRequest request) {
        User user = currentUser.get();
        if (!user.getId().equals(request.userId()) || !user.getEmail().equalsIgnoreCase(request.emailId().trim())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Summary recipient must match the authenticated user");
        }
        validateSenderAddress();

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(user.getEmail());
        message.setSubject("Your monthly expense summary");
        message.setText("""
            Here is your monthly financial summary:

            Total salary: %s
            Total expenses: %s
            Total budget: %s
            Remaining after expenses: %s
            Budget remaining: %s
            """.formatted(
                request.totalSalary().toPlainString(),
                request.totalExpense().toPlainString(),
                request.totalBudget().toPlainString(),
                request.totalSalary().subtract(request.totalExpense()).toPlainString(),
                request.totalBudget().subtract(request.totalExpense()).toPlainString()
            ));

        mailSender.send(message);
    }

    public void sendWelcomeEmail(User user) {
        validateSenderAddress();

        var message = mailSender.createMimeMessage();
        try {
            MimeMessageHelper helper = new MimeMessageHelper(message, true, StandardCharsets.UTF_8.name());
            helper.setFrom(fromAddress);
            helper.setTo(user.getEmail());
            helper.setSubject("Welcome to Expense Tracker");
            helper.setText(
                """
                    Hi %s,

                    Welcome to Expense Tracker! You are a valued customer, and we're glad to have you with us.

                    Start tracking your expenses and managing your budget with confidence.
                    """.formatted(user.getName()),
                """
                    <!doctype html>
                    <html>
                    <body style="margin:0;padding:24px;background-color:#f1f5f9;font-family:Arial,sans-serif;color:#0f172a;">
                      <table role="presentation" style="width:100%%;max-width:760px;margin:0 auto;background:#ffffff;border-radius:12px;overflow:hidden;">
                        <tr><td style="padding:0;"><img src="cid:welcomeBanner" alt="Welcome to Expense Tracker" style="display:block;width:100%%;height:auto;border:0;"></td></tr>
                        <tr><td style="padding:28px 32px;">
                          <h1 style="margin:0 0 16px;font-size:24px;">Hi %s,</h1>
                          <p style="font-size:16px;line-height:1.6;">Welcome to Expense Tracker! You are one of our valued customers, and we're glad to have you with us.</p>
                          <p style="font-size:16px;line-height:1.6;">Track your expenses, plan your budget, and feel more in control of your finances.</p>
                        </td></tr>
                      </table>
                    </body>
                    </html>
                    """.formatted(HtmlUtils.htmlEscape(user.getName()))
            );
            helper.addInline(
                "welcomeBanner",
                new ClassPathResource("static/images/welcome-banner.png"),
                "image/png"
            );
        } catch (MessagingException ex) {
            throw new MailPreparationException("Could not prepare welcome email", ex);
        }

        mailSender.send(message);
    }

    private void validateSenderAddress() {
        if (!StringUtils.hasText(fromAddress)) {
            throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Mail sender is not configured. Set MAIL_USERNAME to a valid email address."
            );
        }

        try {
            new InternetAddress(fromAddress, true).validate();
        } catch (AddressException ex) {
            throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "MAIL_USERNAME must be a valid email address.",
                ex
            );
        }
    }
}
