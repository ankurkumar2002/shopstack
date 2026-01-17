package com.shopstack.order_service.mapper;

import org.mapstruct.Mapper;

import com.shopstack.order_service.entity.Order;
import com.shopstack.order_service.entity.dto.OrderResponse;

@Mapper(componentModel = "spring")
public interface OrderMapper {
    OrderResponse toResponse(Order order);
}
