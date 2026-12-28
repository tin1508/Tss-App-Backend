package tin.dev.com.tss.identity.internal.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tin.dev.com.tss.identity.internal.entity.InvalidatedToken;

import java.time.Instant;

public interface InvalidatedTokenRepository extends JpaRepository<InvalidatedToken, String> {
    @Modifying
    @Query(value = """
           insert into invalidated_tokens (id, expiry_time)
           values (:id, :expiry)
           on conflict (id) do nothing""", nativeQuery = true)
    int consumeOnce(@Param("id") String id, @Param("expiry") Instant expiry);
}
