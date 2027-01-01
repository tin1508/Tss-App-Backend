package tin.dev.com.tss.product.internal.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import jakarta.persistence.*;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Table(
        name = "products",
        uniqueConstraints = {
            @UniqueConstraint(columnNames = {"store_id", "sku"}),
            @UniqueConstraint(columnNames = {"store_id", "barcode"})
        })
@Entity
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Setter(AccessLevel.NONE)
    String id;

    @Column(unique = true)
    String sku;

    @Column(nullable = false)
    String productName;

    @Column(unique = true)
    String barcode;

    @Column(nullable = false, precision = 19, scale = 2)
    BigDecimal costPrice;

    @Column(nullable = false, precision = 19, scale = 2)
    BigDecimal sellingPrice;

    String unit;
    String description;
    String imageUrl;

    @Convert(converter = PackagingConverter.class)
    @Column(columnDefinition = "text")
    List<String> packaging;

    @Column(nullable = false)
    String storeId;

    @Column(nullable = false)
    String categoryId;

    @Column(nullable = false, updatable = false)
    Instant createdAt;

    @Column(nullable = false)
    Instant updatedAt;

    @Builder
    private Product(
            String sku,
            String productName,
            String barcode,
            BigDecimal costPrice,
            BigDecimal sellingPrice,
            String unit,
            String description,
            String imageUrl,
            List<String> packaging,
            String storeId,
            String categoryId) {
        this.sku = sku;
        this.productName = productName;
        this.barcode = barcode;
        this.costPrice = costPrice;
        this.sellingPrice = sellingPrice;
        this.unit = unit;
        this.description = description;
        this.imageUrl = imageUrl;
        this.packaging = packaging;
        this.storeId = storeId;
        this.categoryId = categoryId;
    }

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }
}
