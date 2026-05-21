package com.ecofreshfood.report.model.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class ReportDtos {

    @Data
    @Builder
    public static class SalesReport {
        private long totalOrders;
        private long completedOrders;
        private BigDecimal totalRevenue;
        private BigDecimal averageOrderValue;
        private Map<String, Long> ordersByStatus;
        private List<String> topCustomers;
        private double qualityApprovalRate;
        private long totalBatchesAudited;
        private long rejectedBatches;
    }

    @Data
    @Builder
    public static class WasteReport {
        private long totalAudits;
        private long approvedBatches;
        private long rejectedBatches;
        private String approvalRate;
        private long outOfStockProducts;
        private long totalProducts;
        private String wasteReductionScore;
    }
}
