package tin.dev.com.tss.identity.api.dto;

public record UserSummary(
        String id,
        String username,
        String fullName,
        String avatarUrl,
        boolean active

) {
}
