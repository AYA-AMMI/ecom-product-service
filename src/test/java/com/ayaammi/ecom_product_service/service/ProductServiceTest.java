package com.ayaammi.ecomproductservice.service;

import com.ayaammi.ecomproductservice.dto.ProductRequest;
import com.ayaammi.ecomproductservice.dto.ProductResponse;
import com.ayaammi.ecomproductservice.exception.DuplicateSkuCodeException;
import com.ayaammi.ecomproductservice.exception.ProductNotFoundException;
import com.ayaammi.ecomproductservice.model.Product;
import com.ayaammi.ecomproductservice.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void shouldCreateProductWhenSkuIsUnique() {
        // given
        ProductRequest request = new ProductRequest("CLAV-001", "Clavier", "Mécanique", new BigDecimal("79.90"), "Periph");
        when(productRepository.existsBySkuCode("CLAV-001")).thenReturn(false);
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> {
            Product p = invocation.getArgument(0);
            p.setId("prod-123");
            return p;
        });

        // when
        ProductResponse response = productService.createProduct(request);

        // then
        assertEquals("prod-123", response.id());
        assertEquals("CLAV-001", response.skuCode());
        assertEquals(new BigDecimal("79.90"), response.price());
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void shouldThrowDuplicateSkuCodeExceptionWhenSkuAlreadyExists() {
        // given
        ProductRequest request = new ProductRequest("CLAV-001", "Clavier", "Mécanique", new BigDecimal("79.90"), "Periph");
        when(productRepository.existsBySkuCode("CLAV-001")).thenReturn(true);

        // when / then
        assertThrows(DuplicateSkuCodeException.class, () -> productService.createProduct(request));
        verify(productRepository, never()).save(any());
    }

    @Test
    void shouldThrowProductNotFoundExceptionWhenIdDoesNotExist() {
        // given
        when(productRepository.findById("unknown-id")).thenReturn(Optional.empty());

        // when / then
        assertThrows(ProductNotFoundException.class, () -> productService.getProductById("unknown-id"));
    }

    @Test
    void shouldUpdateProductWhenValid() {
        // given
        Product existing = new Product("CLAV-001", "Ancien nom", "Desc", new BigDecimal("50.00"), "Periph", LocalDateTime.now());
        existing.setId("prod-123");
        ProductRequest updateRequest = new ProductRequest("CLAV-001", "Nouveau nom", "Desc 2", new BigDecimal("65.00"), "Periph");

        when(productRepository.findById("prod-123")).thenReturn(Optional.of(existing));
        when(productRepository.existsBySkuCodeAndIdNot("CLAV-001", "prod-123")).thenReturn(false);
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // when
        ProductResponse response = productService.updateProduct("prod-123", updateRequest);

        // then
        assertEquals("Nouveau nom", response.name());
        assertEquals(new BigDecimal("65.00"), response.price());
    }
}
