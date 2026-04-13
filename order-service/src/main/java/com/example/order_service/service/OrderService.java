package com.example.order_service.service;

import com.example.order_service.mapper.OrderMapper;
import com.example.order_service.model.dto.CreateOrderDto;
import com.example.order_service.model.dto.CreateOrderDtoResponse;
import com.example.order_service.model.entity.Order;
import com.example.order_service.repository.OrderRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final OutboxService outboxService;

    @Transactional
    public CreateOrderDtoResponse createOrder(CreateOrderDto request) {
        log.info("📦 Creating order for customer: {}", request.getCustomerId());

        Order order = orderMapper.toEntity(request);
        Order savedOrder = orderRepository.save(order);

        // ✅ Сохраняем событие в outbox (В ТОЙ ЖЕ ТРАНЗАКЦИИ!)
        outboxService.saveEvent(
            "ORDER_CREATED",
            Map.of(
                "orderId", savedOrder.getId().toString(),
                "customerId", savedOrder.getCustomerId(),
                "customerEmail", savedOrder.getCustomerEmail(),
                "deliveryAddress", savedOrder.getDeliveryAddress(),
                "paymentMethod", savedOrder.getPaymentMethod(),
                "orderNotes", savedOrder.getOrderNotes(),
                "createdAt", savedOrder.getCreatedAt()
            )
        );

        log.info("✅ Order created with id: {}", savedOrder.getId());

        return orderMapper.toResponse(
            orderRepository.findById(savedOrder.getId())
                .orElseThrow(() -> new RuntimeException("Order not found"))
        );
    }
}