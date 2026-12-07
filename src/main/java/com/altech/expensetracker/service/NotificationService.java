package com.altech.expensetracker.service;

import com.altech.expensetracker.dto.NotificationDtos.MonthlySummaryRequest;
import com.altech.expensetracker.entity.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;
import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;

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
