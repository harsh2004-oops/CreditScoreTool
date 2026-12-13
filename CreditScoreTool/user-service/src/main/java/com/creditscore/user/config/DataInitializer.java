package com.creditscore.user.config;

import com.creditscore.common.security.AuthUser;
import com.creditscore.user.entity.User;
import com.creditscore.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Seeds a demo bank-officer account so the OFFICER role can be tried out. Change the password via app.seed.officer-password. */
@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedOfficer(UserRepository repo, PasswordEncoder encoder,
                                  @Value("${app.seed.officer-password:Officer@123}") String password) {
        return args -> {
            if (!repo.existsByUsername("officer")) {
                User officer = new User();
                officer.setUsername("officer");
                officer.setEmail("officer@creditscore.local");
                officer.setPassword(encoder.encode(password));
                officer.setRole(AuthUser.OFFICER);
                repo.save(officer);
            }
        };
    }
}
