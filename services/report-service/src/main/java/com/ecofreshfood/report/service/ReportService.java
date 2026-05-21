package com.ecofreshfood.report.service;

import com.ecofreshfood.report.client.ReportClients;
import com.ecofreshfood.report.model.dto.ReportDtos;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Report Service — Central analytics engine.
 * Aggregates data from multiple microservices via Feign Clients
 * to generate business intelligence reports.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ReportService {

    private final ReportClients.OrderClient orderClient;
    private final ReportClients.QualityClient qualityClient;
    private final ReportClients.ProductClient productClient;

    @CircuitBreaker(name = "order-service", fallbackMethod = "salesReportFallback")
    public ReportDtos.SalesReport generateSalesReport() {
        log.info("Generating sales report via Feign clients...");

        List<ReportClients.OrderClient.OrderSummary> orders = orderClient.findAllOrders();
        ReportClients.QualityClient.QualityStats qualityStats = qualityClient.getStats();

        // Calculate total revenue from delivered/confirmed orders
        List<ReportClients.OrderClient.OrderSummary> completedOrders = orders.stream()
                .filter(o -> List.of("DELIVERED", "CONFIRMED", "PROCESSING").contains(o.status()))
                .collect(Collectors.toList());

        BigDecimal totalRevenue = completedOrders.stream()
                .map(ReportClients.OrderClient.OrderSummary::totalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Top customers by order count
        Map<String, Long> ordersByCustomer = orders.stream()
                .collect(Collectors.groupingBy(
                    ReportClients.OrderClient.OrderSummary::customerEmail,
                    Collectors.counting()
                ));

        // Order status breakdown
        Map<String, Long> ordersByStatus = orders.stream()
                .collect(Collectors.groupingBy(
                    ReportClients.OrderClient.OrderSummary::status,
                    Collectors.counting()
                ));

        return ReportDtos.SalesReport.builder()
                .totalOrders((long) orders.size())
                .completedOrders((long) completedOrders.size())
                .totalRevenue(totalRevenue)
                .averageOrderValue(completedOrders.isEmpty() ? BigDecimal.ZERO :
                    totalRevenue.divide(BigDecimal.valueOf(completedOrders.size()), 2, RoundingMode.HALF_UP))
                .ordersByStatus(ordersByStatus)
                .topCustomers(ordersByCustomer.entrySet().stream()
                    .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                    .limit(5)
                    .map(e -> e.getKey() + " (" + e.getValue() + " orders)")
                    .collect(Collectors.toList()))
                .qualityApprovalRate(qualityStats.approvalRate())
                .totalBatchesAudited(qualityStats.totalAudits())
                .rejectedBatches(qualityStats.rejected())
                .build();
    }

    public ReportDtos.SalesReport salesReportFallback(Throwable t) {
        log.error("Sales report fallback: {}", t.getMessage());
        return ReportDtos.SalesReport.builder()
                .totalOrders(0L)
                .totalRevenue(BigDecimal.ZERO)
                .build();
    }

    @CircuitBreaker(name = "quality-service", fallbackMethod = "wasteReportFallback")
    public ReportDtos.WasteReport generateWasteReport() {
        log.info("Generating waste/traceability report...");

        List<ReportClients.QualityClient.QualitySummary> audits = qualityClient.findAllAudits();
        List<ReportClients.ProductClient.ProductSummary> products = productClient.findAllProducts();

        long rejectedBatches = audits.stream()
                .filter(a -> "REJECTED".equals(a.result())).count();

        long approvedBatches = audits.stream()
                .filter(a -> "APPROVED".equals(a.result())).count();

        long outOfStockProducts = products.stream()
                .filter(p -> "OUT_OF_STOCK".equals(p.status())).count();

        double approvalRate = audits.isEmpty() ? 0.0 :
                (double) approvedBatches / audits.size() * 100;

        return ReportDtos.WasteReport.builder()
                .totalAudits((long) audits.size())
                .approvedBatches(approvedBatches)
                .rejectedBatches(rejectedBatches)
                .approvalRate(String.format("%.1f%%", approvalRate))
                .outOfStockProducts(outOfStockProducts)
                .totalProducts((long) products.size())
                .wasteReductionScore(approvalRate > 90 ? "EXCELLENT" :
                    approvalRate > 75 ? "GOOD" : approvalRate > 60 ? "FAIR" : "NEEDS_IMPROVEMENT")
                .build();
    }

    public ReportDtos.WasteReport wasteReportFallback(Throwable t) {
        log.error("Waste report fallback triggered: {}", t.getMessage());
        return ReportDtos.WasteReport.builder()
                .totalAudits(0L)
                .approvedBatches(0L)
                .rejectedBatches(0L)
                .approvalRate("N/A")
                .outOfStockProducts(0L)
                .totalProducts(0L)
                .wasteReductionScore("UNAVAILABLE")
                .build();
    }
}
