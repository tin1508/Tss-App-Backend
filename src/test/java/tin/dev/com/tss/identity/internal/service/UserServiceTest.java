package tin.dev.com.tss.identity.internal.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static tin.dev.com.tss.testing.Checks.assertCode;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import tin.dev.com.tss.common.exception.ErrorCode;
import tin.dev.com.tss.identity.internal.configuration.CurrentUser;
import tin.dev.com.tss.identity.internal.dto.request.RegisterStoreOwnerRequest;
import tin.dev.com.tss.identity.internal.entity.Role;
import tin.dev.com.tss.identity.internal.entity.User;
import tin.dev.com.tss.identity.internal.mapper.UserMapperImpl;
import tin.dev.com.tss.identity.internal.repository.RoleRepository;
import tin.dev.com.tss.identity.internal.repository.UserRepository;
import tin.dev.com.tss.store.api.StoreApi;
import tin.dev.com.tss.store.api.dto.CreateStoreRequest;

class UserServiceTest {
    private final UserRepository users = mock(UserRepository.class);
    private final RoleRepository roles = mock(RoleRepository.class);
    private final StoreApi stores = mock(StoreApi.class);
    private final PasswordEncoder encoder = mock(PasswordEncoder.class);
    private final CurrentUser current = mock(CurrentUser.class);
    private final UserService service =
            new UserService(users, new UserMapperImpl(), stores, roles, encoder, current, event -> {});
    private final RegisterStoreOwnerRequest input = new RegisterStoreOwnerRequest(
            "owner@example.org",
            "Owner",
            "0900000000",
            "sample123",
            "shop@example.org",
            "Shop",
            null,
            "Hue",
            "8-18",
            "shop.png");

    @Test
    void registersActiveOwnerBeforeCallingStoreApi() {
        var role = Role.builder().name("STORE_OWNER").build();
        when(roles.findById("STORE_OWNER")).thenReturn(Optional.of(role));
        when(encoder.encode(input.password())).thenReturn("encoded");
        when(users.save(any(User.class))).thenAnswer(call -> {
            User owner = call.getArgument(0);
            assertTrue(owner.isActive());
            assertTrue(owner.getRoles().contains(role));
            assertEquals("encoded", owner.getPassword());
            ReflectionTestUtils.setField(owner, "id", "u");
            return owner;
        });
        var result = service.registerNewStoreOwner(input);
        assertEquals(input.email(), result.username());
        var calls = inOrder(users, stores);
        calls.verify(users).save(any(User.class));
        calls.verify(stores)
                .createForOwner("u", new CreateStoreRequest("Shop", "shop@example.org", "Hue", "8-18", "shop.png"));
    }

    @Test
    void duplicatePhoneDoesNotCreateStore() {
        when(users.existsByPhoneNumber(input.phoneNumber())).thenReturn(true);
        assertCode(ErrorCode.USER_EXISTED, () -> service.registerNewStoreOwner(input));
        verify(users, never()).save(any());
        verifyNoInteractions(stores, roles, encoder);
    }

    @Test
    void duplicateEmailStopsBeforeLookingUpPhone() {
        when(users.existsByEmail(input.email())).thenReturn(true);
        assertCode(ErrorCode.USER_EXISTED, () -> service.registerNewStoreOwner(input));
        verify(users, never()).existsByPhoneNumber(any());
        verifyNoInteractions(stores);
    }

    @Test
    void missingProfileUsesCurrentUsername() {
        when(current.getCurrentUsername()).thenReturn("owner");
        assertCode(ErrorCode.USER_NOT_EXISTED, service::getMyInfo);
        verify(users).findByEmailOrUsername("owner", "owner");
    }
}
