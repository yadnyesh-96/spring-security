package com.authsystem.backend.specification;

import com.authsystem.backend.entity.Product;

import jakarta.persistence.criteria.Predicate;

import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class ProductSpecification {

    private ProductSpecification() {
    }

    public static Specification<Product> filter(

            String name,

            String category,

            BigDecimal minPrice,

            BigDecimal maxPrice) {

        return (root, query, criteriaBuilder) -> {

            List<Predicate> predicates =
                    new ArrayList<>();

            if (name != null && !name.isBlank()) {

                String search = escapeLike(
                        name.trim().toLowerCase(Locale.ROOT)
                );

                predicates.add(

                    criteriaBuilder.like(

                        criteriaBuilder.lower(
                                root.get("name")
                        ),

                        "%" + search + "%",

                        '\\'
                    )
                );
            }

            if (category != null && !category.isBlank()) {

                predicates.add(

                    criteriaBuilder.equal(

                        criteriaBuilder.lower(
                                root.get("category")
                        ),

                        category.trim()
                                .toLowerCase(Locale.ROOT)
                    )
                );
            }

            if (minPrice != null) {

                predicates.add(

                    criteriaBuilder.greaterThanOrEqualTo(

                        root.<BigDecimal>get("price"),

                        minPrice
                    )
                );
            }

            if (maxPrice != null) {

                predicates.add(

                    criteriaBuilder.lessThanOrEqualTo(

                        root.<BigDecimal>get("price"),

                        maxPrice
                    )
                );
            }

            return criteriaBuilder.and(
                    predicates.toArray(Predicate[]::new)
            );
        };
    }

    private static String escapeLike(String value) {

        return value
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }
}