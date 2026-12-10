package com.altech.expensetracker.service;

import com.altech.expensetracker.entity.User;
import com.altech.expensetracker.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class DailyWelcomeEmailScheduler {
    private static final Logger log = LoggerFactory.getLogger(DailyWelcomeEmailScheduler.class);

    private final UserRepository users;
    private final NotificationService notifications;

    public DailyWelcomeEmailScheduler(UserRepository users, NotificationService notifications) {
        this.users = users;
        this.notifications = notifications;
    }

    @Scheduled(cron = "0 0 9,15 * * *", zone = "Asia/Kolkata")
    public void sendDailyWelcomeEmails() {
        var recipients = users.findAll();
        log.info("Starting daily welcome email job for {} registered users", recipients.size());
        for (User user : recipients) {
            try {
                notifications.sendWelcomeEmail(user);
            } catch (MailException | ResponseStatusException ex) {
                log.error("Failed to send daily welcome email for user id={}", user.getId(), ex);
            }
        }
        log.info("Finished daily welcome email job");
    }
}
