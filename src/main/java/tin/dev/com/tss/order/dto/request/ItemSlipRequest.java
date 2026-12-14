package tin.dev.com.tss.order.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ItemSlipRequest(
        String productId,

        @NotNull @Min(1)
        Integer quantity
) {
}
