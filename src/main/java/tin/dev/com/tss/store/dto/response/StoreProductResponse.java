package tin.dev.com.tss.store.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record StoreProductResponse(
        String productId,
        String sku,
        String name,
        String categoryName,
        BigDecimal price,
        int stock,
        String unit,
        String description,
        String imageUrl
) {
}
