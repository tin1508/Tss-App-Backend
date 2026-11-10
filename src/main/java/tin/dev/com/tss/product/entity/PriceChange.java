package tin.dev.com.tss.product.entity;

import java.math.BigDecimal;
import java.time.Instant;

import jakarta.persistence.*;

import lombok.*;
import lombok.experimental.FieldDefaults;
import tin.dev.com.tss.enums.RequestStatus;
import tin.dev.com.tss.identity.entity.User;
import tin.dev.com.tss.store.entity.Store;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Table(name = "price_changes")
@Entity
public class PriceChange {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id", nullable = false)
    Store store;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requested_by", nullable = false)
    User requestedBy;

    BigDecimal currentPrice;
    BigDecimal suggestedPrice;
    String reason;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    RequestStatus status = RequestStatus.PENDING;

    @ManyToOne(fetch = FetchType.LAZY)
    User reviewedBy;

    Instant reviewedAt;
    Instant createdAt;
}
