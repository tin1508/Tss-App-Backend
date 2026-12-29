package tin.dev.com.tss.identity.internal.entity;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.*;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Table(name = "users")
@Entity
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    String id;

    // store owner's personal email
    // staff account may not need an email
    @Column(unique = true)
    String email;

    @Column(nullable = false, columnDefinition = "boolean default false")
    boolean emailVerified = false;

    @Column(unique = true)
    String phoneNumber;

    @Setter
    @Column(nullable = false, unique = true)
    String username;

    @Setter
    String password;

    @Column(nullable = false)
    String fullName;

    @Column(length = 500)
    String avatarUrl;

    String authProvider;

    @Setter
    @ManyToMany(fetch = FetchType.LAZY)
    Set<Role> roles = new HashSet<>();

    @Column(nullable = false)
    boolean isActive = false;

    @Column(nullable = false, updatable = false)
    Instant createdAt;

    @Column(nullable = false)
    Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    @Builder
    private User(
            String email,
            boolean emailVerified,
            String phoneNumber,
            String username,
            String password,
            String fullName,
            String avatarUrl,
            String authProvider,
            Set<Role> roles) {
        this.email = email;
        this.emailVerified = emailVerified;
        this.phoneNumber = phoneNumber;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.avatarUrl = avatarUrl;
        this.authProvider = authProvider;

        this.roles = roles != null ? roles : new HashSet<>();

        this.isActive = false;
    }

    public void addRole(Role role) {
        this.roles.add(role);
    }

    public void removeRole(Role role) {
        this.roles.remove(role);
    }

    public void activate() {
        this.isActive = true;
    }

    public void deactivate() {
        this.isActive = false;
    }
}
