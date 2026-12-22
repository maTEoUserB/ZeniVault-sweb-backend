package pl.finances.finances_app.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import pl.finances.finances_app.config.JwtUtil;
import pl.finances.finances_app.repositories.UserRepository;
import pl.finances.finances_app.repositories.entities.UserEntity;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    @Mock UserRepository userRepository;
    @Mock PasswordEncoder passwordEncoder;
    @Mock AccountService accountService;
    @InjectMocks AuthService authService;

    @Test
    void registerRejectsExistingEmail() {
        when(userRepository.findByEmail("jan@mail.com")).thenReturn(Optional.of(new UserEntity()));

        assertThrows(RuntimeException.class,
                () -> authService.register("jan", "jan@mail.com", "haslo123", "Jan", "Kowalski"));
        verify(userRepository, never()).save(any());
        verifyNoInteractions(accountService);
    }

    @Test
    void loginReturnsTokenForCorrectPassword() {
        String secret = "testowy-klucz-ktory-ma-co-najmniej-32-znaki";
        ReflectionTestUtils.setField(authService, "jwtSecret", secret);
        UserEntity user = new UserEntity();
        user.setUsername("jan");
        user.setPassword("hash");
        user.setRole("USER");
        when(userRepository.findByUsername("jan")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("haslo123", "hash")).thenReturn(true);

        String token = authService.login("jan", "haslo123");

        assertEquals("jan", JwtUtil.validateToken(token, secret).getSubject());
    }

    @Test
    void loginRejectsWrongPassword() {
        UserEntity user = new UserEntity();
        user.setPassword("hash");
        when(userRepository.findByUsername("jan")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("zle", "hash")).thenReturn(false);

        assertThrows(RuntimeException.class, () -> authService.login("jan", "zle"));
    }
}
