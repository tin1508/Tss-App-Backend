package tin.dev.com.tss.product.internal.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import tin.dev.com.tss.product.internal.entity.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, String> {
    boolean existsBySku(String sku);

    boolean existsByBarcode(String barcode);
}
