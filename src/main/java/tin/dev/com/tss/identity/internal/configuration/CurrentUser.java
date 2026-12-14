package tin.dev.com.tss.identity.internal.configuration;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import tin.dev.com.tss.common.exception.AppException;
import tin.dev.com.tss.common.exception.ErrorCode;
import tin.dev.com.tss.identity.api.dto.UserSummary;
import tin.dev.com.tss.identity.internal.entity.User;
import tin.dev.com.tss.identity.internal.repository.UserRepository;

@Component
public class CurrentUser {
    private final UserRepository userRepository;

    public CurrentUser(UserRepository userRepository) {
        this.userRepository = userRepository;
    }


    public String getCurrentUsername(){
        return getAuthentication().getName();
    }

    public UserSummary getCurrentUser(){
        String username = getCurrentUsername();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new AppException(ErrorCode.USER_NOT_EXISTED));

        return new UserSummary(
                user.getId(),
                user.getUsername(),
                user.getFullName(),
                user.getAvatarUrl(),
                user.isActive()
        );
    }

    public boolean hasRole(String role) {
        Authentication auth = getAuthentication();
        String expected = role.startsWith("ROLE_") ? role : "ROLE_" + role;
        return auth.getAuthorities().stream()
                .anyMatch(authority -> expected.equals(authority.getAuthority()));
    }

    private Authentication getAuthentication(){
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if(auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken){
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }

        return auth;
    }
}
