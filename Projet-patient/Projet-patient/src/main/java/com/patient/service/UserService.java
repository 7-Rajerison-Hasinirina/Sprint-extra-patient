package com.patient.service;

import com.patient.entity.User;
import com.patient.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<User> findById(Integer id) {
        return userRepository.findById(id);
    }

    public User create(User user) {
        validatePassword(user.getMdp());
        if (userRepository.existsByCin(user.getCin())) {
            throw new IllegalArgumentException("Ce CIN existe déjà.");
        }
        if (userRepository.existsByTelephone(user.getTelephone())) {
            throw new IllegalArgumentException("Ce téléphone existe déjà.");
        }
        user.setId(null);
        return userRepository.save(user);
    }

    private void validatePassword(String password) {
        if (password == null || password.isBlank() || password.length() > 50) {
            throw new IllegalArgumentException("Le mot de passe doit contenir entre 1 et 50 caractères.");
        }
    }

    public User update(Integer id, User user) {
        User existing = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable : " + id));

        Optional<User> userWithCin = userRepository.findByCin(user.getCin());
        if (userWithCin.isPresent() && !userWithCin.get().getId().equals(id)) {
            throw new IllegalArgumentException("Ce CIN existe déjà.");
        }

        existing.setNom(user.getNom());
        existing.setDateNaissance(user.getDateNaissance());
        existing.setAdresse(user.getAdresse());
        existing.setCin(user.getCin());
        existing.setTelephone(user.getTelephone());
        return userRepository.save(existing);
    }

    public void deleteById(Integer id) {
        if (!userRepository.existsById(id)) {
            throw new IllegalArgumentException("Utilisateur introuvable : " + id);
        }
        userRepository.deleteById(id);
    }
}
