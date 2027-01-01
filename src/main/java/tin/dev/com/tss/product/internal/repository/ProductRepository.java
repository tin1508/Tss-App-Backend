package tin.dev.com.tss.product.internal.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import tin.dev.com.tss.product.internal.entity.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, String> {
    List<Product> findByStoreIdAndIdInAndCategoryIdIn(
            String storeId, Collection<String> ids, Collection<String> categoryIds);

    Optional<Product> findByIdAndStoreId(String id, String storeId);

    boolean existsByStoreId(String storeId);

    boolean existsBySku(String sku);

    boolean existsByBarcode(String barcode);

    boolean existsByCategoryId(String categoryId);
}
