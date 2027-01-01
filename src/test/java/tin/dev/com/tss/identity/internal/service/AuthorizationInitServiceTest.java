package tin.dev.com.tss.identity.internal.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import tin.dev.com.tss.identity.internal.entity.Permission;
import tin.dev.com.tss.identity.internal.entity.Role;
import tin.dev.com.tss.identity.internal.entity.User;
import tin.dev.com.tss.identity.internal.repository.PermissionRepository;
import tin.dev.com.tss.identity.internal.repository.RoleRepository;
import tin.dev.com.tss.identity.internal.repository.UserRepository;

class AuthorizationInitServiceTest {
    @Test
    void existingAdminAndDefaultsAreNotRecreated() {
        var permissions = mock(PermissionRepository.class);
        var roles = mock(RoleRepository.class);
        var users = mock(UserRepository.class);
        var service = new AuthorizationInitService(permissions, roles, users, mock(PasswordEncoder.class));
        ReflectionTestUtils.setField(service, "ADMIN_EMAIL", "admin@example.org");
        var adminRole = Role.builder().name("ADMIN").build();
        var admin = User.builder().roles(Set.of(adminRole)).build();
        when(permissions.findById(anyString()))
                .thenAnswer(call -> Optional.of(
                        Permission.builder().name(call.getArgument(0)).build()));
        when(roles.findById(anyString()))
                .thenAnswer(call ->
                        Optional.of(Role.builder().name(call.getArgument(0)).build()));
        when(users.findByEmailOrUsername("admin@example.org", "admin@example.org"))
                .thenReturn(Optional.of(admin));
        service.initialize();
        verify(users).findByEmailOrUsername("admin@example.org", "admin@example.org");
        verify(users, never()).save(any());
        verify(roles, never()).save(any());
        verify(permissions, never()).save(any());
    }
}
