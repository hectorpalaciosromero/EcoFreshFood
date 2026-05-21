package com.ecofreshfood.order.controller;

import com.ecofreshfood.order.model.dto.OrderDtos;
import com.ecofreshfood.order.model.entity.Order;
import com.ecofreshfood.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "Order management — Feign Client integration with product-service")
public class OrderController {

    private final OrderService orderService;

    @GetMapping
    @Operation(summary = "Get all orders (Admin)")
    public ResponseEntity<List<Order>> findAll() {
        return ResponseEntity.ok(orderService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get order by ID")
    public ResponseEntity<Order> findById(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.findById(id));
    }

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Get orders by customer")
    public ResponseEntity<List<Order>> findByCustomer(@PathVariable Long customerId) {
        return ResponseEntity.ok(orderService.findOrdersByCustomer(customerId));
    }

    @PostMapping
    @Operation(summary = "Create new order — validates stock and prices via Feign Client")
    public ResponseEntity<Order> create(
            @RequestBody OrderDtos.CreateOrderRequest request,
            @RequestHeader("X-User-Id") Long customerId,
            @RequestHeader("X-User-Email") String customerEmail) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(orderService.createOrder(request, customerId, customerEmail));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update order status (Admin)")
    public ResponseEntity<Order> updateStatus(
            @PathVariable Long id,
            @RequestParam Order.OrderStatus status) {
        return ResponseEntity.ok(orderService.updateStatus(id, status));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Cancel order")
    public ResponseEntity<Void> cancel(@PathVariable Long id) {
        orderService.cancelOrder(id);
        return ResponseEntity.noContent().build();
    }
}
