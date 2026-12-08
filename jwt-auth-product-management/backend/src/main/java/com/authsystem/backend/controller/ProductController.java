package com.authsystem.backend.controller;

import com.authsystem.backend.dto.PageResponse;
import com.authsystem.backend.dto.ProductRequest;
import com.authsystem.backend.dto.ProductResponse;

import com.authsystem.backend.service.ProductService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.net.URI;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(
            ProductService productService) {

        this.productService = productService;
    }

    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(

            @Valid @RequestBody ProductRequest request) {

        ProductResponse response = productService.createProduct(request);

        return ResponseEntity

                .created(
                        URI.create(
                                "/api/products/" + response.id()))

                .body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductById(

            @PathVariable Long id) {

        return ResponseEntity.ok(
                productService.getProductById(id));
    }

    @GetMapping
    public ResponseEntity<PageResponse<ProductResponse>> getProducts(

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "10") int size,

            @RequestParam(defaultValue = "id") String sortBy,

            @RequestParam(defaultValue = "desc") String direction,

            @RequestParam(required = false) String name,

            @RequestParam(required = false) String category,

            @RequestParam(required = false) BigDecimal minPrice,

            @RequestParam(required = false) BigDecimal maxPrice) {

        return ResponseEntity.ok(

                productService.getProducts(

                        page,

                        size,

                        sortBy,

                        direction,

                        name,

                        category,

                        minPrice,

                        maxPrice));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(

            @PathVariable Long id,

            @Valid @RequestBody ProductRequest request) {

        return ResponseEntity.ok(

                productService.updateProduct(
                        id,
                        request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(

            @PathVariable Long id) {

        productService.deleteProduct(id);

        return ResponseEntity.noContent().build();
    }
}