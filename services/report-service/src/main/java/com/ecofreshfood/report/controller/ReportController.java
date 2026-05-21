package com.ecofreshfood.report.controller;

import com.ecofreshfood.report.model.dto.ReportDtos;
import com.ecofreshfood.report.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@Tag(name = "Reports & Analytics", description = "Business intelligence and analytics reports (Admin)")
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/sales")
    @Operation(summary = "Generate sales report with revenue metrics and top customers")
    public ResponseEntity<ReportDtos.SalesReport> salesReport() {
        return ResponseEntity.ok(reportService.generateSalesReport());
    }

    @GetMapping("/waste")
    @Operation(summary = "Generate waste and quality traceability report")
    public ResponseEntity<ReportDtos.WasteReport> wasteReport() {
        return ResponseEntity.ok(reportService.generateWasteReport());
    }
}
