package tin.dev.com.tss.order.internal.entity;

import java.math.BigDecimal;

import jakarta.persistence.*;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Table(name = "order_items")
@Entity
public class OrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long orderItemId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    Order order;

    @Column(nullable = false)
    String productId;

    String productName;

    Integer quantity;
    BigDecimal price;
    BigDecimal totalPrice;

    @PrePersist
    @PreUpdate
    public void recalculateTotal() {
        totalPrice = price.multiply(BigDecimal.valueOf(quantity));
    }
}
