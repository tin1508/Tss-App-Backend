package tin.dev.com.tss.product.internal.repository;

import java.util.*;
import java.util.stream.Collectors;

import jakarta.persistence.EntityManager;

import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import lombok.RequiredArgsConstructor;
import tin.dev.com.tss.category.api.CategoryApi;
import tin.dev.com.tss.category.api.dto.CategorySummary;
import tin.dev.com.tss.common.response.PagedResponse;
import tin.dev.com.tss.product.internal.dto.response.ProductListResponse;
import tin.dev.com.tss.product.internal.dto.response.ProductResponse;
import tin.dev.com.tss.product.internal.entity.Product;
import tin.dev.com.tss.product.internal.service.ProductQuery;
import tin.dev.com.tss.store.api.StockApi;

@Repository
@RequiredArgsConstructor
public class CatalogReader {
    private final EntityManager em;
    private final CategoryApi categories;
    private final StockApi stock;

    // PostgreSQL translate handles precomposed Vietnamese letters without an extension.
    private static String folded(String expr) {
        return "lower(translate(" + expr
                + ", 'àáảãạăằắẳẵặâầấẩẫậèéẻẽẹêềếểễệìíỉĩịòóỏõọôồốổỗộơờớởỡợùúủũụưừứửữựỳýỷỹỵđÀÁẢÃẠĂẰẮẲẴẶÂẦẤẨẪẬÈÉẺẼẸÊỀẾỂỄỆÌÍỈĨỊÒÓỎÕỌÔỒỐỔỖỘƠỜỚỞỠỢÙÚỦŨỤƯỪỨỬỮỰỲÝỶỸỴĐ', 'aaaaaaaaaaaaaaaaaeeeeeeeeeeeiiiiiooooooooooooooooouuuuuuuuuuuyyyyydaaaaaaaaaaaaaaaaaeeeeeeeeeeeiiiiiooooooooooooooooouuuuuuuuuuuyyyyyd'))";
    }

    private Map<String, String> names(String owner, String filter) {
        return categories.getAccessibleCategories(owner).stream()
                .filter(c -> filter.isEmpty() || filter.equals(c.id()) || filter.equals(c.parentId()))
                .collect(Collectors.toMap(CategorySummary::id, CategorySummary::name));
    }

    public PagedResponse<ProductListResponse> page(String store, String owner, ProductQuery q) {
        var page = PageRequest.of(q.page(), q.size());
        var labels = names(owner, q.categoryId());
        if (labels.isEmpty()) return PagedResponse.from(org.springframework.data.domain.Page.empty(page));
        String from = " from Product p where p.storeId = :store and p.categoryId in :cats";
        Map<String, Object> args = new HashMap<>();
        args.put("store", store);
        args.put("cats", labels.keySet());
        if (!q.keyword().isEmpty()) {
            from += " and locate(" + folded(":word") + ", " + folded("p.productName") + ") > 0";
            args.put("word", q.keyword());
        }
        var keys = em.createQuery("select p.id" + from + " order by " + q.ordering(), String.class);
        args.forEach(keys::setParameter);
        int offset = q.page() * q.size();
        long total;
        List<String> ids;
        Map<String, Integer> quantities;
        if (q.inStock() || q.sortBy().equals("stockQuantity")) {
            // Filter and order by stock on entire suitable ID collection before cutting page.
            var candidates = keys.getResultList();
            quantities = stock.getQuantities(store, candidates);
            var stream = candidates.stream();
            if (q.inStock()) stream = stream.filter(id -> quantities.getOrDefault(id, 0) > 0);
            if (q.sortBy().equals("stockQuantity")) {
                Comparator<String> byStock = Comparator.comparingInt(id -> quantities.getOrDefault(id, 0));
                if (q.order().equals("desc")) byStock = byStock.reversed();
                stream = stream.sorted(byStock.thenComparing(Comparator.naturalOrder()));
            }
            var selected = stream.toList();
            total = selected.size();
            ids = selected.stream().skip(offset).limit(q.size()).toList();
        } else {
            var count = em.createQuery("select count(p)" + from, Long.class);
            args.forEach(count::setParameter);
            total = count.getSingleResult();
            ids = keys.setFirstResult(offset).setMaxResults(q.size()).getResultList();
            quantities = stock.getQuantities(store, ids);
        }
        if (ids.isEmpty()) return PagedResponse.from(new PageImpl<ProductListResponse>(List.of(), page, total));
        var rows = em.createQuery(
                        """
				select p.id, p.sku, p.productName, p.sellingPrice, p.unit, p.categoryId, p.imageUrl
				from Product p where p.storeId = :store and p.id in :ids and p.categoryId in :cats
				""",
                        jakarta.persistence.Tuple.class)
                .setParameter("store", store)
                .setParameter("ids", ids)
                .setParameter("cats", labels.keySet())
                .getResultList();
        Map<String, ProductListResponse> data = new HashMap<>();
        for (var row : rows) {
            var id = row.get(0, String.class);
            var cat = row.get(5, String.class);
            data.put(
                    id,
                    new ProductListResponse(
                            id,
                            row.get(1, String.class),
                            row.get(2, String.class),
                            row.get(3, java.math.BigDecimal.class),
                            quantities.getOrDefault(id, 0),
                            row.get(4, String.class),
                            cat,
                            labels.get(cat),
                            row.get(6, String.class)));
        }
        var ordered = ids.stream().map(data::get).filter(Objects::nonNull).toList();
        return PagedResponse.from(new PageImpl<>(ordered, page, total));
    }

    public Optional<ProductResponse> detail(String store, String owner, String id) {
        var item = em
                .createQuery("from Product p where p.storeId = :store and p.id = :id", Product.class)
                .setParameter("store", store)
                .setParameter("id", id)
                .getResultList()
                .stream()
                .findFirst();
        if (item.isEmpty()) return Optional.empty();
        var p = item.get();
        var label = names(owner, "").get(p.getCategoryId());
        if (label == null) return Optional.empty();
        int qty = stock.getQuantities(store, List.of(id)).getOrDefault(id, 0);
        return Optional.of(new ProductResponse(
                id,
                p.getSku(),
                p.getProductName(),
                p.getBarcode(),
                p.getCostPrice(),
                p.getSellingPrice(),
                qty,
                p.getUnit(),
                p.getCategoryId(),
                label,
                p.getDescription(),
                p.getImageUrl(),
                p.getPackaging()));
    }
}
