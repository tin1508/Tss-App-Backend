package tin.dev.com.tss.store.api;

import java.math.BigDecimal;
import java.util.*;

public interface StockApi {
    void open(String storeId, String productId, BigDecimal price, int quantity);

    void update(String storeId, String productId, BigDecimal price, Integer quantity);

    void remove(String storeId, String productId);

    Map<String, Integer> getQuantities(String storeId, Collection<String> productIds);
}
