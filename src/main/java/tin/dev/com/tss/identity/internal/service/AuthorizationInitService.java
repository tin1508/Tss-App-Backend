package tin.dev.com.tss.identity.internal.service;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import tin.dev.com.tss.identity.internal.constant.PredefinedPermission;
import tin.dev.com.tss.identity.internal.constant.PredefinedRole;
import tin.dev.com.tss.identity.internal.constant.PredefinedRolePermission;
import tin.dev.com.tss.identity.internal.entity.Permission;
import tin.dev.com.tss.identity.internal.entity.Role;
import tin.dev.com.tss.identity.internal.entity.User;
import tin.dev.com.tss.identity.internal.repository.PermissionRepository;
import tin.dev.com.tss.identity.internal.repository.RoleRepository;
import tin.dev.com.tss.identity.internal.repository.UserRepository;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthorizationInitService {
    PermissionRepository permissions;
    RoleRepository roles;
    UserRepository users;
    PasswordEncoder encoder;

    @NonFinal
    @Value("${admin.email}")
    String ADMIN_EMAIL;

    @NonFinal
    @Value("${admin.password}")
    String ADMIN_PASSWORD;

    @Transactional
    public void initialize() {
        var permissionCatalog = initializePermissions();
        initializeRoles(permissionCatalog);
        initializeAdmin();
    }

    private Map<String, Permission> initializePermissions() {
        Map<String, Permission> catalog = new HashMap<>();
        for (String name : PredefinedPermission.ALL) {
            Permission p = permissions
                    .findById(name)
                    .orElseGet(() -> permissions.save(Permission.builder()
                            .name(name)
                            .description(name.replace('_', ' '))
                            .build()));
            catalog.put(name, p);
        }
        return catalog;
    }

    private void initializeRoles(Map<String, Permission> catalog) {
        PredefinedRolePermission.DEFAULTS.forEach((name, required) -> {
            var existing = roles.findById(name);
            Role role = existing.orElseGet(
                    () -> Role.builder().name(name).description(name + " role").build());
            if (existing.isEmpty()) {
                assignDefaults(role, required, catalog);
                roles.save(role);
            }
        });
    }

    private void assignDefaults(Role role, Set<String> required, Map<String, Permission> catalog) {
        Set<String> present =
                role.getPermissions().stream().map(Permission::getName).collect(Collectors.toSet());
        for (String name : required) {
            Permission p = catalog.get(name);
            if (p == null) throw new IllegalStateException("Unknown permission: " + name);
            if (present.add(name)) role.getPermissions().add(p);
        }
    }

    private void initializeAdmin() {
        if (ADMIN_EMAIL.isBlank()) throw new IllegalStateException("Missing admin email");
        var admin = users.findByEmailOrUsername(ADMIN_EMAIL, ADMIN_EMAIL);
        if (admin.isPresent()) {
            boolean adminValid =
                    admin.get().getRoles().stream().anyMatch(r -> PredefinedRole.ADMIN_ROLE.equals(r.getName()));
            if (!adminValid) throw new IllegalStateException("Admin identifier already in use");
            return;
        }
        if (ADMIN_PASSWORD.isBlank()) throw new IllegalStateException("Missing admin password");
        Role role = roles.findById(PredefinedRole.ADMIN_ROLE).orElseThrow();
        User user = User.builder()
                .email(ADMIN_EMAIL)
                .username(ADMIN_EMAIL)
                .fullName("TSS ADMIN")
                .emailVerified(true)
                .authProvider("LOCAL")
                .password(encoder.encode(ADMIN_PASSWORD))
                .build();
        user.activate();
        user.addRole(role);
        users.save(user);
    }
}
