package tin.dev.com.tss.identity.internal.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tin.dev.com.tss.identity.internal.entity.InvalidatedToken;

public interface InvalidatedTokenRepository extends JpaRepository<InvalidatedToken, String> {
}
