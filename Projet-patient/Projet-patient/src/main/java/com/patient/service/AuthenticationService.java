package com.patient.service;

import com.patient.entity.User;
import com.patient.entity.UserRole;
import com.patient.repository.UserRepository;
import com.patient.repository.UserRoleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class AuthenticationService {

    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;

    public AuthenticationService(UserRepository userRepository, UserRoleRepository userRoleRepository) {
        this.userRepository = userRepository;
        this.userRoleRepository = userRoleRepository;
    }

    @Transactional(readOnly = true)
    public Optional<AuthenticatedUser> authenticate(String cin, String password) {
        if (cin == null || password == null) {
            return Optional.empty();
        }

        Optional<User> matchingUser = userRepository.findByCin(cin)
                .filter(user -> password.equals(user.getMdp()));
        if (matchingUser.isEmpty()) {
            return Optional.empty();
        }

        List<UserRole> roles = userRoleRepository.findByUser(matchingUser.get());
        if (roles.size() != 1 || roles.get(0).getRole().getLibelle() == null) {
            return Optional.empty();
        }

        String role = roles.get(0).getRole().getLibelle().toLowerCase(Locale.ROOT);
        if (!role.equals("patient") && !role.equals("medecin")) {
            return Optional.empty();
        }

        return Optional.of(new AuthenticatedUser(matchingUser.get().getId(), matchingUser.get().getCin(), role));
    }

    public record AuthenticatedUser(Integer id, String cin, String role) {
    }
}
