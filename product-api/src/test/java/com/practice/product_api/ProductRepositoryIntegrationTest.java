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
class ProductRepositoryIntegrationTest
{
    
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
void shouldSaveAndFindProduct()
{
    Product product = new Product("Laptop", 100.0, 5);

    Product saveProduct = productRepository.saveAndFlush(product);

    assertNotNull(saveProduct.getId());

    Product foundProduct = productRepository.findById(saveProduct.getId()).orElseThrow();
    assertEquals("laptop", foundProduct.getName());
    assertEquals(100.0, foundProduct.getPrice());
    assertEquals(5, foundProduct.getQuantity());
}

@Test
void shouldfindByNameContainingIgnoreCase()
{
productRepository.save(new Product("Laptop A", 100.0, 5));
productRepository.save(new Product("laptop B", 50.0, 10));
productRepository.save(new Product("mouse", 50.0, 10));

Page<Product> result = productRepository.findByNameContainingIgnoreCase("Laptop", Pageable.unpaged());

assertEquals(2, result.getTotalElements());
}

void  shouldReturnProductsWithPagination()
{
    productRepository.save(new Product("Laptop A", 100.0, 5));
productRepository.save(new Product("laptop B", 50.0, 10));
productRepository.save(new Product("mouse", 50.0, 10));
Page<Product> result = productRepository.findAll(PageRequest.of(0,2));

assertEquals(3, result.getTotalElements());
assertEquals(2, result.getTotalPages());
assertEquals(2, result.getContent().size());
}

}


