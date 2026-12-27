package com.ecommerce.promotion.service;

import com.ecommerce.promotion.config.ServiceUrlConfig;
import com.ecommerce.promotion.model.Promotion;
import com.ecommerce.promotion.model.PromotionApply;
import com.ecommerce.promotion.model.enumeration.ApplyTo;
import com.ecommerce.promotion.repository.PromotionRepository;
import com.ecommerce.promotion.repository.PromotionUsageRepository;
import com.ecommerce.promotion.viewmodel.*;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.web.client.RestClient;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PromotionCatalogInjectionTest {
    /** A plain Java implementation, not an HTTP client or database. */
    private static class FakeCatalog implements ProductCatalogGateway {
        String operation;
        List<Long> requestedIds;
        final ProductVm product = new ProductVm(7L, "Shirt", "shirt", true, true,
                false, true, null, null);
        final CategoryGetVm category = new CategoryGetVm(8L, "Clothes", "clothes", 0L);
        final BrandVm brand = new BrandVm(9L, "Brand", "brand", true);

        public List<ProductVm> getProductByIds(List<Long> ids) {
            operation = "product"; requestedIds = ids; return List.of(product);
        }
        public List<CategoryGetVm> getCategoryByIds(List<Long> ids) {
            operation = "category"; requestedIds = ids; return List.of(category);
        }
        public List<BrandVm> getBrandByIds(List<Long> ids) {
            operation = "brand"; requestedIds = ids; return List.of(brand);
        }
    }

    @Test void promotionDetailsUseTheInjectedInterfaceForEveryCatalogType() {
        PromotionRepository repository = mock(PromotionRepository.class);
        FakeCatalog fake = new FakeCatalog();
        PromotionService service = new PromotionService(repository,
                mock(PromotionUsageRepository.class), fake);
        PromotionApply target = PromotionApply.builder()
                .productId(7L).categoryId(8L).brandId(9L).build();
        for (ApplyTo type : ApplyTo.values()) {
            Promotion promotion = Promotion.builder().id(1L).name("Sale")
                    .applyTo(type).promotionApplies(List.of(target)).build();
            when(repository.findById(1L)).thenReturn(Optional.of(promotion));
            PromotionDetailVm result = service.getPromotion(1L);
            switch (type) {
                case PRODUCT -> {
                    assertEquals("product", fake.operation);
                    assertEquals(List.of(7L), fake.requestedIds);
                    assertEquals(List.of(fake.product), result.products());
                }
                case CATEGORY -> {
                    assertEquals("category", fake.operation);
                    assertEquals(List.of(8L), fake.requestedIds);
                    assertEquals(List.of(fake.category), result.categories());
                }
                case BRAND -> {
                    assertEquals("brand", fake.operation);
                    assertEquals(List.of(9L), fake.requestedIds);
                    assertEquals(List.of(fake.brand), result.brands());
                }
            }
        }
    }

    @Test void springCanInjectTheExistingHttpImplementationThroughTheInterface() {
        try (var context = new AnnotationConfigApplicationContext()) {
            context.registerBean(PromotionRepository.class, () -> mock(PromotionRepository.class));
            context.registerBean(PromotionUsageRepository.class, () -> mock(PromotionUsageRepository.class));
            context.registerBean(RestClient.class, () -> mock(RestClient.class));
            context.registerBean(ServiceUrlConfig.class, () -> new ServiceUrlConfig("http://unused.invalid"));
            context.register(ProductService.class, PromotionService.class);
            context.refresh();
            assertSame(context.getBean(ProductService.class), context.getBean(ProductCatalogGateway.class));
            assertNotNull(context.getBean(PromotionService.class));
        }
    }
}
