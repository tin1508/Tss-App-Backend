package tin.dev.com.tss.order.internal.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import tin.dev.com.tss.order.internal.enums.OrderStatus;

public record OrderResponse(
        String id, LocalDateTime orderDate, BigDecimal totalAmount, String paymentMethod, OrderStatus orderStatus) {}
