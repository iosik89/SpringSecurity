package com.itk.configuration;

import com.itk.model.entities.User;
import com.itk.model.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DefaultUserAdmin implements CommandLineRunner {

    private final PasswordEncoder passwordEncoder;

    private final UserRepository userRepository;

    @Override
    public void run(String... args) throws Exception {

        if (userRepository.findByEmail("admin@itk.com").isEmpty()) {

            User admin = new User();
            admin.setUsername("PrimaryAdmin");
            admin.setEmail("admin@itk.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(User.Role.SUPER_ADMIN);
            userRepository.save(admin);
            System.out.println(">>> Дефолтный админ создан: admin@itk.com / admin123");

        }

    }
}
