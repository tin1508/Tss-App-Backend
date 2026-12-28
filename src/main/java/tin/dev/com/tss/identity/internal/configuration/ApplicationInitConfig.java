package tin.dev.com.tss.identity.internal.configuration;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import tin.dev.com.tss.identity.internal.constant.PredefinedRole;
import tin.dev.com.tss.identity.internal.entity.Role;
import tin.dev.com.tss.identity.internal.entity.User;
import tin.dev.com.tss.identity.internal.repository.RoleRepository;
import tin.dev.com.tss.identity.internal.repository.UserRepository;
import tin.dev.com.tss.identity.internal.service.AuthorizationInitService;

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
    ApplicationRunner applicationRunner(AuthorizationInitService service) {
        return args -> service.initialize();
    }


}
