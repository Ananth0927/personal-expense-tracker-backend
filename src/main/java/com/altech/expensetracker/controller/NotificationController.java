package com.altech.expensetracker.controller;

import com.altech.expensetracker.dto.NotificationDtos.MonthlySummaryRequest;
import com.altech.expensetracker.dto.NotificationDtos.NotificationResponse;
import com.altech.expensetracker.service.NotificationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping("/monthly-summary")
    public NotificationResponse sendMonthlySummary(@Valid @RequestBody MonthlySummaryRequest request) {
        notificationService.sendMonthlySummary(request);
        return new NotificationResponse("Monthly summary email sent");
    }
}
