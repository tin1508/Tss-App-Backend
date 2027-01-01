package tin.dev.com.tss.order.internal.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record OrderItemCreationRequest(
        @NotBlank(message = "INVALID_ORDER_ITEM") String orderId,
        @NotBlank(message = "INVALID_ORDER_ITEM") String productId,
        @NotNull(message = "INVALID_ORDER_ITEM") @Positive(message = "INVALID_ORDER_ITEM") Integer quantity,
        @PositiveOrZero(message = "INVALID_ORDER_ITEM") BigDecimal price) {}
