
package org.example.bioguard.service;

import org.example.bioguard.entity.Role;
import org.example.bioguard.entity.User;
import org.example.bioguard.exception.EmailAlreadyExistsException;
import org.example.bioguard.exception.InvalidCredentialsException;
import org.example.bioguard.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private WalletService walletService;

    @InjectMocks
    private UserService userService;

    @Test
    void registerUserSuccessfully() {

        when(userRepository.existsByEmail("test@example.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("StrongPassword123"))
                .thenReturn("hashed-password");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.registerUser(
                "John",
                "Smith",
                "test@example.com",
                "StrongPassword123"
        );

        assertNotNull(result);
        assertEquals("John", result.getFirstName());
        assertEquals("Smith", result.getLastName());
        assertEquals("test@example.com", result.getEmail());
        assertEquals("hashed-password", result.getPasswordHash());
        assertEquals(Role.USER, result.getRole());

        verify(userRepository).save(any(User.class));
        verify(passwordEncoder).encode("StrongPassword123");

        // Verify that registration automatically creates a wallet.
        verify(walletService).createWallet("test@example.com");
    }

    @Test
    void registerUserRejectsDuplicateEmail() {

        when(userRepository.existsByEmail("test@example.com"))
                .thenReturn(true);

        assertThrows(
                EmailAlreadyExistsException.class,
                () -> userService.registerUser(
                        "John",
                        "Smith",
                        "test@example.com",
                        "StrongPassword123"
                )
        );

        verify(userRepository, never()).save(any(User.class));
        verify(walletService, never()).createWallet(anyString());
    }

    @Test
    void loginUserSuccessfully() {

        User user = new User();
        user.setEmail("test@example.com");
        user.setPasswordHash("hashed-password");
        user.setAccountLocked(false);

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "StrongPassword123",
                "hashed-password"
        )).thenReturn(true);

        User result = userService.loginUser(
                "test@example.com",
                "StrongPassword123"
        );

        assertNotNull(result);
        assertEquals("test@example.com", result.getEmail());

        verify(passwordEncoder).matches(
                "StrongPassword123",
                "hashed-password"
        );
    }

    @Test
    void loginUserRejectsIncorrectPassword() {

        User user = new User();
        user.setEmail("test@example.com");
        user.setPasswordHash("hashed-password");

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "WrongPassword123",
                "hashed-password"
        )).thenReturn(false);

        assertThrows(
                InvalidCredentialsException.class,
                () -> userService.loginUser(
                        "test@example.com",
                        "WrongPassword123"
                )
        );
    }

    @Test
    void loginUserRejectsUnknownEmail() {

        when(userRepository.findByEmail("unknown@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                InvalidCredentialsException.class,
                () -> userService.loginUser(
                        "unknown@example.com",
                        "StrongPassword123"
                )
        );

        verify(passwordEncoder, never()).matches(any(), any());
    }

    @Test
    void loginUserRejectsLockedAccount() {

        User user = new User();
        user.setEmail("test@example.com");
        user.setPasswordHash("hashed-password");
        user.setAccountLocked(true);

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "StrongPassword123",
                "hashed-password"
        )).thenReturn(true);

        assertThrows(
                InvalidCredentialsException.class,
                () -> userService.loginUser(
                        "test@example.com",
                        "StrongPassword123"
                )
        );

        verify(passwordEncoder).matches(
                "StrongPassword123",
                "hashed-password"
        );
    }

    @Test
    void resetPasswordSuccessfully() {

        User user = new User();
        user.setEmail("test@example.com");
        user.setPasswordHash("old-hash");

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.encode("NewStrongPassword123"))
                .thenReturn("new-hash");

        userService.resetPassword(
                "test@example.com",
                "NewStrongPassword123"
        );

        assertEquals("new-hash", user.getPasswordHash());

        verify(userRepository).save(user);
        verify(passwordEncoder).encode("NewStrongPassword123");
    }

    @Test
    void resetPasswordRejectsShortPassword() {

        User user = new User();
        user.setEmail("test@example.com");

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        assertThrows(
                IllegalArgumentException.class,
                () -> userService.resetPassword(
                        "test@example.com",
                        "Short123"
                )
        );

        verify(userRepository, never()).save(any(User.class));
    }
}
