package com.practice.product_api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.anyLong;
import java.util.List;
import java.util.Optional;

import javax.crypto.AEADBadTagException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private InventoryTransactionRepository inventoryTransactionRepository;

    @InjectMocks
    private ProductService productService;

    private Product product;

    @BeforeEach
    void setUp() {
        product = new Product("Laptop", 1000.0, 5);
    }

    @Test
    void getProductById_whenProductExists_returnsProductResponse() {
        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        ProductResponse response =
                productService.getProductById(1L);

        assertNotNull(response);
        assertEquals("Laptop", response.getName());
        assertEquals(1000.0, response.getPrice());
        assertEquals(5, response.getQuantity());

        verify(productRepository).findById(1L);
    }

    @Test
    void getProductById_whenProductDoesNotExist_throwsNotFound() {
        when(productRepository.findById(99L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> productService.getProductById(99L)
        );

        assertEquals(
                HttpStatus.NOT_FOUND,
                exception.getStatusCode()
        );
    }

    @Test
    void searchProducts_withValidFilters_returnsProductPage() {
        Pageable pageable = PageRequest.of(0, 5);

        Page<Product> productPage = new PageImpl<>(
                List.of(product),
                pageable,
                1
        );

        when(productRepository.findAll(
                any(Specification.class),
                eq(pageable)
        )).thenReturn(productPage);

        Page<ProductResponse> result =
                productService.searchProducts(
                        "lap",
                        100.0,
                        2000.0,
                        pageable
                );

        assertEquals(1, result.getTotalElements());
        assertEquals("Laptop", result.getContent().get(0).getName());

        verify(productRepository).findAll(
                any(Specification.class),
                eq(pageable)
        );
    }

    @Test
    void searchProducts_whenMinimumPriceExceedsMaximumPrice_throwsBadRequest() {
        Pageable pageable = PageRequest.of(0, 5);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> productService.searchProducts(
                        "lap",
                        2000.0,
                        100.0,
                        pageable
                )
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );
    }
	@Test 
        void deleteProduct_whenProductExists_deletesProduct()
	{
		when(productRepository.findById(1L)).thenReturn(Optional.of(product));
		productService.deleteProduct(1L);
		verify(productRepository).findById(1L);
		verify(productRepository).delete(product);
	}

        @Test
    void createProduct_whenValidRequest_returnsProductResponse()
    {
       CreateProductRequest request = new CreateProductRequest("Mouse", 100.0, 10);
       when(productRepository.save(any(Product.class)))
       .thenAnswer(invocation ->{
        Product saveProduct = invocation.getArgument(0);
        return saveProduct;
       });

        ProductResponse response = productService.createProduct(request);
        assertNotNull(response);
        assertEquals("Mouse", response.getName());
        assertEquals(100.0, response.getPrice());
        assertEquals(10, response.getQuantity());
        verify(productRepository).save(any(Product.class));
    }

    @Test
void updateProduct_whenProductExists_updatesProduct()
{
        Product exProduct = new Product("Mouse", 50.0, 10);
        UpdateProductRequest request = new UpdateProductRequest("Keyboard", 1500.0 ,5);

        when(productRepository.findById(1L)).thenReturn(Optional.of(exProduct));
        when(productRepository.save(any(Product.class))). thenAnswer(
                invocation -> invocation.getArgument(0));
        ProductResponse response  = productService.updateProduct(1L, request);

        assertNotNull(response);
        assertEquals("Keyboard", response.getName());
        assertEquals(1500.0, response.getPrice());
        assertEquals(5, response.getQuantity());

        verify(productRepository).findById(1L);
        verify(productRepository).save(exProduct);
}
/*=====================Unit Test for Stock In================================== */

@Test
void stockIn_whenProductExists_updatesQuantityAndSavesTransaction() {
    StockRequest request = new StockRequest(5);

    when(productRepository.findByIdWithLock(1L))
            .thenReturn(Optional.of(product));

    ProductResponse response = productService.stockIn(1L, request);

    assertEquals(10, response.getQuantity());
    assertEquals(10, product.getQuantity());

    ArgumentCaptor<InventoryTransaction> captor =
            ArgumentCaptor.forClass(InventoryTransaction.class);

    verify(inventoryTransactionRepository).save(captor.capture());

    InventoryTransaction transaction = captor.getValue();

    assertEquals(TransactionType.STOCK_IN, transaction.getType());
    assertEquals(5, transaction.getQuantity());
    assertEquals(5, transaction.getQuantityBefore());
    assertEquals(10, transaction.getQuantityAfter());
    assertEquals(product, transaction.getProduct());

    verify(productRepository).findByIdWithLock(1L);
}
@Test
void stockIn_whenProductDoesNotExist_throwsNotFound() {
    StockRequest request = new StockRequest(5);

    when(productRepository.findByIdWithLock(99L))
            .thenReturn(Optional.empty());

    ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> productService.stockIn(99L, request)
    );

    assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

    verify(inventoryTransactionRepository, never())
            .save(any(InventoryTransaction.class));
}
/*=====================Unit Test for Stock Out================================== */
@Test
void stockOut_whenSufficientStock_updatesQuantityAndSavesTransaction() {
    StockRequest request = new StockRequest(3);

    when(productRepository.findByIdWithLock(1L))
            .thenReturn(Optional.of(product));

    ProductResponse response = productService.stockOut(1L, request);

    assertEquals(2, response.getQuantity());
    assertEquals(2, product.getQuantity());

    ArgumentCaptor<InventoryTransaction> captor =
            ArgumentCaptor.forClass(InventoryTransaction.class);

    verify(inventoryTransactionRepository).save(captor.capture());

    InventoryTransaction transaction = captor.getValue();

    assertEquals(TransactionType.STOCK_OUT, transaction.getType());
    assertEquals(3, transaction.getQuantity());
    assertEquals(5, transaction.getQuantityBefore());
    assertEquals(2, transaction.getQuantityAfter());
    assertEquals(product, transaction.getProduct());
}

