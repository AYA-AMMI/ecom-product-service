package com.ayaammi.ecom_product_service.service;

import com.ayaammi.ecom_product_service.dto.ProductRequest;
import com.ayaammi.ecom_product_service.dto.ProductResponse;
import com.ayaammi.ecom_product_service.exception.DuplicateSkuCodeException;
import com.ayaammi.ecom_product_service.exception.ProductNotFoundException;
import com.ayaammi.ecom_product_service.model.Product;
import com.ayaammi.ecom_product_service.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public ProductResponse createProduct(ProductRequest request) {
        if (productRepository.existsBySkuCode(request.skuCode())) {
            throw new DuplicateSkuCodeException(request.skuCode());
        }
        Product product = new Product(
                request.skuCode(),
                request.name(),
                request.description(),
                request.price(),
                request.category(),
                LocalDateTime.now()
        );
        return toResponse(productRepository.save(product));
    }

    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public ProductResponse getProductById(String id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        return toResponse(product);
    }

    public ProductResponse updateProduct(String id, ProductRequest request) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        if (productRepository.existsBySkuCodeAndIdNot(request.skuCode(), id)) {
            throw new DuplicateSkuCodeException(request.skuCode());
        }
        existing.setSkuCode(request.skuCode());
        existing.setName(request.name());
        existing.setDescription(request.description());
        existing.setPrice(request.price());
        existing.setCategory(request.category());
        return toResponse(productRepository.save(existing));
    }

    public void deleteProduct(String id) {
        if (!productRepository.existsById(id)) {
            throw new ProductNotFoundException(id);
        }
        productRepository.deleteById(id);
    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getSkuCode(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getCategory(),
                product.getCreatedAt()
        );
    }
}