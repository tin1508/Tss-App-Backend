package tin.dev.com.tss.store.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import tin.dev.com.tss.store.enums.MembershipStatus;
import tin.dev.com.tss.store.enums.StoreMemberRole;

@Entity
@Table(name = "store_members", uniqueConstraints = @UniqueConstraint(
        columnNames = {"store_id", "user_id"}
))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class StoreMember {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    String id;

    @Column(nullable = false)
    String storeId;

    @Column(nullable = false)
    String userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    StoreMemberRole role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    MembershipStatus status;
}
