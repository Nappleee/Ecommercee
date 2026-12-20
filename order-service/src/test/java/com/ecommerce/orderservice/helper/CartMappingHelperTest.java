package com.ecommerce.orderservice.helper;

import com.ecommerce.orderservice.dto.order.CartDto;
import com.ecommerce.orderservice.entity.Cart;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CartMappingHelperTest {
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
