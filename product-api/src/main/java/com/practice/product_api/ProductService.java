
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

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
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

    Product product = productRepository.findByIdWithLock(id)
        .orElseThrow(() -> new ResponseStatusException(
            HttpStatus.NOT_FOUND, "Product not found"
        ));

    int currentQuantity = product.getQuantity();
    int importQuantity = request.getQuantity();

    if (currentQuantity > 1000 - importQuantity) {
        throw new ResponseStatusException(
            HttpStatus.BAD_REQUEST,
            "Stock quantity exceeds maximum limit"
        );
    }

    product.setQuantity(currentQuantity + importQuantity);
    Product productSave = productRepository.save(product);
    return toResponse(productSave);
}

@Transactional
public ProductResponse stockOut(Long id, StockRequest request) {

    Product product = productRepository.findByIdWithLock(id)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Product not found"
            ));

    int currentStock = product.getQuantity();
    int requestOut = request.getQuantity();

    // Validate maximum export quantity
    if (requestOut > 999) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Maximum export quantity is 999"
        );
    }

    // Check available stock
    if (requestOut > currentStock) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Insufficient stock available"
        );
    }

    // Update stock
    product.setQuantity(currentStock - requestOut);

    return toResponse(product);
}

}
