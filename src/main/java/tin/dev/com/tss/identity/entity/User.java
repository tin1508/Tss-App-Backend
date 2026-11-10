package tin.dev.com.tss.identity.entity;

import java.time.Instant;
import java.util.Set;

import jakarta.persistence.*;

import lombok.*;
import lombok.experimental.FieldDefaults;
import tin.dev.com.tss.product.entity.Product;
import tin.dev.com.tss.store.entity.Store;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Table(name = "users")
@Entity
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    String id;

    @Column(nullable = false, unique = true)
    String email;

    @Column(nullable = false, unique = true)
    String phone;

    @Column(nullable = false, unique = true)
    String username;

    String password;
    String avatarUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    Store workingStore;

    @OneToMany(mappedBy = "owner", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    Set<Store> ownedStore;

    @OneToMany(mappedBy = "owner", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    Set<Product> products;

    String authProvider;

    @ManyToMany
    Set<Role> roles;

    @Builder.Default
    Boolean isActive = false;

    Instant createdAt;
    Instant updatedAt;
}
