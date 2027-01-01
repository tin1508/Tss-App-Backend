package tin.dev.com.tss.order.internal.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record SlipResponse(
        String id,
        String code,
        String status,
        String mode,
        int days,
        String detail,
        BigDecimal subtotal,
        BigDecimal fee,
        BigDecimal total,
        List<OrderItemResponse> items) {}
