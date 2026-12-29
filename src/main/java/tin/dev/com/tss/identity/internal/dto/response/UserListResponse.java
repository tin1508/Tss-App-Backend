package tin.dev.com.tss.identity.internal.dto.response;

public record UserListResponse(
        String id,
        String username,
        String email,
        String avatarUrl,
        boolean isActive
) {
}
