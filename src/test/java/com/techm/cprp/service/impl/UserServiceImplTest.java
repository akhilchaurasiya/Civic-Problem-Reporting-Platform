package com.techm.cprp.service.impl;


import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.techm.cprp.entity.Role;
import com.techm.cprp.entity.User;
import com.techm.cprp.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    private User user;

    @BeforeEach
    void setUp() {

        user = new User();

        user.setId(1L);
        user.setUsername("Test User");
        user.setEmail("citizen@example.com");
        user.setPassword("encoded-password");
        user.setRole(Role.CITIZEN);
    }

    @Test
    void registerUser_ShouldSaveUser() {

        userService.registerUser(user);

        verify(userRepository, times(1)).save(user);
    }

    @Test
    void emailExists_ShouldReturnTrue_WhenEmailExists() {

        when(userRepository.existsByEmail(user.getEmail()))
                .thenReturn(true);

        boolean result = userService.emailExists(user.getEmail());

        assertTrue(result);
    }

    @Test
    void emailExists_ShouldReturnFalse_WhenEmailDoesNotExist() {

        when(userRepository.existsByEmail("unknown@example.com"))
                .thenReturn(false);

        boolean result =
                userService.emailExists("unknown@example.com");

        assertFalse(result);
    }

    @Test
    void findById_ShouldReturnUser_WhenUserExists() {

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        User result = userService.findById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("citizen@example.com", result.getEmail());
    }

    @Test
    void findById_ShouldReturnNull_WhenUserDoesNotExist() {

        when(userRepository.findById(99L))
                .thenReturn(Optional.empty());

        User result = userService.findById(99L);

        assertNull(result);
    }
}
