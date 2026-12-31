package com.marketplace.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.marketplace.enums.MetalType;
import com.marketplace.enums.Purity;

import java.math.BigDecimal;

@Entity
@Table(name = "products")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    @Builder.Default
    private boolean isActive = true;

    private Integer stockQuantity;

    @Enumerated(EnumType.STRING)
    @Column(name = "metal_type", length = 30)
    private MetalType metalType;

    @Enumerated(EnumType.STRING)
    @Column(name = "purity", length = 30)
    private Purity purity;

    @Column(name = "gross_weight_grams", precision = 10, scale = 3)
    private BigDecimal grossWeightGrams;

    @Column(name = "making_charges", precision = 12, scale = 2)
    private BigDecimal makingCharges;

    @Column(unique = true)
    private String sku;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shop_id", nullable = false)
    private Shop shop;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;
}
