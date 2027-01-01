package tin.dev.com.tss.product.internal.repository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Tuple;
import jakarta.persistence.TypedQuery;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tin.dev.com.tss.category.api.CategoryApi;
import tin.dev.com.tss.category.api.dto.CategorySummary;
import tin.dev.com.tss.product.internal.dto.response.ProductListResponse;
import tin.dev.com.tss.product.internal.service.ProductQuery;
import tin.dev.com.tss.store.api.StockApi;

@ExtendWith(MockitoExtension.class)
class CatalogReaderTest {
    @Mock
    EntityManager em;

    @Mock
    CategoryApi categories;

    @Mock
    StockApi stock;

    @Mock
    TypedQuery<String> keys;

    @Mock(answer = org.mockito.Answers.RETURNS_SELF)
    TypedQuery<Tuple> rows;

    @Test
    void emptyScopeReturnsEmptyPageWithoutQueryingProducts() {
        var reader = new CatalogReader(em, categories, stock);
        var page = reader.page("s", "owner", new ProductQuery(0, 10, "", "", "id", "asc", false));
        assertTrue(page.data().isEmpty());
        assertTrue(page.last());
        assertEquals(0, page.totalElements());
        verifyNoInteractions(em, stock);
    }

    @Test
    void filtersThenSortsAllCandidatesBeforePagingWithStableTies() {
        var reader = new CatalogReader(em, categories, stock);
        when(categories.getAccessibleCategories("owner"))
                .thenReturn(List.of(
                        new CategorySummary("root", "Drinks", null),
                        new CategorySummary("tea", "Tea", "root"),
                        new CategorySummary("other", "Other", null)));
        var ids = List.of("a", "b", "c", "d", "e");
        when(em.createQuery(startsWith("select p.id"), eq(String.class))).thenReturn(keys);
        when(keys.getResultList()).thenReturn(ids);
        when(stock.getQuantities("s", ids)).thenReturn(Map.of("a", 1, "b", 0, "c", 8, "d", 8, "e", 9));
        when(em.createQuery(anyString(), eq(Tuple.class))).thenReturn(rows);
        // SQL IN does not guarantee result order.
        var firstRows = List.of(row("c"), row("e"));
        var lastRows = List.of(row("a"), row("d"));
        when(rows.getResultList()).thenReturn(firstRows).thenReturn(lastRows);

        var first = reader.page("s", "owner", new ProductQuery(0, 2, "", "root", "stockQuantity", "desc", true));
        var last = reader.page("s", "owner", new ProductQuery(1, 2, "", "root", "stockQuantity", "desc", true));

        assertEquals(4, first.totalElements());
        assertEquals(2, first.totalPages());
        assertFalse(first.last());
        assertTrue(last.last());
        assertEquals(
                List.of("e", "c"),
                first.data().stream().map(ProductListResponse::id).toList());
        assertEquals(
                List.of("d", "a"),
                last.data().stream().map(ProductListResponse::id).toList());
        assertEquals(9, first.data().getFirst().stockQuantity());
        assertEquals("Tea", first.data().getFirst().categoryName());
        verify(keys, times(2)).setParameter("store", "s");
        verify(keys, times(2)).setParameter("cats", java.util.Set.of("root", "tea"));
        verify(rows).setParameter("ids", List.of("e", "c"));
        verify(rows).setParameter("ids", List.of("d", "a"));
    }

    private Tuple row(String id) {
        var row = mock(Tuple.class);
        when(row.get(0, String.class)).thenReturn(id);
        when(row.get(1, String.class)).thenReturn("SKU-" + id);
        when(row.get(2, String.class)).thenReturn("Tea " + id);
        when(row.get(4, String.class)).thenReturn("box");
        when(row.get(6, String.class)).thenReturn(null);
        when(row.get(3, BigDecimal.class)).thenReturn(BigDecimal.TEN);
        when(row.get(5, String.class)).thenReturn("tea");
        return row;
    }
}
