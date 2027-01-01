package tin.dev.com.tss.order.internal.dto.response;

import java.math.BigDecimal;

public record OrderItemResponse(
        Long id,
        String orderId,
        String productId,
        String productName,
        Integer quantity,
        BigDecimal price,
        BigDecimal totalPrice) {}
