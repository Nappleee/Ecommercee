package com.ecommerce.promotion.service;

import com.ecommerce.promotion.viewmodel.BrandVm;
import com.ecommerce.promotion.viewmodel.CategoryGetVm;
import com.ecommerce.promotion.viewmodel.ProductVm;
import java.util.List;

/** Catalog lookup operations required when displaying promotion details. */
public interface ProductCatalogGateway {
    List<ProductVm> getProductByIds(List<Long> ids);

    List<CategoryGetVm> getCategoryByIds(List<Long> ids);

    List<BrandVm> getBrandByIds(List<Long> ids);
}
