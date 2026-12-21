
package com.practice.product_api;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PutMapping;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@Valid
@RequestMapping("/api/products")

public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/api/products")
    public Page<ProductResponse> getProducts(
            @PageableDefault (size = 5, sort = "id", direction = Sort.Direction.ASC) Pageable pageable)
            {
                return productService.getAllProducts(pageable);
            }
      
    

    @GetMapping("/api/products/{id}")
    public ProductResponse getProductById(@PathVariable Long id) {
        return productService.getProductById(id);
    }
 
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/api/products")
    public ProductResponse createProduct(@Valid @RequestBody CreateProductRequest request)
    {
        return productService.createProduct(request);
    }
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/api/products/{id}")
    public ProductResponse updateProduct(@PathVariable Long id,@Valid  @RequestBody UpdateProductRequest request) {
    
        return productService.updateProduct(id, request);
    }
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping ("/api/products/{id}")
    public void deleteProduct(@PathVariable  Long id)
    {
productService.deleteProduct(id);
    }

@GetMapping("/api/products/search")
public Page<ProductResponse> searchProducts(
        @RequestParam(required = false) String name,
        @RequestParam(required = false) Double minPrice,
        @RequestParam(required = false) Double maxPrice,
        Pageable pageable
) {
    return productService.searchProducts(
            name,
            minPrice,
            maxPrice,
            pageable
    );
}
@PostMapping("/api/products/{id}/stock-in")
public ProductResponse stockIn(@PathVariable Long id, @RequestBody StockRequest request) {
    return productService.stockIn(id, request);
}


@PostMapping("/api/products/{id}/stock-out")
public ProductResponse stockOut(@PathVariable Long id, @RequestBody StockRequest request) {
    return productService.stockOut(id, request);
}


@GetMapping("/{id}/transactions")
public PageResponse<InventoryTransactionResponse> getProductTransactions(
        @PathVariable Long id,
        @RequestParam(required = false) TransactionType type,
        Pageable pageable) {

    Page<InventoryTransactionResponse> result =
        productService.getProductTransactions(id, type, pageable);

    return new PageResponse<>(result);
}


}
  