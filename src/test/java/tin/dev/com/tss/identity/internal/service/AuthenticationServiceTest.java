package tin.dev.com.tss.identity.internal.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static tin.dev.com.tss.testing.Checks.assertCode;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import tin.dev.com.tss.common.exception.ErrorCode;
import tin.dev.com.tss.identity.internal.dto.request.AuthenticationRequest;
import tin.dev.com.tss.identity.internal.dto.request.IntrospectRequest;
import tin.dev.com.tss.identity.internal.entity.User;
import tin.dev.com.tss.identity.internal.repository.InvalidatedTokenRepository;
import tin.dev.com.tss.identity.internal.repository.UserRepository;

class AuthenticationServiceTest {
    private final UserRepository users = mock(UserRepository.class);
    private final PasswordEncoder encoder = mock(PasswordEncoder.class);
    private final AuthenticationService service =
            new AuthenticationService(users, mock(InvalidatedTokenRepository.class), encoder, event -> {});
    private final AuthenticationRequest input = new AuthenticationRequest(" owner ", "sample");
    private final User user =
            User.builder().username("owner").password("encoded").build();

    @Test
    void blankCredentialsDoNotQueryUsers() {
        assertCode(ErrorCode.UNAUTHENTICATED, () -> service.authenticate(new AuthenticationRequest(" ", "sample")));
        verifyNoInteractions(users, encoder);
    }

    @Test
    void wrongPasswordDoesNotDiscloseAccountStatus() {
        when(users.findByEmailOrUsername("owner", "owner")).thenReturn(Optional.of(user));
        assertCode(ErrorCode.UNAUTHENTICATED, () -> service.authenticate(input));
        verify(encoder).matches("sample", "encoded");
    }

    @Test
    void inactiveUserCannotLogin() {
        when(users.findByEmailOrUsername("owner", "owner")).thenReturn(Optional.of(user));
        when(encoder.matches("sample", "encoded")).thenReturn(true);
        assertCode(ErrorCode.USER_NOT_ACTIVE, () -> service.authenticate(input));
    }

    @Test
    void issuedAccessTokenIsRecognizedForActiveUser() throws Exception {
        service.SIGNER_KEY = "test-only".repeat(10);
        service.ACCESS_TOKEN_DURATION = 300;
        service.REFRESH_TOKEN_DURATION = 900;
        user.activate();
        when(users.findByEmailOrUsername("owner", "owner")).thenReturn(Optional.of(user));
        when(users.findByUsername("owner")).thenReturn(Optional.of(user));
        when(encoder.matches("sample", "encoded")).thenReturn(true);
        var result = service.authenticate(input);
        assertTrue(result.authenticated());
        assertTrue(
                service.introspect(new IntrospectRequest(result.accessToken())).valid());
        assertFalse(
                service.introspect(new IntrospectRequest(result.refreshToken())).valid());
    }
}
