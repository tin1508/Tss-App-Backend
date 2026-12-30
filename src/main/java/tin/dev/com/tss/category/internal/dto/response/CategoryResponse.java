package tin.dev.com.tss.category.internal.dto.response;

public record CategoryResponse(
        String id,
        String categoryName,
        String parentId, String icon, boolean systemCategory) {}