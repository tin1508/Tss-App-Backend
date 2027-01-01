package tin.dev.com.tss.product.internal.dto.response;

import java.math.BigDecimal;

public record ProductListResponse(
        String id,
        String sku,
        String productName,
        BigDecimal sellingPrice,
        Integer stockQuantity,
        String unit,
        String categoryId,
        String categoryName,
        String imageUrl) {}
