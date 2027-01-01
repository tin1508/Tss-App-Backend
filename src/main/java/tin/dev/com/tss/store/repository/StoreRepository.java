package tin.dev.com.tss.store.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import tin.dev.com.tss.store.entity.Store;

@Repository
public interface StoreRepository extends JpaRepository<Store, String> {
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    Optional<Store> findLockedByOwnerId(String ownerId);

    Optional<Store> findByOwnerId(String ownerId);

    @org.springframework.data.jpa.repository.Query("select distinct s.ownerId from Store s order by s.ownerId")
    java.util.List<String> listOwnerIds();
}
