package tin.dev.com.tss.order.internal.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import tin.dev.com.tss.order.internal.entity.OrderItem;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    Optional<OrderItem> findByOrderItemIdAndOrder_StoreId(Long id, String storeId);

    List<OrderItem> findAllByOrder_StoreId(String storeId);

    @Query("select i.order.id from OrderItem i where i.orderItemId = :id and i.order.storeId = :storeId")
    Optional<String> findOrderId(Long id, String storeId);

    @Query("select sum(i.totalPrice) from OrderItem i where i.order.id = :orderId")
    Optional<BigDecimal> subtotal(String orderId);
}
