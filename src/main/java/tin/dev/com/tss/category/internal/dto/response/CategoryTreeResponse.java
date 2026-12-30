package tin.dev.com.tss.category.internal.dto.response;

import java.util.List;

public record CategoryTreeResponse(
        String id, String categoryName, String icon,
        List<CategoryResponse> children
) {
}
