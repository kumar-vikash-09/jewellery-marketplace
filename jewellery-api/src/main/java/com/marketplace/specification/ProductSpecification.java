package com.marketplace.specification;

import com.marketplace.entity.Product;
import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ProductSpecification {

    public static Specification<Product> filterProducts(
            Long categoryId,
            Long shopId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            String keyword) {

        return (root, query, builder) -> {

            List<Predicate> predicates = new ArrayList<>();

            // Only active products
            predicates.add(
                    builder.isTrue(root.get("isActive")));

            // Category filter
            if (categoryId != null) {
                predicates.add(
                        builder.equal(
                                root.get("category").get("id"),
                                categoryId));
            }

            // Shop filter
            if (shopId != null) {
                predicates.add(
                        builder.equal(
                                root.get("shop").get("id"),
                                shopId));
            }

            // Minimum price
            if (minPrice != null) {
                predicates.add(
                        builder.greaterThanOrEqualTo(
                                root.get("price"),
                                minPrice));
            }

            // Maximum price
            if (maxPrice != null) {
                predicates.add(
                        builder.lessThanOrEqualTo(
                                root.get("price"),
                                maxPrice));
            }

            // Keyword search
            if (keyword != null && !keyword.isBlank()) {
                predicates.add(
                        builder.like(
                                builder.lower(root.get("name")),
                                "%" + keyword.trim().toLowerCase() + "%"));
            }

            return builder.and(predicates.toArray(new Predicate[0]));
        };
    }
}