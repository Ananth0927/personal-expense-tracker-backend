package com.altech.expensetracker.controller;

import com.altech.expensetracker.dto.DashboardDtos.SummaryResponse;
import com.altech.expensetracker.service.DashboardService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    private final DashboardService service;
    public DashboardController(DashboardService service) { this.service = service; }

    @GetMapping("/summary")
    public SummaryResponse summary(@RequestParam(name = "month") String month) {
        return service.summary(month);
    }
}
