package com.example.arkaproductapplication.application;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.example.arkaproductapplication.application.service.LowStockReportService;

import java.time.LocalDate;

@Component
public class LowStockScheduler {

    private final LowStockReportService reportService;

    public LowStockScheduler(LowStockReportService reportService) {
        this.reportService = reportService;
    }

    @Scheduled(cron = "0 0 6 ? * MON")
    public void weeklyJob() throws Exception {
        LocalDate today = LocalDate.now();
        reportService.generateCsv(today);
        reportService.generatePdf(today);
    }
}
