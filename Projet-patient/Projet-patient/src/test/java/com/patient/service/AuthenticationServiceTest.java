package com.patient.service;

import com.patient.entity.Role;
import com.patient.entity.User;
import com.patient.entity.UserRole;
import com.patient.repository.UserRepository;
import com.patient.repository.UserRoleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserRoleRepository userRoleRepository;

    @InjectMocks
    private AuthenticationService authenticationService;

    @Test
    void authenticatesPatientWithMatchingCinAndPassword() {
        User user = new User();
        user.setId(1);
        user.setCin("123456789");
        user.setMdp("patient");

        Role role = new Role();
        role.setLibelle("PATIENT");
        UserRole userRole = new UserRole();
        userRole.setRole(role);

        when(userRepository.findByCin("123456789")).thenReturn(Optional.of(user));
        when(userRoleRepository.findByUser(user)).thenReturn(List.of(userRole));

        Optional<AuthenticationService.AuthenticatedUser> result =
                authenticationService.authenticate("123456789", "patient");

        assertTrue(result.isPresent());
        assertEquals(1, result.get().id());
        assertEquals("patient", result.get().role());
    }

    @Test
    void rejectsIncorrectPasswordWithoutLoadingRoles() {
        User user = new User();
        user.setMdp("patient");
        when(userRepository.findByCin("123456789")).thenReturn(Optional.of(user));

        assertFalse(authenticationService.authenticate("123456789", "incorrect").isPresent());
        verifyNoInteractions(userRoleRepository);
    }

    @Test
    void rejectsUserWithMultipleRoles() {
        User user = new User();
        user.setMdp("patient");
        when(userRepository.findByCin("123456789")).thenReturn(Optional.of(user));
        when(userRoleRepository.findByUser(user)).thenReturn(List.of(new UserRole(), new UserRole()));

        assertFalse(authenticationService.authenticate("123456789", "patient").isPresent());
        verify(userRoleRepository).findByUser(user);
    }
}
