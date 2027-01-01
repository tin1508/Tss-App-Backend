package tin.dev.com.tss.store.api;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import tin.dev.com.tss.store.entity.StoreInventory;
import tin.dev.com.tss.store.repository.StoreInventoryRepository;
import tin.dev.com.tss.store.repository.StoreRepository;

@Service
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY) // require written method joining in existing transaction
public class StockApiImpl implements StockApi {
    private final StoreRepository stores;
    private final StoreInventoryRepository inventory;

    @Override
    public void open(String storeId, String productId, BigDecimal price, int quantity) {
        var store = stores.getReferenceById(storeId);
        var row = StoreInventory.builder().store(store).productId(productId).build();
        save(row, price, quantity);
    }

    @Override
    public void update(String storeId, String productId, BigDecimal price, Integer quantity) {
        var row = inventory
                .findByStore_IdAndProductId(storeId, productId)
                .orElseThrow(() -> new IllegalArgumentException("stockQuantity"));
        save(row, price, quantity == null ? row.getStockQuantity() : quantity);
    }

    @Override
    public void remove(String storeId, String productId) {
        inventory.findByStore_IdAndProductId(storeId, productId).ifPresent(inventory::delete);
        inventory.flush();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Integer> getQuantities(String storeId, Collection<String> productIds) {
        var ids = List.copyOf(productIds);
        Map<String, Integer> result = new HashMap<>();
        for (int start = 0; start < ids.size(); start += 500) {
            var batch = ids.subList(start, Math.min(start + 500, ids.size()));
            for (var row : inventory.findByStore_IdAndProductIdIn(storeId, batch)) {
                result.put(row.getProductId(), Objects.requireNonNullElse(row.getStockQuantity(), 0));
            }
        }
        return Map.copyOf(result);
    }

    private void save(StoreInventory row, BigDecimal price, Integer quantity) {
        if (quantity == null || quantity < 0) throw new IllegalArgumentException("stockQuantity");
        row.setStockQuantity(quantity);
        row.setSellingPrice(price);
        row.setIsAvailable(quantity > 0);
        row.setUpdatedAt(Instant.now());
        inventory.saveAndFlush(row);
    }
}
