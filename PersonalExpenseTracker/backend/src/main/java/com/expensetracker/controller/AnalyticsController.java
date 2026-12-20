package com.expensetracker.controller;

import com.expensetracker.dto.AnalyticsDtos;
import com.expensetracker.service.AnalyticsService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/monthly")
    public ResponseEntity<List<AnalyticsDtos.MonthlyPoint>> getMonthlyComparison(
            @RequestParam(defaultValue = "LAST_6_MONTHS") String preset,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        LocalDate[] range = analyticsService.resolveDateRange(preset, startDate, endDate);
        return ResponseEntity.ok(analyticsService.getMonthlyComparison(range[0], range[1]));
    }

    @GetMapping("/categories")
    public ResponseEntity<List<AnalyticsDtos.CategoryBreakdown>> getCategoryAnalytics(
            @RequestParam(defaultValue = "CURRENT_MONTH") String preset,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        LocalDate[] range = analyticsService.resolveDateRange(preset, startDate, endDate);
        return ResponseEntity.ok(analyticsService.getCategoryBreakdown(range[0], range[1]));
    }

    @GetMapping("/trends")
    public ResponseEntity<List<AnalyticsDtos.DailyTrendPoint>> getDailyTrends(
            @RequestParam(defaultValue = "CURRENT_MONTH") String preset,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        LocalDate[] range = analyticsService.resolveDateRange(preset, startDate, endDate);
        return ResponseEntity.ok(analyticsService.getDailyTrends(range[0], range[1]));
    }
}
