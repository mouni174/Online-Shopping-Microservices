package com.ecommerce.userservice.service;

import com.ecommerce.userservice.entity.User;
import com.ecommerce.userservice.exception.UserNotFoundException;
import com.ecommerce.userservice.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void registerUserSavesWithoutClientId() {
        User user = new User("Ada", "ada@example.com", "+15551234567");
        user.setId(42L);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.registerUser(user);

        assertNull(result.getId());
        verify(userRepository).save(user);
    }

    @Test
    void getAllUsersReturnsRepositoryResults() {
        List<User> users = List.of(new User("Ada", "ada@example.com", "+15551234567"));
        when(userRepository.findAll()).thenReturn(users);

        assertEquals(users, userService.getAllUsers());
    }

    @Test
    void getUserByIdReturnsUser() {
        User user = new User("Ada", "ada@example.com", "+15551234567");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        assertEquals(user, userService.getUserById(1L));
    }

    @Test
    void getUserByIdThrowsWhenMissing() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.getUserById(1L));
    }

    @Test
    void updateUserCopiesMutableFields() {
        User existing = new User("Ada", "ada@example.com", "+15551234567");
        User update = new User("Grace", "grace@example.com", "+15557654321");
        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(userRepository.save(existing)).thenReturn(existing);

        User result = userService.updateUser(1L, update);

        assertEquals("Grace", result.getName());
        assertEquals("grace@example.com", result.getEmail());
        assertEquals("+15557654321", result.getPhone());
    }

    @Test
    void deleteUserDeletesExistingUser() {
        User user = new User("Ada", "ada@example.com", "+15551234567");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        userService.deleteUser(1L);

        verify(userRepository).delete(user);
    }
}
