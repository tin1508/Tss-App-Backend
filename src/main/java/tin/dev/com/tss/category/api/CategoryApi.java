package tin.dev.com.tss.category.api;

import tin.dev.com.tss.category.api.dto.CategorySummary;

import java.util.List;

public interface CategoryApi {
    void requireAccessible(String categoryId, String ownerId);
    List<CategorySummary> getAccessibleCategories(String ownerId);
}
