package tin.dev.com.tss.product.internal.service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.event.EventListener;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import tin.dev.com.tss.category.api.CategoryApi;
import tin.dev.com.tss.identity.api.OwnerAccess;
import tin.dev.com.tss.product.internal.entity.Product;
import tin.dev.com.tss.product.internal.repository.ProductRepository;
import tin.dev.com.tss.store.api.StockApi;
import tin.dev.com.tss.store.api.StoreApi;
import tools.jackson.databind.ObjectMapper;

@Component
@ConditionalOnProperty(name = "tss.lab04.seed", havingValue = "true")
public class Lab04Catalog {
    private final StoreApi stores;
    private final CategoryApi categories;
    private final ProductRepository products;
    private final StockApi stock;
    private final Sample[] samples;

    private record Sample(
            String categoryName,
            String productName,
            String sku,
            String barcode,
            BigDecimal sellingPrice,
            BigDecimal costPrice,
            int stockQuantity,
            String unit,
            String description,
            List<String> packaging) {}

    public Lab04Catalog(
            StoreApi stores, CategoryApi categories, ProductRepository products, StockApi stock, ObjectMapper mapper)
            throws java.io.IOException {
        this.stores = stores;
        this.categories = categories;
        this.products = products;
        this.stock = stock;
        try (var stream = new ClassPathResource("lab04/products.json").getInputStream()) {
            samples = mapper.readValue(stream, Sample[].class);
        }
    }

    @EventListener(org.springframework.boot.context.event.ApplicationReadyEvent.class)
    @Transactional
    public void backfillEmptyStores() {
        stores.listOwnerIds().forEach(this::populateIfEmpty);
    }

    @EventListener
    @Transactional
    public void populate(OwnerAccess event) {
        populateIfEmpty(event.userId());
    }

    private void populateIfEmpty(String ownerId) {
        var store = stores.lockForOwner(ownerId).orElse(null);
        if (store == null || products.existsByStoreId(store.id())) return;

        var roots = new HashMap<String, String>();
        for (var item : samples) {
            String categoryId =
                    roots.computeIfAbsent(item.categoryName(), name -> categories.ensureRoot(store.ownerId(), name));
            // SKU and barcode are globally unique, including across stores.
            String barcode;
            do {
                barcode = Long.toString(ThreadLocalRandom.current().nextLong(10000000000000L, 100000000000000L));
            } while (products.existsByBarcode(barcode));
            var product = products.save(Product.builder()
                    .storeId(store.id())
                    .categoryId(categoryId)
                    .sku(item.sku() + "-" + store.id())
                    .barcode(barcode)
                    .productName(item.productName())
                    .description(item.description())
                    .unit(item.unit())
                    .packaging(item.packaging())
                    .costPrice(item.costPrice())
                    .sellingPrice(item.sellingPrice())
                    .build());
            stock.open(store.id(), product.getId(), item.sellingPrice(), item.stockQuantity());
        }
    }
}
