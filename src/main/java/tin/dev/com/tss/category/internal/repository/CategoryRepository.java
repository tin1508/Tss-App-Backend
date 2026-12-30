package tin.dev.com.tss.category.internal.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import tin.dev.com.tss.category.internal.entity.Category;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, String> {
    Optional<Category> findByIdAndOwnerId(String id, String ownerId);
    List<Category> findByOwnerIdOrderByCategoryNameAscIdAsc(String ownerId);
    Optional<Category> findByOwnerIdAndParentIdAndCategoryNameIgnoreCase(
            String ownerId, String parentId, String name);

    List<Category> findByOwnerIdIsNull();
    boolean existsByOwnerIdAndParentId(String ownerId, String parentId);

}
