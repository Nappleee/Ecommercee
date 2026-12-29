package com.ecommerce.orderservice.helper;

import com.ecommerce.orderservice.dto.order.CartDto;
import com.ecommerce.orderservice.entity.Cart;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CartMappingHelperTest {
    @Test
    void entityToDtoDetachesBothCollectionAndMutableOrders() {
        var sourceOrder = com.ecommerce.orderservice.entity.Order.builder()
                .orderId(3).productId(7).quantity(2).orderDesc("original").build();
        var sourceOrders = new java.util.HashSet<com.ecommerce.orderservice.entity.Order>();
        sourceOrders.add(sourceOrder);
        Cart source = Cart.builder().cartId(1).userId(42L).orders(sourceOrders).build();

        CartDto copy = CartMappingHelper.map(source);
        var copiedOrder = copy.getOrderDtos().iterator().next();
        org.junit.jupiter.api.Assertions.assertNotSame(sourceOrders, copy.getOrderDtos());
        sourceOrder.setQuantity(9);
        sourceOrders.clear();
        assertEquals(1, copy.getOrderDtos().size());
        assertEquals(2, copiedOrder.getQuantity());

        copiedOrder.setOrderDesc("response edit");
        copy.getOrderDtos().clear();
        assertEquals("original", sourceOrder.getOrderDesc());
        assertEquals(9, sourceOrder.getQuantity());
    }

    @Test
    void dtoToEntityDetachesBothCollectionAndMutableOrders() {
        var sourceOrder = com.ecommerce.orderservice.dto.order.OrderDto.builder()
                .orderId(3).productId(7).quantity(2).orderDesc("original").build();
        var sourceOrders = new java.util.HashSet<com.ecommerce.orderservice.dto.order.OrderDto>();
        sourceOrders.add(sourceOrder);
        CartDto source = CartDto.builder().cartId(1).userId(42L).orderDtos(sourceOrders).build();

        Cart copy = CartMappingHelper.map(source);
        var copiedOrder = copy.getOrders().iterator().next();
        org.junit.jupiter.api.Assertions.assertNotSame(sourceOrders, copy.getOrders());
        sourceOrder.setQuantity(9);
        sourceOrders.clear();
        assertEquals(1, copy.getOrders().size());
        assertEquals(2, copiedOrder.getQuantity());

        copiedOrder.setOrderDesc("entity edit");
        copy.getOrders().clear();
        assertEquals("original", sourceOrder.getOrderDesc());
        assertEquals(9, sourceOrder.getQuantity());
    }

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

    @Test
    void entityToDtoPreservesTheSourceEncounterOrder() {
        var orders = new java.util.LinkedHashSet<com.ecommerce.orderservice.entity.Order>();
        for (int id : java.util.List.of(30, 10, 20)) {
            orders.add(com.ecommerce.orderservice.entity.Order.builder()
                    .orderId(id).productId(id).quantity(1)
                    .status(com.ecommerce.orderservice.entity.OrderStatus.PENDING).build());
        }
        var cart = Cart.builder().cartId(1).userId(42L).orders(orders).build();

        var result = CartMappingHelper.map(cart);

        assertEquals(java.util.List.of(30, 10, 20), result.getOrderDtos().stream()
                .map(com.ecommerce.orderservice.dto.order.OrderDto::getOrderId).toList());
        assertEquals(java.util.List.of(30, 10, 20), orders.stream()
                .map(com.ecommerce.orderservice.entity.Order::getOrderId).toList());
    }

    @Test
    void dtoToEntityPreservesTheSourceEncounterOrder() {
        var orders = new java.util.LinkedHashSet<com.ecommerce.orderservice.dto.order.OrderDto>();
        for (int id : java.util.List.of(30, 10, 20)) {
            orders.add(com.ecommerce.orderservice.dto.order.OrderDto.builder()
                    .orderId(id).productId(id).quantity(1)
                    .status(com.ecommerce.orderservice.entity.OrderStatus.PENDING).build());
        }
        var cart = CartDto.builder().cartId(1).userId(42L).orderDtos(orders).build();

        var result = CartMappingHelper.map(cart);

        assertEquals(java.util.List.of(30, 10, 20), result.getOrders().stream()
                .map(com.ecommerce.orderservice.entity.Order::getOrderId).toList());
        assertEquals(java.util.List.of(30, 10, 20), orders.stream()
                .map(com.ecommerce.orderservice.dto.order.OrderDto::getOrderId).toList());
    }

    @Test
    void roundTripDoesNotMergeSeparateOrdersForTheSameProduct() {
        var first = com.ecommerce.orderservice.entity.Order.builder()
                .orderId(30).productId(7).quantity(2).orderFee(100.0)
                .status(com.ecommerce.orderservice.entity.OrderStatus.PENDING).build();
        var second = com.ecommerce.orderservice.entity.Order.builder()
                .orderId(10).productId(7).quantity(3).orderFee(200.0)
                .status(com.ecommerce.orderservice.entity.OrderStatus.COMPLETED).build();
        var orders = new java.util.LinkedHashSet<>(java.util.List.of(first, second));
        var source = Cart.builder().cartId(1).userId(42L).orders(orders).build();

        var dto = CartMappingHelper.map(source);
        var result = CartMappingHelper.map(dto);

        assertEquals(2, dto.getOrderDtos().size());
        assertEquals(2, result.getOrders().size());
        var byId = new java.util.HashMap<Integer, com.ecommerce.orderservice.entity.Order>();
        result.getOrders().forEach(order -> byId.put(order.getOrderId(), order));
        assertEquals(2, byId.get(30).getQuantity());
        assertEquals(3, byId.get(10).getQuantity());
        assertEquals(7, byId.get(30).getProductId());
        assertEquals(7, byId.get(10).getProductId());
        assertEquals(first.getStatus(), byId.get(30).getStatus());
        assertEquals(second.getStatus(), byId.get(10).getStatus());
        assertEquals(first.getOrderFee(), byId.get(30).getOrderFee());
        assertEquals(second.getOrderFee(), byId.get(10).getOrderFee());
    }
}