@Test
void stockOut_whenInsufficientStock_throwsBadRequest() {
    StockRequest request = new StockRequest(10);

    when(productRepository.findByIdWithLock(1L))
            .thenReturn(Optional.of(product));

    ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> productService.stockOut(1L, request)
    );

    assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

    // Số lượng tồn kho không được thay đổi
    assertEquals(5, product.getQuantity());

    // Không được lưu transaction thất bại
    verify(inventoryTransactionRepository, never())
            .save(any(InventoryTransaction.class));
}
@Test
void stockOut_whenQuantityIsZero_throwsBadRequest() {
    StockRequest request = new StockRequest(0);

    when(productRepository.findByIdWithLock(1L))
            .thenReturn(Optional.of(product));

    ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> productService.stockOut(1L, request)
    );

    assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

    assertEquals(5, product.getQuantity());

    verify(inventoryTransactionRepository, never())
            .save(any(InventoryTransaction.class));
}
@Test
void stockOut_whenProductDoesNotExist_throwsNotFound() {
    StockRequest request = new StockRequest(3);

    when(productRepository.findByIdWithLock(99L))
            .thenReturn(Optional.empty());

    ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> productService.stockOut(99L, request)
    );

    assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

    verify(inventoryTransactionRepository, never())
            .save(any(InventoryTransaction.class));
}

/*=====================Unit Test for Product and History ===============*/
@Test
void getAllProducts_returnsProductPage() {
    Pageable pageable = PageRequest.of(0, 5);

    Page<Product> productPage = new PageImpl<>(
            List.of(product),
            pageable,
            1
    );

    when(productRepository.findAll(pageable))
            .thenReturn(productPage);

    Page<ProductResponse> result =
            productService.getAllProducts(pageable);

    assertEquals(1, result.getTotalElements());
    assertEquals("Laptop", result.getContent().get(0).getName());
    assertEquals(1000.0, result.getContent().get(0).getPrice());
    assertEquals(5, result.getContent().get(0).getQuantity());

    verify(productRepository).findAll(pageable);
}

@Test
void getProductTransactions_whenTypeProvided_returnsFilteredTransactions() {
    Pageable pageable = PageRequest.of(0, 5);

    when(productRepository.existsById(1L))
            .thenReturn(true);

    when(inventoryTransactionRepository
            .findByProduct_IdAndType(1L, TransactionType.STOCK_IN, pageable))
            .thenReturn(Page.empty(pageable));

    Page<InventoryTransactionResponse> result =
            productService.getProductTransactions(
                    1L,
                    TransactionType.STOCK_IN,
                    pageable
            );

    assertNotNull(result);
    assertEquals(0, result.getTotalElements());

    verify(productRepository).existsById(1L);

    verify(inventoryTransactionRepository)
            .findByProduct_IdAndType(
                    1L,
                    TransactionType.STOCK_IN,
                    pageable
            );

    verify(inventoryTransactionRepository, never())
            .findByProduct_Id(anyLong(), any(Pageable.class));
}

@Test
void getProductTransactions_whenTypeIsNull_returnsAllTransactions() {
    Pageable pageable = PageRequest.of(0, 5);

    when(productRepository.existsById(1L))
            .thenReturn(true);

    when(inventoryTransactionRepository
            .findByProduct_Id(1L, pageable))
            .thenReturn(Page.empty(pageable));

    Page<InventoryTransactionResponse> result =
            productService.getProductTransactions(
                    1L,
                    null,
                    pageable
            );

    assertNotNull(result);
    assertEquals(0, result.getTotalElements());

    verify(inventoryTransactionRepository)
            .findByProduct_Id(1L, pageable);

    verify(inventoryTransactionRepository, never())
            .findByProduct_IdAndType(
                    anyLong(),
                    any(TransactionType.class),
                    any(Pageable.class)
            );
}

@Test
void getProductTransactions_whenProductDoesNotExist_throwsNotFound() {
    Pageable pageable = PageRequest.of(0, 5);

    when(productRepository.existsById(99L))
            .thenReturn(false);

    ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> productService.getProductTransactions(
                    99L,
                    null,
                    pageable
            )
    );

    assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

    verify(inventoryTransactionRepository, never())
            .findByProduct_Id(anyLong(), any(Pageable.class));

    verify(inventoryTransactionRepository, never())
            .findByProduct_IdAndType(
                    anyLong(),
                    any(TransactionType.class),
                    any(Pageable.class)
            );
}

}