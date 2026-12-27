package com.ecommerce.orderservice.helper;

import com.ecommerce.orderservice.dto.order.CartDto;
import com.ecommerce.orderservice.entity.Cart;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CartMappingHelperTest {
    @Test
    void nestedOrderRoundTripPreservesLineAndStatus() {
        var order = com.ecommerce.orderservice.entity.Order.builder()
                .orderId(3).productId(7).quantity(2)
                .status(com.ecommerce.orderservice.entity.OrderStatus.PENDING).build();
        Cart cart = Cart.builder().cartId(1).userId(42L)
                .orders(java.util.Set.of(order)).build();
        CartDto dto = CartMappingHelper.map(cart);
        var mapped = dto.getOrderDtos().iterator().next();
        assertEquals(7, mapped.getProductId());
        assertEquals(2, mapped.getQuantity());
        assertEquals(order.getStatus(), mapped.getStatus());
        var restored = CartMappingHelper.map(dto).getOrders().iterator().next();
        assertEquals(7, restored.getProductId());
        assertEquals(2, restored.getQuantity());
        assertEquals(order.getStatus(), restored.getStatus());
    }
    @Test
    void creatingAnEmptyCartDoesNotRequireAnOrderCollection() {
        Cart cart = CartMappingHelper.map(CartDto.builder().userId(42L).build());

        assertEquals(42L, cart.getUserId());
        assertNotNull(cart.getOrders());
        assertTrue(cart.getOrders().isEmpty());
    }

    @Test
    void emptyCartResponsePreservesIdentityAndHasAnEmptyOrderCollection() {
        CartDto dto = CartMappingHelper.map(Cart.builder().cartId(7).userId(42L).build());

        assertEquals(7, dto.getCartId());
        assertEquals(42L, dto.getUserId());
        assertNotNull(dto.getOrderDtos());
        assertTrue(dto.getOrderDtos().isEmpty());
    }
}
