package tin.dev.com.tss.identity.internal.entity;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.*;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Table(name = "roles")
@Entity
public class Role {
    @Id
    String name;

    String description;

    @Builder.Default
    @Setter
    @ManyToMany(fetch = FetchType.LAZY)
    Set<Permission> permissions = new HashSet<>();
}
