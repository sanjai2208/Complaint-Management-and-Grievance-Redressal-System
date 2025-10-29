package com.project.cms.dev;

import com.project.cms.model.Role;
import com.project.cms.user.UserRepo;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("dev")
public class DevRoleSeeder implements CommandLineRunner {
    private final UserRepo repo;
    public DevRoleSeeder(UserRepo repo) { this.repo = repo; }

    @Override @Transactional
    public void run(String... args) {
        grant("staff@example.com", Role.STAFF);
        // grant("admin@example.com", Role.ADMIN);
    }

    private void grant(String email, Role role) {
        repo.findByEmail(email.toLowerCase()).ifPresent(u -> {
            if (!u.getRoles().contains(role)) {
                u.getRoles().add(role);
                repo.save(u);
                System.out.println("Granted " + role + " to " + email);
            }
        });
    }
}