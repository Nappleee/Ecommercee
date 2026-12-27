package com.ecommerce.orderservice.service.impl;

import com.ecommerce.orderservice.dto.order.OrderDto;
import com.ecommerce.orderservice.repository.OrderRepository;
import com.ecommerce.orderservice.service.CallAPI;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import com.ecommerce.orderservice.entity.Cart;
import com.ecommerce.orderservice.entity.Order;
import com.ecommerce.orderservice.dto.order.CartDto;
import java.util.Optional;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import static org.mockito.Mockito.*;

class OrderLineValidationTest {
    @Test void updateByIdPreservesIdentityAndRejectsInvalidStateBeforeSaving() {
        OrderRepository repository = mock(OrderRepository.class);
        OrderServiceImpl service = new OrderServiceImpl(repository, new ModelMapper(), mock(CallAPI.class));
        Order original = Order.builder().orderId(1).productId(7).quantity(2)
                .cart(Cart.builder().cartId(3).userId(42L).build()).build();
        when(repository.findById(1)).thenReturn(Optional.of(original));
        when(repository.save(any())).thenAnswer(call -> call.getArgument(0));
        var oldContext = SecurityContextHolder.getContext();
        var context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(new UsernamePasswordAuthenticationToken("admin", "unused",
                java.util.List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));
        SecurityContextHolder.setContext(context);
        try {
            OrderDto invalid = OrderDto.builder().orderId(99).productId(7).quantity(-1)
                    .cartDto(CartDto.builder().cartId(3).userId(42L).build()).build();
            assertThrows(IllegalArgumentException.class, () -> service.update(1, invalid));
            assertEquals(2, original.getQuantity());
            assertEquals(1, original.getOrderId());
            verify(repository, never()).save(any());
            invalid.setQuantity(2);
            assertEquals(1, service.update(1, invalid).getOrderId());
            assertThrows(IllegalArgumentException.class, () -> service.update(1, null));
        } finally {
            SecurityContextHolder.setContext(oldContext);
        }
    }
    @Test void invalidLinesCannotReachPersistenceOrExternalCalls() {
        OrderRepository repository = mock(OrderRepository.class);
        CallAPI api = mock(CallAPI.class);
        OrderServiceImpl service = new OrderServiceImpl(repository, new ModelMapper(), api);
        for (Integer productId : new Integer[]{null, 0, -1, 1}) {
            for (Integer quantity : new Integer[]{null, 0, -1, 1}) {
                if (Integer.valueOf(1).equals(productId) && Integer.valueOf(1).equals(quantity)) continue;
                OrderDto dto = OrderDto.builder().productId(productId).quantity(quantity).build();
                assertThrows(IllegalArgumentException.class, () -> service.save(dto));
                assertThrows(IllegalArgumentException.class, () -> service.update(dto));
            }
        }
        verifyNoInteractions(repository, api);
    }
}
