package tin.dev.com.tss.identity.api;

import tin.dev.com.tss.identity.api.dto.UserSummary;

public interface IdentityApi {
    UserSummary getCurrentUser();

    String getCurrentUsername();

    String getCurrentUserId();

    boolean hasRole(String role);
}
