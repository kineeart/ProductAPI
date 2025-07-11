
package com.practice.product_api;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
public class ProductService {

    private final ProductRepository productRepository;
private final InventoryTransactionRepository inventoryTransactionRepository;

    public ProductService(ProductRepository productRepository, InventoryTransactionRepository inventoryTransactionRepository) {
        this.productRepository = productRepository;
        this.inventoryTransactionRepository = inventoryTransactionRepository;
    }

    public Page<ProductResponse> getAllProducts(Pageable pageable) {
        return productRepository.findAll(pageable).map(this::toResponse);
    }

    public ProductResponse getProductById(Long id) {
        Product product =  productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found"
                ));
                return  toResponse(product);
    }

    public  ProductResponse createProduct(CreateProductRequest request) {
        Product product = new Product(
                request.getName(),
                request.getPrice(),
                request.getQuantity()
        );
        Product saveProduct= productRepository.save(product);

        return toResponse(saveProduct);
    }

    public ProductResponse updateProduct(Long id, UpdateProductRequest request) {
        Product product =  productRepository.findById(id).orElseThrow(()-> 
        new ResponseStatusException(HttpStatus.NOT_FOUND,"Product not found"));

        product.setName(request.getName());
        product.setPrice(request.getPrice());
        product.setQuantity(request.getQuantity());
Product saveProduct = productRepository.save(product);
        return toResponse(saveProduct);
    }

    public void deleteProduct(Long id) {
        Product product =  productRepository.findById(id).orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND,"Product not found"));
        productRepository.delete(product);
    }
    private ProductResponse toResponse(Product product) {
    return new ProductResponse(
            product.getId(),
            product.getName(),
            product.getPrice(),
            product.getQuantity()
    );
}

public Page<ProductResponse> searchProducts(String name, Pageable pageable)
{
    return productRepository.findByNameContainingIgnoreCase(name, pageable).map(this::toResponse);
}

public Page<ProductResponse> searchProducts(
        String name,
        Double minPrice,
        Double maxPrice,
        Pageable pageable
) {
    if (minPrice != null
            && maxPrice != null
            && minPrice > maxPrice) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Minimum price must not exceed maximum price"
        );
    }

    return productRepository.findAll(
            ProductSpecifications.withFilters(name,minPrice,maxPrice),pageable
    ).map(this::toResponse);
}




@Transactional
public ProductResponse stockIn(Long id, StockRequest request) {

    // 1. Find product with pessimistic lock
    Product product = productRepository.findByIdWithLock(id)
        .orElseThrow(() -> new ResponseStatusException(
            HttpStatus.NOT_FOUND, "Product not found"));

    // 2. Get current stock
    int quantityBefore = product.getQuantity();
    int importQuantity = request.getQuantity();

    // 3. Calculate new stock
    int quantityAfter = quantityBefore + importQuantity;

    // 4. Update product stock
    product.setQuantity(quantityAfter);

    // 5. Create inventory transaction
    InventoryTransaction transaction = new InventoryTransaction(
        product,
        TransactionType.STOCK_IN,
        importQuantity,
        quantityBefore,
        quantityAfter,
        null,
        "Restock inventory"
    );

    // 6. Save transaction history
    inventoryTransactionRepository.save(transaction);

    // 7. Return updated product
    return toResponse(product);
}
@Transactional
public ProductResponse stockOut(Long id, StockRequest request) {

    // 1. Find product with pessimistic lock
    Product product = productRepository.findByIdWithLock(id)
        .orElseThrow(() -> new ResponseStatusException(
            HttpStatus.NOT_FOUND, "Product not found"));

    // 2. Get current stock
    int quantityBefore = product.getQuantity();
    int exportQuantity = request.getQuantity();

    // 3. Validate export quantity
    if (exportQuantity <= 0) {
        throw new ResponseStatusException(
            HttpStatus.BAD_REQUEST,
            "Export quantity must be greater than 0");
    }

    // 4. Check available stock
    if (exportQuantity > quantityBefore) {
        throw new ResponseStatusException(
            HttpStatus.BAD_REQUEST,
            "Insufficient stock available");
    }

    // 5. Calculate remaining stock
    int quantityAfter = quantityBefore - exportQuantity;

    // 6. Update product
    product.setQuantity(quantityAfter);

    // 7. Create transaction history
    InventoryTransaction transaction = new InventoryTransaction(
        product,
        TransactionType.STOCK_OUT,
        exportQuantity,
        quantityBefore,
        quantityAfter,
        null,
        "Export inventory"
    );

    // 8. Save transaction history
    inventoryTransactionRepository.save(transaction);

    // 9. Return updated product
    return toResponse(product);
}

public Page<InventoryTransactionResponse> getProductTransactions(Long productId,TransactionType type, Pageable pageable)
{
    if(!productRepository.existsById(productId))
    {
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found");
    }
    Page<InventoryTransaction> transactionpage;
    if(type != null)
    {
 transactionpage = inventoryTransactionRepository.findByProduct_IdAndType(productId,type, pageable);
    }
    else{
     transactionpage = inventoryTransactionRepository.findByProduct_Id(productId, pageable);

    }
    return transactionpage.map(InventoryTransactionResponse::new);
}

}
