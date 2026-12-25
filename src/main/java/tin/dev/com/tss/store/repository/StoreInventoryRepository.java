package tin.dev.com.tss.store.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import tin.dev.com.tss.store.entity.StoreInventory;

@Repository
public interface StoreInventoryRepository extends JpaRepository<StoreInventory, String> {

    List<StoreInventory> findByStore_Id(String storeId);

    Optional<StoreInventory> findByStore_IdAndProductId(String storeId, String productId);

    List<StoreInventory> findByStore_IdAndProductIdIn(String storeId, Collection<String> productIds);
}
