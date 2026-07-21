package com.tms.springbootconfigexample.web;

import com.tms.springbootconfigexample.dto.ProductDto;
import com.tms.springbootconfigexample.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * PHASE 5 (stateless) + CACHING + OPEN-API, all visible from one entry
 * point. This controller holds no fields besides its injected service - one
 * shared instance safely serves every concurrent request (see
 * profile/StatelessVsStatefulDemo.java for why that matters). All actual
 * work, including the caching behaviour, lives in ProductService - keeping
 * controllers thin and pushing caching decisions down to the service layer
 * is the conventional split.
 *
 * The {@code @Tag}/{@code @Operation} annotations are optional springdoc
 * hints that only enrich the generated OpenAPI doc (nicer grouping /
 * descriptions in Swagger UI) - springdoc would still document every
 * endpoint below correctly without them, purely from the method
 * signatures and DTOs.
 */
@Tag(name = "Products", description = "Backs the caching (Phase 5) and MapStruct demos")
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @Operation(summary = "Fetch a product - served from cache after the first call")
    @GetMapping("/{id}")
    public ProductDto getProduct(@PathVariable Long id) {
        return productService.getProduct(id);
    }

    @Operation(summary = "List all products - not cached, see ProductService.listProducts() for why")
    @GetMapping
    public List<ProductDto> listProducts() {
        return productService.listProducts();
    }

    @Operation(summary = "Create a product - populates the cache via @CachePut")
    @PostMapping
    public ResponseEntity<ProductDto> createProduct(@RequestBody ProductDto newProduct) {
        ProductDto created = productService.createProduct(newProduct);
        return ResponseEntity.created(URI.create("/api/products/" + created.id())).body(created);
    }

    @Operation(summary = "Update a product - refreshes the cache entry via @CachePut")
    @PutMapping("/{id}")
    public ProductDto updateProduct(@PathVariable Long id, @RequestBody ProductDto changes) {
        return productService.updateProduct(id, changes);
    }

    @Operation(summary = "Delete a product - evicts its cache entry via @CacheEvict")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Wipe the whole products cache via @CacheEvict(allEntries = true)")
    @DeleteMapping("/cache")
    public ResponseEntity<Void> evictCache() {
        productService.evictAllProducts();
        return ResponseEntity.noContent().build();
    }

    // Not part of the caching/config curriculum this project is built around -
    // included only so "GET a deleted/unknown id" returns a clean 404 instead
    // of a raw 500, which would otherwise make the cache-eviction demo above
    // look broken when you try it by hand.
    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(IllegalArgumentException.class)
    public String handleNotFound(IllegalArgumentException ex) {
        return ex.getMessage();
    }
}
