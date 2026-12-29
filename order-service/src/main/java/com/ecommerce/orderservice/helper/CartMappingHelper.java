package com.ecommerce.orderservice.helper;

import com.ecommerce.orderservice.dto.order.CartDto;
import com.ecommerce.orderservice.dto.order.OrderDto;
import com.ecommerce.orderservice.dto.user.UserDto;
import com.ecommerce.orderservice.entity.Cart;
import com.ecommerce.orderservice.entity.Order;

import java.util.LinkedHashSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public interface CartMappingHelper {
    // Preserve source encounter order; this does not define a database sort order.
    static CartDto map( Cart cart) {
        if (cart == null) return null;
        return CartDto.builder()
                .cartId(cart.getCartId())
                .userId(cart.getUserId())
                .orderDtos((cart.getOrders() == null ? Stream.<Order>empty() : cart.getOrders().stream())
                        .map(order -> OrderDto.builder()
                                .orderId(order.getOrderId())
                                .orderDate(order.getOrderDate())
                                .orderDesc(order.getOrderDesc())
                                .orderFee(order.getOrderFee())
                                .productId(order.getProductId())
                                .quantity(order.getQuantity())
                                .status(order.getStatus())
                                .build())
                        .collect(Collectors.toCollection(LinkedHashSet::new)))
                .userDto(
                        UserDto.builder()
                                .id(cart.getUserId())
                                .build())
                .build();
    }

    static Cart map(final CartDto cartDto) {
        if (cartDto == null) return null;
        return Cart.builder()
                .cartId(cartDto.getCartId())
                .userId(cartDto.getUserId())
                .orders((cartDto.getOrderDtos() == null ? Stream.<OrderDto>empty() : cartDto.getOrderDtos().stream())
                        .map(orderDto -> Order.builder()
                                .orderId(orderDto.getOrderId())
                                .orderDate(orderDto.getOrderDate())
                                .orderDesc(orderDto.getOrderDesc())
                                .orderFee(orderDto.getOrderFee())
                                .productId(orderDto.getProductId())
                                .quantity(orderDto.getQuantity())
                                .status(orderDto.getStatus())
                                .build())
                        .collect(Collectors.toCollection(LinkedHashSet::new)))
                .build();
    }
}
