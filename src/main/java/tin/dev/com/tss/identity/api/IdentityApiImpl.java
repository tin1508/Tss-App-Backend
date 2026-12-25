package tin.dev.com.tss.identity.api;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import tin.dev.com.tss.identity.api.dto.UserSummary;
import tin.dev.com.tss.identity.internal.configuration.CurrentUser;

@Service
@RequiredArgsConstructor
public class IdentityApiImpl implements IdentityApi {
    private final CurrentUser currentUser;

    @Override
    public UserSummary getCurrentUser() {
        return currentUser.getCurrentUser();
    }

    @Override
    public String getCurrentUsername() {
        return currentUser.getCurrentUsername();
    }

    @Override
    public String getCurrentUserId() {
        return currentUser.getCurrentUser().id();
    }

    @Override
    public boolean hasRole(String role) {
        return currentUser.hasRole(role);
    }
}
