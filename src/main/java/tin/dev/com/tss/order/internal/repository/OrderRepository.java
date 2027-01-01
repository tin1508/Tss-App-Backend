package tin.dev.com.tss.order.internal.repository;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import tin.dev.com.tss.order.internal.entity.Order;

public interface OrderRepository extends JpaRepository<Order, String> {
    List<Order> findAllByStoreId(String storeId);

    Optional<Order> findByIdAndStoreId(String id, String storeId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Order> findForUpdateByIdAndStoreId(String id, String storeId);
}
