package tin.dev.com.tss.category.entity;

import java.time.Instant;
import java.util.Set;

import jakarta.persistence.*;

import lombok.*;
import lombok.experimental.FieldDefaults;
import tin.dev.com.tss.identity.internal.entity.User;
import tin.dev.com.tss.product.internal.entity.Product;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Table(name = "categories")
@Entity
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    User owner;

    String categoryName;
    Instant createdAt;
    Instant updatedAt;

    @OneToMany(mappedBy = "category", fetch = FetchType.LAZY)
    Set<Product> products;
}
