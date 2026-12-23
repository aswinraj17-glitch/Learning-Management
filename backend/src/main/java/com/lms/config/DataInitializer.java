package com.lms.config;

import com.lms.entity.Role;
import com.lms.entity.User;
import com.lms.repository.RoleRepository;
import com.lms.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(RoleRepository roleRepository,
                           UserRepository userRepository,
                           PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        List<String> roleNames = List.of("ROLE_ADMIN", "ROLE_INSTRUCTOR", "ROLE_LEARNER", "ROLE_EVALUATOR");
        for (String name : roleNames) {
            roleRepository.findByName(name).orElseGet(() -> roleRepository.save(new Role(name)));
        }

        seedUserIfMissing("Platform Admin", "admin@lms.com", "admin123", "ROLE_ADMIN");
        seedUserIfMissing("Demo Evaluator", "evaluator@lms.com", "eval123", "ROLE_EVALUATOR");
    }

    private void seedUserIfMissing(String fullName, String email, String rawPassword, String roleName) {
        if (!userRepository.existsByEmail(email)) {
            Role role = roleRepository.findByName(roleName).orElseThrow();
            User user = new User();
            user.setFullName(fullName);
            user.setEmail(email);
            user.setPassword(passwordEncoder.encode(rawPassword));
            user.setRole(role);
            user.setActive(true);
            userRepository.save(user);
        }
    }
}
