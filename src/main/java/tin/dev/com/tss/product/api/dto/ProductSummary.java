package tin.dev.com.tss.product.api.dto;

import java.math.BigDecimal;

public record ProductSummary(
        String id,
        String sku,
        String name,
        String categoryId,
        String unit,
        String description,
        String imageUrl,
        BigDecimal sellingPrice) {}
