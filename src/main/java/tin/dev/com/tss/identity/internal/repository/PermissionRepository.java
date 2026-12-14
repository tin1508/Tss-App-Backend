package tin.dev.com.tss.identity.internal.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import tin.dev.com.tss.identity.internal.entity.Permission;

@Repository
public interface PermissionRepository extends JpaRepository<Permission, String> {}
