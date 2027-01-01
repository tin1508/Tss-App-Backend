package tin.dev.com.tss.category.api;

import java.util.List;

import tin.dev.com.tss.category.api.dto.CategorySummary;

public interface CategoryApi {
    String ensureRoot(String ownerId, String name);

    void requireAccessible(String categoryId, String ownerId);

    List<CategorySummary> getAccessibleCategories(String ownerId);
}
