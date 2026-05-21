package com.ecofreshfood.order.model.dto;

import lombok.Data;

import java.util.List;

public class OrderDtos {

    @Data
    public static class CreateOrderRequest {
        private List<OrderItemRequest> items;
        private String deliveryAddress;
        private String notes;
    }

    @Data
    public static class OrderItemRequest {
        private Long productId;
        private Integer quantity;
    }
}
