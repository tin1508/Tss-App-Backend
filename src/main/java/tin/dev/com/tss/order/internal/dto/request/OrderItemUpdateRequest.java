package tin.dev.com.tss.order.internal.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record OrderItemUpdateRequest(
        @NotNull(message = "INVALID_ORDER_ITEM") @Positive(message = "INVALID_ORDER_ITEM") Integer quantity) {}
