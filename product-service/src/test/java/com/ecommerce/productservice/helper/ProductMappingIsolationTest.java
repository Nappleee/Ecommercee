package com.ecommerce.productservice.helper;

import com.ecommerce.productservice.Dto.CategoryDto;
import com.ecommerce.productservice.Dto.ProductDto;
import com.ecommerce.productservice.entity.Category;
import com.ecommerce.productservice.entity.Product;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProductMappingIsolationTest {
    @Test
    void entityToDtoDetachesMutableCategoryAsWellAsProduct() {
        Category category = Category.builder().categoryId(7).categoryTitle("original").build();
        Product source = Product.builder().productId(1).productTitle("Keyboard")
                .quantity(2).category(category).build();

        ProductDto copy = ProductMappingHelper.map(source);
        source.setQuantity(9);
        category.setCategoryTitle("source edit");
        assertEquals(2, copy.getQuantity());
        assertEquals("original", copy.getCategoryDto().getCategoryTitle());

        copy.setProductTitle("response edit");
        copy.getCategoryDto().setCategoryTitle("response category edit");
        assertEquals("Keyboard", source.getProductTitle());
        assertEquals("source edit", category.getCategoryTitle());
    }

    @Test
    void dtoToEntityDetachesMutableCategoryAsWellAsProduct() {
        CategoryDto category = CategoryDto.builder().categoryId(7).categoryTitle("original").build();
        ProductDto source = ProductDto.builder().productId(1).productTitle("Keyboard")
                .quantity(2).categoryDto(category).build();

        Product copy = ProductMappingHelper.map(source);
        source.setQuantity(9);
        category.setCategoryTitle("source edit");
        assertEquals(2, copy.getQuantity());
        assertEquals("original", copy.getCategory().getCategoryTitle());

        copy.setProductTitle("entity edit");
        copy.getCategory().setCategoryTitle("entity category edit");
        assertEquals("Keyboard", source.getProductTitle());
        assertEquals("source edit", category.getCategoryTitle());
    }
}
