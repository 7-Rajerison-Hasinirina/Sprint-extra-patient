package com.patient.repository;

import com.patient.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {

    Optional<User> findByCin(String cin);

    Optional<User> findByTelephone(String telephone);

    boolean existsByCin(String cin);

    boolean existsByTelephone(String telephone);

    @Query("SELECT DISTINCT u FROM User u JOIN UserRole ur ON ur.user = u JOIN ur.role r WHERE r.libelle = :role")
    List<User> findByRoleLibelle(@Param("role") String role);
}
