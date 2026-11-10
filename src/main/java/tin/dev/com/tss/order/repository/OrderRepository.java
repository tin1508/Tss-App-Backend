package tin.dev.com.tss.order.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import tin.dev.com.tss.order.entity.Order;

@Repository
public interface OrderRepository extends JpaRepository<Order, String> {}
