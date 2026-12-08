package com.authsystem.backend.service;

import com.authsystem.backend.dto.PageResponse;
import com.authsystem.backend.dto.ProductRequest;
import com.authsystem.backend.dto.ProductResponse;

import com.authsystem.backend.entity.Product;

import com.authsystem.backend.exception.ProductNotFoundException;

import com.authsystem.backend.repository.ProductRepository;

import com.authsystem.backend.specification.ProductSpecification;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id",
            "name",
            "category",
            "price",
            "quantity",
            "createdAt",
            "updatedAt");

    private final ProductRepository productRepository;

    public ProductService(
            ProductRepository productRepository) {

        this.productRepository = productRepository;
    }

    // CREATE PRODUCT

    @Transactional
    public ProductResponse createProduct(
            ProductRequest request) {

        Product product = new Product(

                request.name().trim(),

                request.description(),

                request.category().trim(),

                request.price(),

                request.quantity());

        Product savedProduct = productRepository.saveAndFlush(product);

        return toResponse(savedProduct);
    }

    // GET PRODUCT BY ID

    public ProductResponse getProductById(Long id) {

        Product product = findProduct(id);

        return toResponse(product);
    }

    // GET ALL PRODUCTS WITH PAGINATION,
    // SORTING AND FILTERING

    public PageResponse<ProductResponse> getProducts(

            int page,

            int size,

            String sortBy,

            String direction,

            String name,

            String category,

            BigDecimal minPrice,

            BigDecimal maxPrice) {

        validateQueryParameters(
                page,
                size,
                sortBy,
                direction,
                minPrice,
                maxPrice);

        Sort sort = Sort.by(
                Sort.Direction.fromString(direction),
                sortBy);

        if (!"id".equals(sortBy)) {

            sort = sort.and(
                    Sort.by(Sort.Direction.ASC, "id"));
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                sort);

        Page<ProductResponse> productPage = productRepository.findAll(

                ProductSpecification.filter(
                        name,
                        category,
                        minPrice,
                        maxPrice),

                pageable

        ).map(this::toResponse);

        return new PageResponse<>(

                productPage.getContent(),

                productPage.getNumber(),

                productPage.getSize(),

                productPage.getTotalElements(),

                productPage.getTotalPages(),

                productPage.isFirst(),

                productPage.isLast());
    }

    // UPDATE PRODUCT

    @Transactional
    public ProductResponse updateProduct(
            Long id,
            ProductRequest request) {

        Product product = findProduct(id);

        product.update(

                request.name().trim(),

                request.description(),

                request.category().trim(),

                request.price(),

                request.quantity());

        productRepository.flush();

        return toResponse(product);
    }

    // DELETE PRODUCT

    @Transactional
    public void deleteProduct(Long id) {

        Product product = findProduct(id);

        productRepository.delete(product);
    }

    // INTERNAL PRODUCT LOOKUP

    private Product findProduct(Long id) {

        return productRepository.findById(id)

                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    // ENTITY TO DTO MAPPING

    private ProductResponse toResponse(Product product) {

        return new ProductResponse(

                product.getId(),

                product.getName(),

                product.getDescription(),

                product.getCategory(),

                product.getPrice(),

                product.getQuantity(),

                product.getCreatedAt(),

                product.getUpdatedAt());
    }

    // QUERY PARAMETER VALIDATION

    private void validateQueryParameters(

            int page,

            int size,

            String sortBy,

            String direction,

            BigDecimal minPrice,

            BigDecimal maxPrice) {

        if (page < 0) {

            throw new IllegalArgumentException(
                    "Page number cannot be negative");
        }

        if (size < 1 || size > 100) {

            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100");
        }

        if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {

            throw new IllegalArgumentException(
                    "Invalid sorting field: " + sortBy);
        }

        if (!"asc".equalsIgnoreCase(direction)
                && !"desc".equalsIgnoreCase(direction)) {

            throw new IllegalArgumentException(
                    "Sort direction must be asc or desc");
        }

        if (minPrice != null && minPrice.signum() < 0) {

            throw new IllegalArgumentException(
                    "Minimum price cannot be negative");
        }

        if (maxPrice != null && maxPrice.signum() < 0) {

            throw new IllegalArgumentException(
                    "Maximum price cannot be negative");
        }

        if (minPrice != null
                && maxPrice != null
                && minPrice.compareTo(maxPrice) > 0) {

            throw new IllegalArgumentException(
                    "Minimum price cannot exceed maximum price");
        }
    }
}