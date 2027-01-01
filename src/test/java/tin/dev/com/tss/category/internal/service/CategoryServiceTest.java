package tin.dev.com.tss.category.internal.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static tin.dev.com.tss.testing.Checks.assertCode;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import tin.dev.com.tss.category.internal.dto.request.CategoryCreationRequest;
import tin.dev.com.tss.category.internal.entity.Category;
import tin.dev.com.tss.category.internal.mapper.CategoryMapperImpl;
import tin.dev.com.tss.category.internal.repository.CategoryRepository;
import tin.dev.com.tss.common.exception.ErrorCode;
import tin.dev.com.tss.product.api.ProductApi;
import tin.dev.com.tss.store.api.StoreApi;
import tin.dev.com.tss.store.api.dto.StoreSummary;

class CategoryServiceTest {
    private final CategoryRepository repo = mock(CategoryRepository.class);
    private final ProductApi products = mock(ProductApi.class);
    private final StoreApi stores = mock(StoreApi.class);
    private final CategoryService service = new CategoryService(repo, new CategoryMapperImpl(), stores, products);
    private final Category root = Category.builder().categoryName("Drink").build();
    private final Category child = Category.builder()
            .categoryName("Tea")
            .ownerId("owner")
            .parentId("r")
            .build();

    @BeforeEach
    void setup() {
        when(stores.getCurrentStore()).thenReturn(new StoreSummary("s", "owner"));
        ReflectionTestUtils.setField(root, "id", "r");
        ReflectionTestUtils.setField(child, "id", "c");
    }

    @Test
    void groupsVisibleChildrenUnderSystemRoot() {
        when(repo.findVisible("owner")).thenReturn(List.of(child, root));
        var tree = service.getTree();
        assertEquals(1, tree.size());
        assertEquals("r", tree.getFirst().id());
        assertEquals("c", tree.getFirst().children().getFirst().id());
    }

    @Test
    void assignsCurrentOwnerToNewCategory() {
        when(repo.save(any(Category.class))).thenAnswer(call -> call.getArgument(0));
        var result = service.createCategory(new CategoryCreationRequest("Tea", null, null));
        assertFalse(result.systemCategory());
        verify(repo).save(argThat(c -> c.isOwnedBy("owner")));
    }

    @Test
    void rejectsThirdLevel() {
        when(repo.findVisibleById("c", "owner")).thenReturn(Optional.of(child));
        var input = new CategoryCreationRequest("Green", "c", null);
        assertCode(ErrorCode.CATEGORY_PARENT_INVALID, () -> service.createCategory(input));
        verify(repo, never()).save(any());
    }

    @Test
    void rejectsSystemNameCollision() {
        when(repo.findByOwnerIdAndParentIdAndCategoryNameIgnoreCase(null, null, "Drink"))
                .thenReturn(Optional.of(root));
        var input = new CategoryCreationRequest("Drink", null, null);
        assertCode(ErrorCode.CATEGORY_NAME_EXISTED, () -> service.createCategory(input));
        verify(repo, never()).save(any());
    }

    @Test
    void cannotDeleteUnownedCategory() {
        assertCode(ErrorCode.CATEGORY_NOT_EXISTED, () -> service.deleteCategory("r"));
        verify(repo, never()).delete(any());
        verifyNoInteractions(products);
    }

    @Test
    void cannotDeleteWithChildren() {
        when(repo.findByIdAndOwnerId("c", "owner")).thenReturn(Optional.of(child));
        when(repo.existsByOwnerIdAndParentId("owner", "c")).thenReturn(true);
        assertCode(ErrorCode.CATEGORY_IN_USE, () -> service.deleteCategory("c"));
        verifyNoInteractions(products);
        verify(repo, never()).delete(any());
    }

    @Test
    void checksProductApiBeforeDeleting() {
        when(repo.findByIdAndOwnerId("c", "owner")).thenReturn(Optional.of(child));
        when(products.existsByCategoryId("c")).thenReturn(true);
        assertCode(ErrorCode.CATEGORY_IN_USE, () -> service.deleteCategory("c"));
        verify(repo, never()).delete(any());
    }

    @Test
    void deletesUnusedOwnedCategory() {
        when(repo.findByIdAndOwnerId("c", "owner")).thenReturn(Optional.of(child));
        service.deleteCategory("c");
        verify(products).existsByCategoryId("c");
        verify(repo).delete(child);
    }
}
