package com.example.order_service.service;

import com.example.order_service.mapper.OrderMapper;
import com.example.order_service.model.dto.CreateOrderDto;
import com.example.order_service.model.dto.CreateOrderDtoResponse;
import com.example.order_service.model.entity.Order;
import com.example.order_service.repository.OrderRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.jaxb.SpringDataJaxb;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final  OrderMapper orderMapper;

    @Transactional
    public CreateOrderDtoResponse createOrder(CreateOrderDto request) {

        Order order = orderMapper.toEntity(request);

        Order savedOrder = orderRepository.save(order);

        return orderMapper.toResponse(savedOrder);

    }


}
