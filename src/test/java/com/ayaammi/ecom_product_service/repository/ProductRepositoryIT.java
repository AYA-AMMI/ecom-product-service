package com.ayaammi.ecomproductservice.repository;

import com.ayaammi.ecomproductservice.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.mongodb.test.autoconfigure.DataMongoTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mongodb.MongoDBContainer;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataMongoTest
@Testcontainers
@TestPropertySource(properties = "spring.mongodb.auto-index-creation=true")
class ProductRepositoryIT {

    @Container
    @ServiceConnection
    static MongoDBContainer mongo = new MongoDBContainer("mongo:8.0");

    @Autowired
    private ProductRepository productRepository;

    @BeforeEach
    void setUp() {
        productRepository.deleteAll();
    }

    @Test
    void shouldRejectDuplicateSkuCodeWithUniqueIndex() {
        // given
        Product first = new Product("SKU-UNIQUE-01", "Produit 1", "Desc 1", new BigDecimal("29.99"), "Cat", LocalDateTime.now());
        Product duplicate = new Product("SKU-UNIQUE-01", "Produit 2", "Desc 2", new BigDecimal("39.99"), "Cat", LocalDateTime.now());
        productRepository.save(first);

        // when / then
        assertThrows(DuplicateKeyException.class, () -> productRepository.save(duplicate));
        assertTrue(productRepository.existsBySkuCode("SKU-UNIQUE-01"));
    }
}
