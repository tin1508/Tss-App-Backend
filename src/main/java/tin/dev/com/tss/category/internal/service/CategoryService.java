package tin.dev.com.tss.category.internal.service;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;
import tin.dev.com.tss.category.internal.constant.CategoryDefaults;
import tin.dev.com.tss.category.internal.dto.request.CategoryCreationRequest;
import tin.dev.com.tss.category.internal.dto.request.CategoryUpdateRequest;
import tin.dev.com.tss.category.internal.dto.response.CategoryResponse;
import tin.dev.com.tss.category.internal.dto.response.CategoryTreeResponse;
import tin.dev.com.tss.category.internal.entity.Category;
import tin.dev.com.tss.category.internal.mapper.CategoryMapper;
import tin.dev.com.tss.category.internal.repository.CategoryRepository;
import tin.dev.com.tss.common.exception.AppException;
import tin.dev.com.tss.common.exception.ErrorCode;
import tin.dev.com.tss.store.api.StoreApi;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class CategoryService {
    CategoryRepository categoryRepository;
    CategoryMapper categoryMapper;
    StoreApi storeApi;

    @Transactional
    @PreAuthorize("hasAuthority('CREATE_CATEGORY')")
    public CategoryResponse createCategory(CategoryCreationRequest request) {
        String ownerId = owner();
        String parentId = request.parentId();
        if(parentId != null){
            if (parentId.isBlank()) throw new AppException(ErrorCode.CATEGORY_PARENT_INVALID);
            Category parent = owned(parentId, ownerId);
            if (parent.getParentId() != null)
                throw new AppException(ErrorCode.CATEGORY_PARENT_INVALID);
        }


        checkName(ownerId, parentId, request.categoryName(), null);
        var category = Category.builder()
                .ownerId(ownerId)
                .parentId(parentId)
                .categoryName(request.categoryName())
                .icon(request.icon())
                .build();
        return categoryMapper.toCategoryResponse(categoryRepository.save(category));
    }


    @PreAuthorize("hasAuthority('VIEW_CATEGORY')")
    public List<CategoryResponse> getCategories() {
        return rows(owner());
    }

    @PreAuthorize("hasAuthority('VIEW_CATEGORY')")
    public CategoryResponse getCategory(String id) {
        return categoryMapper.toCategoryResponse(owned(id, owner()));
    }

    @PreAuthorize("hasAuthority('VIEW_CATEGORY')")
    public List<CategoryTreeResponse> getTree() {
        var all = rows(owner());
        var children = all.stream().filter(c -> c.parentId() != null)
                .collect(Collectors.groupingBy(CategoryResponse::parentId));
        return all.stream().filter(c -> c.parentId() == null)
                .map(c -> new CategoryTreeResponse(c.id(), c.categoryName(), c.icon(),
                        children.getOrDefault(c.id(), List.of())))
                .toList();
    }

    @Transactional
    @PreAuthorize("hasAuthority('UPDATE_CATEGORY')")
    public CategoryResponse updateCategory(String categoryId, CategoryUpdateRequest request) {
        Category category = owned(categoryId, owner());
        checkName(category.getOwnerId(), category.getParentId(),
                request.categoryName(), categoryId);
        return categoryMapper.toCategoryResponse(category);
    }

    @Transactional
    @PreAuthorize("hasAuthority('DELETE_CATEGORY')")
    public void deleteCategory(String categoryId) {
        String ownerId = owner();
        Category category = owned(categoryId, ownerId);
        if (categoryRepository.existsByOwnerIdAndParentId(ownerId, categoryId))
            throw new AppException(ErrorCode.CATEGORY_IN_USE);

        try {
            categoryRepository.delete(category);
            categoryRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            if (ex.getMostSpecificCause() instanceof SQLException sql
                    && "23503".equals(sql.getSQLState())) {
                throw new AppException(ErrorCode.CATEGORY_IN_USE);
            }
            throw ex;
        }
    }

//    @Transactional
//    @PreAuthorize("hasAuthority('CREATE_CATEGORY') and hasAuthority('VIEW_CATEGORY')")
//    public List<CategoryResponse> installDefaults() {
//        String ownerId = owner();
//        Map<Key, String> ids = new HashMap<>();
//        for(var c : rows(ownerId)){
//            ids.put(new Key(c.parentId(), c.categoryName()), c.id());
//        }
//        for(var root : CategoryDe){
//
//        }
//    }

    private record Key(String parentId, String name){
        Key { name = name.strip().toLowerCase(Locale.ROOT); }
    }

    private List<CategoryResponse> rows(String ownerId) {
        return categoryRepository.findByOwnerIdOrderByCategoryNameAscIdAsc(ownerId)
                .stream().map(categoryMapper::toCategoryResponse).toList();
    }

    private String owner(){
        return storeApi.getCurrentStore().ownerId();
    }
    private Category owned(String id, String ownerId){
        return categoryRepository.findByIdAndOwnerId(id, ownerId)
                .orElseThrow(() -> new AppException(ErrorCode.CATEGORY_NOT_EXISTED));
    }

    private void checkName(String ownerId, String parentId, String name, String currentId) {
        categoryRepository.findByOwnerIdAndParentIdAndCategoryNameIgnoreCase(ownerId, parentId, name)
                .filter(other -> !other.getId().equals(currentId))
                .ifPresent(other -> { throw new AppException(ErrorCode.CATEGORY_NAME_EXISTED); });
    }
}
