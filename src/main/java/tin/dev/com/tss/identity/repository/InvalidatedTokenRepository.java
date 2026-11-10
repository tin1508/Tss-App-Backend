package tin.dev.com.tss.identity.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tin.dev.com.tss.identity.entity.InvalidatedToken;

public interface InvalidatedTokenRepository extends JpaRepository<InvalidatedToken, String> {
}
