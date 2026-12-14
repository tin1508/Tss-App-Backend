package tin.dev.com.tss.product.internal.entity;

import java.math.BigDecimal;
import java.time.Instant;

import jakarta.persistence.*;

import lombok.*;
import lombok.experimental.FieldDefaults;
import tin.dev.com.tss.product.internal.enums.PriceChangeRequestStatus;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
public class PriceChange {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    String id;

    @Column(nullable = false)
    String productId;

    @Column(nullable = false)
    String storeId;

    @Column(nullable = false)
    String requestedBy;

    BigDecimal currentPrice;
    BigDecimal suggestedPrice;
    String reason;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    PriceChangeRequestStatus status = PriceChangeRequestStatus.PENDING;

    @Column(nullable = false)
    String reviewedBy;

    Instant reviewedAt;
    Instant createdAt;
}
