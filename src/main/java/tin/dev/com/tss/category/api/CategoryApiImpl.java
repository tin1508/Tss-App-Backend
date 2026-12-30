package tin.dev.com.tss.category.api;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tin.dev.com.tss.category.api.dto.CategorySummary;
import tin.dev.com.tss.category.internal.repository.CategoryRepository;
import tin.dev.com.tss.common.exception.AppException;
import tin.dev.com.tss.common.exception.ErrorCode;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CategoryApiImpl implements CategoryApi{
    CategoryRepository categoryRepository;

    @Override
    public void requireAccessible(String categoryId, String ownerId){
        checkScope(ownerId);
        if (categoryRepository.findByIdAndOwnerId(categoryId, ownerId).isEmpty())
            throw new AppException(ErrorCode.CATEGORY_NOT_EXISTED);
    }

    @Override
    public List<CategorySummary> getAccessibleCategories(String ownerId) {
        checkScope(ownerId);
        return categoryRepository
                .findByOwnerIdOrderByCategoryNameAscIdAsc(ownerId).stream()
                .map(c -> new CategorySummary(c.getId(), c.getCategoryName(), c.getParentId()))
                .toList();
    }

    private void checkScope(String ownerId){
        if(ownerId == null || ownerId.isBlank()) throw new AppException(ErrorCode.UNAUTHORIZED);
    }

}
