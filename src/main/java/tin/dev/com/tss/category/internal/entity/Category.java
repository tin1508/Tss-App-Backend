package tin.dev.com.tss.category.internal.entity;

import java.time.Instant;

import jakarta.persistence.*;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Table(name = "categories")
@Entity
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    String id;

    @Column(updatable = false)
    String ownerId;

    @Column(updatable = false)
    String parentId;

    @Column(nullable = false)
    String categoryName;

    @Column(length = 32)
    String icon;

    @Column(nullable = false, updatable = false)
    Instant createdAt;

    @Column(nullable = false)
    Instant updatedAt;

    @Builder
    private Category(String ownerId, String parentId, String categoryName,
                     String icon){
        this.ownerId = ownerId;
        this.parentId = parentId;
        this.categoryName = categoryName;
        this.icon = icon;
    }

    @PrePersist
    void onCreate(){
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    @PreUpdate
    void onUpdate(){
        this.updatedAt = Instant.now();
    }

    public void rename(String name){
        categoryName = name;
    }

    public boolean isSystemCategory() {
        return ownerId == null;
    }

    public boolean isOwnedBy(String ownerId) {
        return this.ownerId != null
                && this.ownerId.equals(ownerId);
    }

    public boolean isAccessibleBy(String ownerId) {
        return isSystemCategory() || isOwnedBy(ownerId);
    }
}
