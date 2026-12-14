package tin.dev.com.tss.identity.internal.dto.request;

import java.time.Instant;
import java.util.List;


public record UserUpdateRequest(
        String username,
        String password,
        String avatarUrl,
        Boolean isActive,
        Instant updatedAt,
        List<String> roles
) {
}
