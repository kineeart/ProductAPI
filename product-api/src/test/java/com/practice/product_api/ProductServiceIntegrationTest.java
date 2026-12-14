package com.practice.product_api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.server.ResponseStatusException;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.springframework.data.domain.Pageable;
import static org.junit.jupiter.api.Assertions.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@SpringBootTest
@Testcontainers
class ProductServiceIntegrationTest {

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
    private ProductService productService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private InventoryTransactionRepository inventoryTransactionRepository;

    @Test
void shouldStockInSuccessfully() {
    // Arrange
    Product product = productRepository.save(
            new Product("Laptop", 1000.0, 5)
    );

    StockRequest request = new StockRequest(5);

    // Act
    ProductResponse response = productService.stockIn(
            product.getId(),
            request
    );

    // Assert: kiểm tra kết quả trả về
    assertEquals(10, response.getQuantity());

    // Assert: kiểm tra dữ liệu Product trong database
    Product updatedProduct = productRepository.findById(product.getId())
            .orElseThrow();

    assertEquals(10, updatedProduct.getQuantity());

    // Assert: kiểm tra lịch sử giao dịch
    var transactions = inventoryTransactionRepository
            .findByProduct_Id(product.getId(), Pageable.unpaged());

    assertEquals(1, transactions.getTotalElements());

    InventoryTransaction transaction = transactions.getContent().get(0);

    assertEquals(TransactionType.STOCK_IN, transaction.getType());
    assertEquals(5, transaction.getQuantity());
    assertEquals(5, transaction.getQuantityBefore());
    assertEquals(10, transaction.getQuantityAfter());
    assertEquals("Restock inventory", transaction.getReason());
    assertNotNull(transaction.getCreatedAt());
}
@Test
void shouldStockOutSuccessfully() {
    // Arrange
    Product product = productRepository.save(
            new Product("Laptop", 1000.0, 10)
    );

    StockRequest request = new StockRequest(4);

    // Act
    ProductResponse response = productService.stockOut(
            product.getId(),
            request
    );

    // Assert: kiểm tra kết quả trả về
    assertEquals(6, response.getQuantity());

    // Assert: kiểm tra tồn kho trong database
    Product updatedProduct = productRepository.findById(product.getId())
            .orElseThrow();

    assertEquals(6, updatedProduct.getQuantity());

    // Assert: kiểm tra lịch sử giao dịch
    var transactions = inventoryTransactionRepository
            .findByProduct_Id(product.getId(), Pageable.unpaged());

    assertEquals(1, transactions.getTotalElements());

    InventoryTransaction transaction = transactions.getContent().get(0);

    assertEquals(TransactionType.STOCK_OUT, transaction.getType());
    assertEquals(4, transaction.getQuantity());
    assertEquals(10, transaction.getQuantityBefore());
    assertEquals(6, transaction.getQuantityAfter());
    assertEquals("Export inventory", transaction.getReason());
    assertNotNull(transaction.getCreatedAt());
}

@Test
void shouldRejectStockOutWhenInsufficientStock() {
    // Arrange
    Product product = productRepository.save(
            new Product("Laptop", 1000.0, 5)
    );

    StockRequest request = new StockRequest(10);

    // Act & Assert
    ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> productService.stockOut(product.getId(), request)
    );

    assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

    // Assert: tồn kho không thay đổi
    Product updatedProduct = productRepository.findById(product.getId())
            .orElseThrow();

    assertEquals(5, updatedProduct.getQuantity());

    // Assert: không phát sinh lịch sử giao dịch
    var transactions = inventoryTransactionRepository
            .findByProduct_Id(product.getId(), Pageable.unpaged());

    assertEquals(0, transactions.getTotalElements());
}

@Test
void shouldRejectStockInWhenProductNotFound() {
    // Arrange
    Long nonExistentProductId = 999999L;
    StockRequest request = new StockRequest(5);

    // Act & Assert
    ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> productService.stockIn(nonExistentProductId, request)
    );

    assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

    // Assert: không có lịch sử giao dịch
    var transactions = inventoryTransactionRepository
            .findByProduct_Id(nonExistentProductId, Pageable.unpaged());

    assertEquals(0, transactions.getTotalElements());
}

@Test
void shouldRejectStockOutWhenProductNotFound() {
    // Arrange
    Long nonExistentProductId = 999999L;
    StockRequest request = new StockRequest(5);

    // Act & Assert
    ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> productService.stockOut(nonExistentProductId, request)
    );

    assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

    // Assert: không có lịch sử giao dịch
    var transactions = inventoryTransactionRepository
            .findByProduct_Id(nonExistentProductId, Pageable.unpaged());

    assertEquals(0, transactions.getTotalElements());
}
}