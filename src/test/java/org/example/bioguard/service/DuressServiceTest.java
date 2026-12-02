
package org.example.bioguard.service;

import org.example.bioguard.entity.DuressCredential;
import org.example.bioguard.entity.User;
import org.example.bioguard.repository.DuressCredentialRepository;
import org.example.bioguard.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DuressServiceTest {

    @Mock
    private DuressCredentialRepository duressCredentialRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private DuressEventService duressEventService;

    @Mock
    private AuditLogService auditLogService;

    @Mock
    private DuressCredential credential;

    @Mock
    private User user;

    private DuressService duressService;

    private UUID userId;

    @BeforeEach
    void setUp() {
        duressService = new DuressService(
                duressCredentialRepository,
                userRepository,
                passwordEncoder,
                duressEventService,
                auditLogService
        );

        userId = UUID.randomUUID();
    }

    @Test
    void registerDuressPinSuccessfully() {

        when(duressCredentialRepository.existsByUserId(userId))
                .thenReturn(false);

        when(passwordEncoder.encode("123456"))
                .thenReturn("hashed-pin");

        duressService.registerDuressPin(userId, "123456");

        ArgumentCaptor<DuressCredential> captor =
                ArgumentCaptor.forClass(DuressCredential.class);

        verify(duressCredentialRepository).save(captor.capture());

        assertEquals("hashed-pin", captor.getValue().getPinHash());

        verify(passwordEncoder).encode("123456");
    }

    @Test
    void registerDuressPinRejectsInvalidPins() {

        assertThrows(
                IllegalArgumentException.class,
                () -> duressService.registerDuressPin(userId, "12345")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> duressService.registerDuressPin(userId, "1234567")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> duressService.registerDuressPin(userId, null)
        );

        verifyNoInteractions(duressCredentialRepository);
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void registerDuressPinRejectsDuplicateRegistration() {

        when(duressCredentialRepository.existsByUserId(userId))
                .thenReturn(true);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> duressService.registerDuressPin(userId, "123456")
        );

        assertEquals(
                "A duress PIN has already been registered.",
                exception.getMessage()
        );

        verify(duressCredentialRepository, never()).save(any());
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void verifyDuressPinSuccessfullyLocksAccountAndRecordsIncident() {

        when(duressCredentialRepository.findByUserId(userId))
                .thenReturn(Optional.of(credential));

        when(credential.getPinHash()).thenReturn("hashed-pin");

        when(passwordEncoder.matches("123456", "hashed-pin"))
                .thenReturn(true);

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(user.getId()).thenReturn(userId);
        when(user.getEmail()).thenReturn("test@example.com");

        boolean result = duressService.verifyDuressPin(userId, "123456");

        assertTrue(result);

        verify(user).setAccountLocked(true);
        verify(userRepository).save(user);

        verify(duressEventService).recordDuressEvent(userId);

        verify(auditLogService).logEvent(
                "test@example.com",
                "DURESS_PIN_TRIGGERED",
                "USER",
                userId.toString(),
                "Duress PIN verified. Account locked and security incident flagged for review.",
                "FLAGGED_FOR_REVIEW"
        );
    }

    @Test
    void verifyDuressPinReturnsFalseForIncorrectPin() {

        when(duressCredentialRepository.findByUserId(userId))
                .thenReturn(Optional.of(credential));

        when(credential.getPinHash()).thenReturn("hashed-pin");

        when(passwordEncoder.matches("111111", "hashed-pin"))
                .thenReturn(false);

        boolean result = duressService.verifyDuressPin(userId, "111111");

        assertFalse(result);

        verifyNoInteractions(userRepository);
        verifyNoInteractions(duressEventService);
        verifyNoInteractions(auditLogService);
    }

    @Test
    void verifyDuressPinReturnsFalseWhenNoCredentialExists() {

        when(duressCredentialRepository.findByUserId(userId))
                .thenReturn(Optional.empty());

        boolean result = duressService.verifyDuressPin(userId, "123456");

        assertFalse(result);

        verifyNoInteractions(passwordEncoder);
        verifyNoInteractions(userRepository);
        verifyNoInteractions(duressEventService);
        verifyNoInteractions(auditLogService);
    }

    @Test
    void verifyDuressPinRejectsMalformedPins() {

        assertFalse(duressService.verifyDuressPin(userId, "12345"));

        assertFalse(duressService.verifyDuressPin(userId, "1234567"));

        assertFalse(duressService.verifyDuressPin(userId, "abcdef"));

        assertFalse(duressService.verifyDuressPin(userId, null));

        verifyNoInteractions(duressCredentialRepository);
        verifyNoInteractions(passwordEncoder);
        verifyNoInteractions(userRepository);
        verifyNoInteractions(duressEventService);
        verifyNoInteractions(auditLogService);
    }

    @Test
    void verifyDuressPinRejectsMissingUser() {

        when(duressCredentialRepository.findByUserId(userId))
                .thenReturn(Optional.of(credential));

        when(credential.getPinHash()).thenReturn("hashed-pin");

        when(passwordEncoder.matches("123456", "hashed-pin"))
                .thenReturn(true);

        when(userRepository.findById(userId))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> duressService.verifyDuressPin(userId, "123456")
        );

        assertEquals("User not found.", exception.getMessage());

        verify(userRepository, never()).save(any());
        verifyNoInteractions(duressEventService);
        verifyNoInteractions(auditLogService);
    }
}
