package tin.dev.com.tss.category.api;

import tin.dev.com.tss.category.api.dto.CategorySummary;

import java.util.List;

public interface CategoryApi {
    void requireOwned(String categoryId, String ownerId);
    List<CategorySummary> getCategoriesByOwner(String ownerId);
}
