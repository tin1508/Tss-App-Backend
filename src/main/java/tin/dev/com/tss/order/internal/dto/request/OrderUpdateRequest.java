package tin.dev.com.tss.order.internal.dto.request;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import tin.dev.com.tss.order.internal.enums.OrderStatus;

public record OrderUpdateRequest(
        LocalDateTime orderDate, BigDecimal totalAmount, String paymentMethod, OrderStatus orderStatus) {}
