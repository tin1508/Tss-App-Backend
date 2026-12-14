package tin.dev.com.tss.store.entity;

import java.util.Set;

import jakarta.persistence.*;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Table(name = "stores")
@Entity
public class Store {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    String id;

    @Column(nullable = false)
    String ownerId;

    @OneToMany(mappedBy = "store", fetch = FetchType.LAZY)
    Set<StoreInventory> inventories;

    String storeName;
    String storeEmail;
    String location;
    String businessHours;
    String storePicture;
}
