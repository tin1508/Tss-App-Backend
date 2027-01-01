package tin.dev.com.tss.order.internal.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Set;

import jakarta.persistence.*;

import lombok.*;
import lombok.experimental.FieldDefaults;
import tin.dev.com.tss.common.exception.AppException;
import tin.dev.com.tss.common.exception.ErrorCode;
import tin.dev.com.tss.order.internal.enums.OrderStatus;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Table(name = "orders")
@Entity
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    String id;

    LocalDateTime orderDate;
    BigDecimal totalAmount;
    String paymentMethod;

    @Column(nullable = false)
    String storeId;

    @Column(unique = true)
    String code;

    String mode;
    Integer days;
    String detail;
    BigDecimal subtotal;
    BigDecimal fee;

    @Column(nullable = false)
    String cashierId;

    String deviceName;

    @Enumerated(EnumType.STRING)
    OrderStatus orderStatus;

    Instant createdAt;
    Instant updatedAt;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    Set<OrderItem> orderItems;

    public void requirePending() {
        if (orderStatus != OrderStatus.PENDING) throw new AppException(ErrorCode.ORDER_CLOSED);
    }

    public void updateSubtotal(BigDecimal amount) {
        subtotal = amount;
        totalAmount = amount.add(fee == null ? BigDecimal.ZERO : fee);
        updatedAt = Instant.now();
    }
}
