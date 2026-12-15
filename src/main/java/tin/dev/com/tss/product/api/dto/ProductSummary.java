package tin.dev.com.tss.product.api.dto;

public record ProductSummary(
        String id,
        String sku,
        String name,
        String categoryId,
        String unit,
        String description,
        String imageUrl
) {
}
