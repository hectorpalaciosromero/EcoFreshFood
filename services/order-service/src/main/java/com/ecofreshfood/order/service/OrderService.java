package com.ecofreshfood.order.service;

import com.ecofreshfood.order.client.ProductClient;
import com.ecofreshfood.order.messaging.OrderEventPublisher;
import com.ecofreshfood.order.model.dto.OrderDtos;
import com.ecofreshfood.order.model.entity.Order;
import com.ecofreshfood.order.model.entity.OrderItem;
import com.ecofreshfood.order.repository.OrderRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import jakarta.persistence.EntityNotFoundException;
import java.util.stream.Collectors;

/**
 * Order service with Feign Client integration (product-service) and Resilience4j annotations.
 * Publishes OrderCreated events to RabbitMQ upon order confirmation.
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductClient productClient;
    private final OrderEventPublisher eventPublisher;

    @CircuitBreaker(name = "product-service", fallbackMethod = "createOrderFallback")
    @Retry(name = "product-service")
    public Order createOrder(OrderDtos.CreateOrderRequest request, Long customerId, String customerEmail) {
        log.info("Creating order for customer: {} | items: {}", customerEmail, request.getItems().size());

        // Validate and price items via Feign Client → product-service
        List<OrderItem> orderItems = request.getItems().stream().map(itemReq -> {
            ProductClient.ProductDto product = productClient.findById(itemReq.getProductId());

            if (!"APPROVED".equals(product.status())) {
                throw new IllegalStateException("Product not available for purchase: " + product.name());
            }
            if (product.stockQuantity() < itemReq.getQuantity()) {
                throw new IllegalStateException("Insufficient stock for: " + product.name());
            }

            BigDecimal subtotal = product.price().multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            return OrderItem.builder()
                    .productId(product.id())
                    .productName(product.name())
                    .quantity(itemReq.getQuantity())
                    .unitPrice(product.price())
                    .subtotal(subtotal)
                    .build();
        }).collect(Collectors.toList());

        BigDecimal total = orderItems.stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Order order = Order.builder()
                .orderNumber("ECO-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .customerId(customerId)
                .customerEmail(customerEmail)
                .status(Order.OrderStatus.PENDING)
                .totalAmount(total)
                .deliveryAddress(request.getDeliveryAddress())
                .notes(request.getNotes())
                .build();

        orderItems.forEach(item -> item.setOrder(order));
        order.getItems().addAll(orderItems);

        Order saved = orderRepository.save(order);
        log.info("Order created: {} | total: {} | items: {}", saved.getOrderNumber(), total, orderItems.size());

        // Decrease stock via Feign Client (circuit breaker protected)
        orderItems.forEach(item ->
            productClient.decreaseStock(item.getProductId(), item.getQuantity())
        );

        // Publish event to RabbitMQ
        eventPublisher.publishOrderCreated(saved.getId(), saved.getOrderNumber(), customerEmail, total);

        return saved;
    }

    public Order createOrderFallback(OrderDtos.CreateOrderRequest request, Long customerId,
                                     String customerEmail, Throwable t) {
        log.error("Order creation fallback triggered for customer={}: {}", customerEmail, t.getMessage());
        throw new RuntimeException("Order service temporarily unavailable: " + t.getMessage());
    }

    @Transactional(readOnly = true)
    public List<Order> findOrdersByCustomer(Long customerId) {
        return orderRepository.findByCustomerIdOrderByCreatedAtDesc(customerId);
    }

    @Transactional(readOnly = true)
    public Order findById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Order not found: " + id));
    }

    @Transactional(readOnly = true)
    public List<Order> findAll() {
        return orderRepository.findAll();
    }

    public Order updateStatus(Long id, Order.OrderStatus newStatus) {
        Order order = findById(id);
        Order.OrderStatus old = order.getStatus();
        order.setStatus(newStatus);
        log.info("Order {} status changed: {} → {}", order.getOrderNumber(), old, newStatus);
        return orderRepository.save(order);
    }

    public void cancelOrder(Long id) {
        Order order = findById(id);
        if (order.getStatus() == Order.OrderStatus.DELIVERED) {
            throw new IllegalStateException("Cannot cancel a delivered order");
        }
        order.setStatus(Order.OrderStatus.CANCELLED);
        orderRepository.save(order);
        log.info("Order cancelled: {}", order.getOrderNumber());
    }
}

