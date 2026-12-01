package com.bmsce.insurance.controller;

import com.bmsce.insurance.dto.ProductDto.*;
import com.bmsce.insurance.entity.DomainEnums.ProductCategory;
import com.bmsce.insurance.entity.DomainEnums.ProductStatus;
import com.bmsce.insurance.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public ResponseEntity<List<ProductResponse>> listProducts(
            @RequestParam(defaultValue = "false") boolean activeOnly,
            @RequestParam(required = false) ProductCategory category) {
        return ResponseEntity.ok(productService.listProducts(activeOnly, category));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProduct(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getProduct(id));
    }

    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody ProductRequest request,
                                                         Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(productService.createProduct(request, authentication.getName()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(@PathVariable Long id,
                                                         @Valid @RequestBody ProductRequest request,
                                                         Authentication authentication) {
        return ResponseEntity.ok(productService.updateProduct(id, request, authentication.getName()));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ProductResponse> updateStatus(@PathVariable Long id,
                                                        @RequestParam ProductStatus status,
                                                        Authentication authentication) {
        return ResponseEntity.ok(productService.toggleStatus(id, status, authentication.getName()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteProduct(@PathVariable Long id,
                                                             Authentication authentication) {
        String message = productService.deleteOrDeactivateProduct(id, authentication.getName());
        return ResponseEntity.ok(Map.of("message", message));
    }
}
