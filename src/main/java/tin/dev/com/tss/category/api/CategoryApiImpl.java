package tin.dev.com.tss.category.api;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import tin.dev.com.tss.category.api.dto.CategorySummary;
import tin.dev.com.tss.category.internal.entity.Category;
import tin.dev.com.tss.category.internal.repository.CategoryRepository;
import tin.dev.com.tss.common.exception.AppException;
import tin.dev.com.tss.common.exception.ErrorCode;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CategoryApiImpl implements CategoryApi {
    CategoryRepository categoryRepository;

    @Override
    @Transactional
    public String ensureRoot(String ownerId, String name) {
        checkScope(ownerId);
        return categoryRepository.findVisible(ownerId).stream()
                .filter(c -> c.getParentId() == null && c.getCategoryName().equalsIgnoreCase(name))
                .findFirst()
                .orElseGet(() -> categoryRepository.save(
                        Category.builder().ownerId(ownerId).categoryName(name).build()))
                .getId();
    }

    @Override
    public void requireAccessible(String categoryId, String ownerId) {
        checkScope(ownerId);
        if (categoryRepository.findVisibleById(categoryId, ownerId).isEmpty())
            throw new AppException(ErrorCode.CATEGORY_NOT_EXISTED);
    }

    @Override
    public List<CategorySummary> getAccessibleCategories(String ownerId) {
        checkScope(ownerId);
        return categoryRepository.findVisible(ownerId).stream()
                .map(c -> new CategorySummary(c.getId(), c.getCategoryName(), c.getParentId()))
                .toList();
    }

    private void checkScope(String ownerId) {
        if (ownerId == null || ownerId.isBlank()) throw new AppException(ErrorCode.UNAUTHORIZED);
    }
}
