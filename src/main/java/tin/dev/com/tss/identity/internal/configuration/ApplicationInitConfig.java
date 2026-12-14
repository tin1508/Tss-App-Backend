package tin.dev.com.tss.identity.internal.configuration;

import lombok.experimental.NonFinal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import tin.dev.com.tss.identity.internal.constant.PredefinedRole;
import tin.dev.com.tss.identity.internal.entity.Role;
import tin.dev.com.tss.identity.internal.entity.User;
import tin.dev.com.tss.identity.internal.repository.RoleRepository;
import tin.dev.com.tss.identity.internal.repository.UserRepository;

import java.util.List;

@Configuration
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class ApplicationInitConfig {

    PasswordEncoder passwordEncoder;

    @NonFinal
    @Value("${admin.email}")
    String ADMIN_EMAIL;

    @NonFinal
    @Value("${admin.password}")
    String ADMIN_PASSWORD;

    @Bean
    ApplicationRunner applicationRunner(UserRepository userRepository, RoleRepository roleRepository) {
        return args -> {
            log.info("Initializing application.....");

            //initialize predefined roles
            initializeRoles(roleRepository);

            //initialize administrator
            initializeAdmin(userRepository, roleRepository);

            log.info("Application initialization completed.");
        };

    }

    private void initializeRoles(RoleRepository roleRepository){
        List<String> predefinedRoles = List.of(
                PredefinedRole.USER_ROLE,
                PredefinedRole.ADMIN_ROLE,
                PredefinedRole.STORE_OWNER_ROLE,
                PredefinedRole.MANAGER_ROLE,
                PredefinedRole.STAFF_ROLE
        );

        for(String roleName : predefinedRoles){
            if(!roleRepository.existsById(roleName)){
                Role role = Role.builder()
                        .name(roleName)
                        .description(roleName + " role")
                        .build();
                roleRepository.save(role);
                log.info("Created role: {}", roleName);
            }

        }
    }
    private void initializeAdmin(UserRepository userRepository, RoleRepository roleRepository){
        if (userRepository.findByEmailOrUsername(ADMIN_EMAIL, ADMIN_EMAIL).isPresent()) {
            log.info("Administrator already exists.");
            return;
        }
        Role adminRole = roleRepository.findById(PredefinedRole.ADMIN_ROLE)
                .orElseThrow(() -> new IllegalStateException(
                        "ADMIN role was not initialized"
                ));
        User admin = User.builder()
                .email(ADMIN_EMAIL)
                .username(ADMIN_EMAIL)
                .fullName("Hoang Dev Admin")
                .password(passwordEncoder.encode(ADMIN_PASSWORD))
                .emailVerified(true)
                .authProvider("LOCAL")
                .build();

        admin.addRole(adminRole);
        userRepository.save(admin);
        log.info("Initial administrator account created successfully.");
    }
}
