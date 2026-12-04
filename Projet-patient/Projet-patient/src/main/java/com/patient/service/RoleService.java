package com.patient.service;

import com.patient.entity.Role;
import com.patient.repository.RoleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class RoleService {

    private final RoleRepository roleRepository;

    public RoleService(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    public List<Role> findAll() {
        return roleRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Role> findById(Integer id) {
        return roleRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<Role> findByLibelle(String libelle) {
        return roleRepository.findByLibelle(libelle);
    }

    public Role create(Role role) {
        if (roleRepository.existsByLibelle(role.getLibelle())) {
            throw new IllegalArgumentException("Ce rôle existe déjà.");
        }
        role.setId(null);
        return roleRepository.save(role);
    }

    public Role update(Integer id, Role role) {
        Role existing = roleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Rôle introuvable : " + id));

        Optional<Role> roleWithLibelle = roleRepository.findByLibelle(role.getLibelle());
        if (roleWithLibelle.isPresent() && !roleWithLibelle.get().getId().equals(id)) {
            throw new IllegalArgumentException("Ce rôle existe déjà.");
        }

        existing.setLibelle(role.getLibelle());
        return roleRepository.save(existing);
    }

    public void deleteById(Integer id) {
        if (!roleRepository.existsById(id)) {
            throw new IllegalArgumentException("Rôle introuvable : " + id);
        }
        roleRepository.deleteById(id);
    }
}
