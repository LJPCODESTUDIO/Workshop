package org.example.workshop.security;

import org.example.workshop.appuser.AppUser;
import org.example.workshop.appuser.AppUserRespository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class WorkshopUserDetailsService implements UserDetailsService {
    private final AppUserRespository appUsers;

    public WorkshopUserDetailsService(AppUserRespository appUsers) {
        this.appUsers = appUsers;
    }

    @Override
    public UserDetails loadUserByUsername(String email) {
        AppUser foundUser = appUsers.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UsernameNotFoundException("User with that email not found"));

        return User.withUsername(foundUser.getEmail())
                .password(foundUser.getPasswordHash())
                .roles(foundUser.getRole().name())
                .build();
    }
}
