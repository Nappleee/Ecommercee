package com.ecommerce.productservice.service.impl;

import com.ecommerce.productservice.Dto.ProductDto;
import com.ecommerce.productservice.entity.Product;
import com.ecommerce.productservice.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductQuantityTest {
    @Test void nullProductIsRejectedOnEveryWritePath() {
        assertThrows(IllegalArgumentException.class, () -> service.save(null));
        assertThrows(IllegalArgumentException.class, () -> service.update((ProductDto) null));
        assertThrows(IllegalArgumentException.class, () -> service.update(1, null));
        verifyNoInteractions(repository);
    }
    private final ProductRepository repository = mock(ProductRepository.class);
    private final ProductServiceImpl service = new ProductServiceImpl(repository);

    private Product stock(Integer quantity) {
        Product product = new Product();
        product.setQuantity(quantity);
        when(repository.findById(1)).thenReturn(Optional.of(product));
        return product;
    }

    @Test void buyingAllStockAllowsZeroRemaining() {
        Product product = stock(5);
        service.decrementQuantity(1, 5);
        assertEquals(0, product.getQuantity());
        verify(repository).save(product);
    }

    @Test void insufficientStockDoesNotMutateOrSave() {
        Product product = stock(5);
        assertThrows(IllegalArgumentException.class, () -> service.decrementQuantity(1, 6));
        assertEquals(5, product.getQuantity());
        verify(repository, never()).save(any());
    }

    @Test void invalidAmountsAreRejectedBeforeRepositoryAccess() {
        for (Integer amount : new Integer[]{null, 0, -1}) {
            assertThrows(IllegalArgumentException.class, () -> service.decrementQuantity(1, amount));
            assertThrows(IllegalArgumentException.class, () -> service.incrementQuantity(1, amount));
        }
        verifyNoInteractions(repository);
    }

    @Test void invalidStoredStockCannotBeChanged() {
        for (Integer quantity : new Integer[]{null, -1}) {
            Product product = stock(quantity);
            assertThrows(IllegalArgumentException.class, () -> service.decrementQuantity(1, 1));
            assertThrows(IllegalArgumentException.class, () -> service.incrementQuantity(1, 1));
            assertEquals(quantity, product.getQuantity());
        }
        verify(repository, never()).save(any());
    }

    @Test void incrementFromZeroWorks() {
        Product product = stock(0);
        service.incrementQuantity(1, 2);
        assertEquals(2, product.getQuantity());
        verify(repository).save(product);
    }

    @Test void overflowDoesNotMutateOrSave() {
        Product product = stock(Integer.MAX_VALUE);
        assertThrows(IllegalArgumentException.class, () -> service.incrementQuantity(1, 1));
        assertEquals(Integer.MAX_VALUE, product.getQuantity());
        verify(repository, never()).save(any());
    }

    @Test void invalidDtoStockIsRejectedOnEveryWritePath() {
        for (Integer quantity : new Integer[]{null, -1}) {
            ProductDto dto = new ProductDto();
            dto.setQuantity(quantity);
            assertThrows(IllegalArgumentException.class, () -> service.save(dto));
            assertThrows(IllegalArgumentException.class, () -> service.update(dto));
            assertThrows(IllegalArgumentException.class, () -> service.update(1, dto));
        }
        verifyNoInteractions(repository);
    }
}
