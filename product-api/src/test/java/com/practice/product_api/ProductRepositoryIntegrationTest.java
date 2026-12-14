package com.practice.product_api;


import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;

import static org.junit.jupiter.api.Assertions.*;
@DataJpaTest
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ProductRepositoryIntegrationTest {

    @Container
    static final MySQLContainer<?> mysql =
            new MySQLContainer<>("mysql:8.4");

    @DynamicPropertySource
    static void configureDatabase(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", mysql::getJdbcUrl);
        registry.add("spring.datasource.username", mysql::getUsername);
        registry.add("spring.datasource.password", mysql::getPassword);
        registry.add("spring.datasource.driver-class-name", mysql::getDriverClassName);

        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
    }

    @Autowired
    private ProductRepository productRepository;

    @Test
    void shouldSaveAndFindProduct() {
        // Arrange
        Product product = new Product("Laptop", 1000.0, 5);

        // Act
        Product savedProduct = productRepository.saveAndFlush(product);

        // Assert
        assertNotNull(savedProduct.getId());

        Product foundProduct = productRepository.findById(savedProduct.getId())
                .orElseThrow();

        assertEquals("Laptop", foundProduct.getName());
        assertEquals(1000.0, foundProduct.getPrice());
        assertEquals(5, foundProduct.getQuantity());
    }

    @Test
void shouldFindProductsByNameIgnoringCase() {
    // Arrange
    productRepository.save(new Product("Laptop Dell", 1000.0, 5));
    productRepository.save(new Product("Laptop Asus", 1200.0, 3));
    productRepository.save(new Product("Mouse Logitech", 50.0, 10));

    // Act
    Page<Product> result = productRepository
            .findByNameContainingIgnoreCase(
                    "laptop",
                    Pageable.unpaged()
            );

    // Assert
    assertEquals(2, result.getTotalElements());
}

@Test
void shouldReturnProductsWithPagination() {
    // Arrange
    productRepository.save(new Product("Laptop Dell", 1000.0, 5));
    productRepository.save(new Product("Laptop Asus", 1200.0, 3));
    productRepository.save(new Product("Mouse Logitech", 50.0, 10));

    // Act
    Page<Product> result = productRepository.findAll(
            PageRequest.of(0, 2) // lấy trang đầu tiên, hiển thị 2 sản phẩm
    );

    // Assert
    assertEquals(2, result.getContent().size());
    assertEquals(3, result.getTotalElements());
    assertEquals(2, result.getTotalPages());
}

/*======================Integration Test for Specification============================ */
@Test
void shouldFilterProductsByName() {
    // Arrange
    productRepository.save(new Product("Laptop Dell", 1000.0, 5));
    productRepository.save(new Product("Laptop Asus", 1200.0, 3));
    productRepository.save(new Product("Mouse Logitech", 50.0, 10));

    // Act
    Page<Product> result = productRepository.findAll(
            ProductSpecifications.withFilters("laptop", null, null),
            Pageable.unpaged()
    );

    // Assert
    assertEquals(2, result.getTotalElements());
}

@Test
void shouldFilterProductsByMaxPrice() {
    // Arrange
    productRepository.save(new Product("Laptop", 1000.0, 5));
    productRepository.save(new Product("Mouse", 50.0, 10));
    productRepository.save(new Product("Monitor", 500.0, 3));

    // Act
    Page<Product> result = productRepository.findAll(
            ProductSpecifications.withFilters(null, null, 500.0),
            Pageable.unpaged()
    );

    // Assert
    assertEquals(2, result.getTotalElements());
}

@Test
void shouldFilterProductsByNameAndPriceRange() {
    // Arrange
    productRepository.save(new Product("Laptop Dell", 1000.0, 5));
    productRepository.save(new Product("Laptop Asus", 1500.0, 3));
    productRepository.save(new Product("Laptop HP", 2000.0, 4));
    productRepository.save(new Product("Mouse Logitech", 100.0, 10));

    // Act
    Page<Product> result = productRepository.findAll(
            ProductSpecifications.withFilters("laptop", 1000.0, 1500.0),
            Pageable.unpaged()
    );

    // Assert
    assertEquals(2, result.getTotalElements());
}
}