package com.example.order_service.mapper;

import com.example.order_service.model.dto.CreateOrderDto;
import com.example.order_service.model.dto.CreateOrderDtoResponse;
import com.example.order_service.model.entity.Order;
import org.springframework.stereotype.Component;

@Component
public class OrderMapper {

    public Order toEntity(CreateOrderDto request) {
        return Order.builder()
            .customerId(request.getCustomerId())
            .deliveryAddress(request.getDeliveryAddress())
            .paymentMethod(request.getPaymentMethod())
            .orderNotes(request.getOrderNotes())
            .customerEmail(request.getCustomerEmail())
            .build();
    }

    public CreateOrderDtoResponse toResponse(Order order) {

        return CreateOrderDtoResponse.builder()
            .id(order.getId())
            .customerId(order.getCustomerId())
            .deliveryAddress(order.getDeliveryAddress())
            .paymentMethod(order.getPaymentMethod())
            .orderNotes(order.getOrderNotes())
            .customerEmail(order.getCustomerEmail())
            .createdAt(order.getCreatedAt())
            .updatedAt(order.getUpdatedAt())
            .build();
    }
}
