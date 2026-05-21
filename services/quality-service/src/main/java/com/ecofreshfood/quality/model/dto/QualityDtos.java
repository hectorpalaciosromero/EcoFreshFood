package com.ecofreshfood.quality.model.dto;

import lombok.Builder;
import lombok.Data;

public class QualityDtos {

    @Data
    @Builder
    public static class QualityStatsResponse {
        private long totalAudits;
        private long approved;
        private long rejected;
        private long pending;

        public double getApprovalRate() {
            if (totalAudits == 0) return 0.0;
            return (double) approved / totalAudits * 100;
        }
    }
}
