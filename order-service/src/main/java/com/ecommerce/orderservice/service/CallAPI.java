package com.ecommerce.orderservice.service;

import com.ecommerce.orderservice.dto.product.ProductDto;
import com.ecommerce.orderservice.dto.user.UserDto;
import com.ecommerce.commonlib.viewmodel.ApiResponse;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import org.springframework.web.client.RestClient;
import org.springframework.beans.factory.annotation.Value;

@Component
@RequiredArgsConstructor
public class CallAPI {
    private final RestClient.Builder restClientBuilder;

    @Value("${AUTH_SERVICE_URL:http://auth-service:8088}")
    private String authServiceUrl;

    @Value("${PRODUCT_SERVICE_URL:http://product-service:8086}")
    private String productServiceUrl;

    public UserDto receiverCurrentUserDto(String token) {
        ApiResponse<UserDto> response = restClientBuilder.baseUrl(authServiceUrl).build()
                .get()
                .uri("/api/v1/users/me")
                .header(HttpHeaders.AUTHORIZATION, token)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
        return response.data();
    }

    public UserDto receiverUserDto(Long userId, String token) {
        ApiResponse<UserDto> response = restClientBuilder.baseUrl(authServiceUrl).build()
                .get()
                .uri("/api/v1/users/{id}", userId)
                .header(HttpHeaders.AUTHORIZATION, token)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
        return response.data();
    }
    public ProductDto receiverProductDto(Integer productId) {
        return restClientBuilder.baseUrl(productServiceUrl).build()
                .get()
                .uri("/api/products/{id}", productId)
                .retrieve()
                .body(ProductDto.class);
    }

    public void decrementProductQuantity(Integer productId, Integer amount) {
        updateProductQuantity(productId, amount, "decrement");
    }

    public void incrementProductQuantity(Integer productId, Integer amount) {
        updateProductQuantity(productId, amount, "increment");
    }

    private void updateProductQuantity(Integer productId, Integer amount, String operation) {
        restClientBuilder.baseUrl(productServiceUrl).build()
                .patch()
                .uri(uriBuilder -> uriBuilder.path("/api/products/{id}/" + operation)
                        .queryParam("amount", amount)
                        .build(productId))
                .retrieve()
                .toBodilessEntity();
    }
}
