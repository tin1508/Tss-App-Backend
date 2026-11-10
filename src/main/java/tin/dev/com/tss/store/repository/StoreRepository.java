package tin.dev.com.tss.store.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import tin.dev.com.tss.store.entity.Store;

@Repository
public interface StoreRepository extends JpaRepository<Store, String> {}
