package pl.finances.finances_app.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;
import jakarta.persistence.EntityNotFoundException;
import pl.finances.finances_app.dto.*;
import pl.finances.finances_app.dto.requestsAndResponsesDto.*;
import pl.finances.finances_app.repositories.*;
import pl.finances.finances_app.repositories.entities.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock AccountRepository repository;
    @Mock Jwt jwt;
    @InjectMocks UserService service;

    @Test
    void readsSaldo() {
        when(repository.findById(1L)).thenReturn(Optional.of(new AccountEntity("jan", 50.0, "USER")));

        assertEquals(50.0, service.getUserSaldo(1L), 0.001);
    }

    @Test
    void unknownUserIsRejected() {
        when(jwt.getSubject()).thenReturn("nikt");
        when(repository.findByUsername("nikt")).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> service.getUserAccountId(jwt));
    }
}
