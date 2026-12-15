package tin.dev.com.tss.product.internal.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Set;

import jakarta.persistence.*;

import lombok.*;
import lombok.experimental.FieldDefaults;
import tin.dev.com.tss.category.entity.Category;
import tin.dev.com.tss.identity.internal.entity.User;
import tin.dev.com.tss.store.entity.StoreInventory;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Table(name = "items")
@Entity
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    String id;

    @Column(unique = true)
    String sku;

    String itemName;

    @Column(unique = true)
    String barcode;

    @Column(nullable = false, precision = 19, scale = 2)
    BigDecimal costPrice;

    @Column(nullable = false, precision = 19, scale = 2)
    BigDecimal sellingPrice;


    String unit;
    String description;
    String imageUrl;

    @Column(nullable = false)
    String storeId;

    @Column(nullable = false)
    String categoryId;

    @Column(nullable = false, updatable = false)
    Instant createdAt;

    @Column(nullable = false)
    Instant updatedAt;
}
