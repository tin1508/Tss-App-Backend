package tin.dev.com.tss.order.entity;

import java.math.BigDecimal;

import jakarta.persistence.*;

import lombok.*;
import lombok.experimental.FieldDefaults;
import tin.dev.com.tss.product.internal.entity.Product;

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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    Product product;

    Integer quantity;
    BigDecimal price;
    BigDecimal totalPrice;

    @PrePersist
    public void calTotalPriceHelper() {
        if (this.price != null && this.quantity != null) this.totalPrice = price.multiply(BigDecimal.valueOf(quantity));
    }

    @PreUpdate
    public void calTotalPriceBeforeUpdate() {
        if (this.price != null && this.quantity != null) this.totalPrice = price.multiply(BigDecimal.valueOf(quantity));
    }
}
