package tin.dev.com.tss.identity.internal.dto.response;


import java.util.Set;

public record UserResponse(String id,
                           String username,
                           String email,
                           String avatarUrl,
                           Boolean isActive,
                           Set<RoleResponse> roles) {
}
