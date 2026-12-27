package com.ecommerce.promotion.service;

import com.ecommerce.promotion.exception.BadRequestException;
import com.ecommerce.promotion.model.Promotion;
import com.ecommerce.promotion.model.enumeration.ApplyTo;
import com.ecommerce.promotion.repository.PromotionRepository;
import com.ecommerce.promotion.repository.PromotionUsageRepository;
import com.ecommerce.promotion.viewmodel.PromotionPostVm;
import com.ecommerce.promotion.viewmodel.PromotionPutVm;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PromotionDateValidationTest {
    @Test void invalidDatesAreRejectedForCreateAndUpdateBeforeRepositoryAccess() {
        var repository = mock(PromotionRepository.class);
        var service = new PromotionService(repository, mock(PromotionUsageRepository.class),
                mock(ProductCatalogGateway.class));
        Date[][] cases = {{null, new Date(2)}, {new Date(1), null}, {new Date(2), new Date(1)}};
        for (Date[] dates : cases) {
            var create = PromotionPostVm.builder().startDate(dates[0]).endDate(dates[1]).build();
            var update = PromotionPutVm.builder().id(1L).startDate(dates[0]).endDate(dates[1]).build();
            assertThrows(BadRequestException.class, () -> service.createPromotion(create));
            assertThrows(BadRequestException.class, () -> service.updatePromotion(update));
        }
        verifyNoInteractions(repository);
    }

    @Test void failedUpdatePreservesStateAndEqualDatesRemainAllowed() {
        var repository = mock(PromotionRepository.class);
        var service = new PromotionService(repository, mock(PromotionUsageRepository.class),
                mock(ProductCatalogGateway.class));
        var promotion = Promotion.builder().id(1L).name("Original")
                .startDate(new Date(1).toInstant()).endDate(new Date(2).toInstant()).build();
        when(repository.findById(1L)).thenReturn(Optional.of(promotion));
        when(repository.save(any())).thenAnswer(call -> call.getArgument(0));
        var update = PromotionPutVm.builder().id(1L).name("Changed").applyTo(ApplyTo.PRODUCT)
                .productIds(List.of(7L)).startDate(new Date(5)).endDate(new Date(4)).build();
        assertThrows(BadRequestException.class, () -> service.updatePromotion(update));
        assertEquals("Original", promotion.getName());
        assertEquals(new Date(1).toInstant(), promotion.getStartDate());
        verify(repository, never()).save(any());
        update.setEndDate(new Date(5));
        assertEquals("Changed", service.updatePromotion(update).name());
        verify(repository).save(promotion);
    }
}
