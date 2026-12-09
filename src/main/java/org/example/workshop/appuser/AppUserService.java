package org.example.workshop.appuser;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AppUserService {
    private final AppUserRespository appUsers;
    private final PasswordEncoder encoder;

    public AppUserService(AppUserRespository appUsers, PasswordEncoder encoder) {
        this.appUsers = appUsers;
        this.encoder = encoder;
    }

    public boolean emailExists(String email) {
        return appUsers.existsByEmailIgnoreCase(email);
    }

    public void register(String fullName, String email, String password) {
        String passwordHash = encoder.encode(password);
        appUsers.save(new AppUser(fullName, email, passwordHash, Role.STUDENT));
    }
}
