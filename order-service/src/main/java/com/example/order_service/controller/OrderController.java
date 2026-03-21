package com.example.order_service.controller;

import com.example.order_service.model.dto.CreateOrderDto;
import com.example.order_service.model.dto.CreateOrderDtoResponse;
import com.example.order_service.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<CreateOrderDtoResponse> createOrder(
        @RequestBody CreateOrderDto request
    ) {
        CreateOrderDtoResponse response = orderService.createOrder(request);
        return ResponseEntity.ok(response);
    }
}