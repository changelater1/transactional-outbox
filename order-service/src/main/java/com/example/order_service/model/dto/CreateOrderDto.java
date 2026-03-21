package com.example.order_service.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreateOrderDto {

    private Long customerId;

    private String deliveryAddress;

    private String paymentMethod;

    private String orderNotes;

    private String customerEmail;


}
