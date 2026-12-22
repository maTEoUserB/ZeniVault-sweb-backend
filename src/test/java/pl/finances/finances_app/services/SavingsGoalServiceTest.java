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
class SavingsGoalServiceTest {
    @Mock UserService userService;
    @Mock SavingsGoalRepository repository;
    @Mock Jwt jwt;
    @InjectMocks SavingsGoalService service;

    private final AccountEntity account = new AccountEntity("jan", 0.0, "USER");

    private SavingsGoalEntity goal() {
        return new SavingsGoalEntity("Wakacje", account, 100.0, 1000.0, LocalDate.of(2027, 6, 1));
    }

    @Test
    void balanceIsZeroWithoutGoals() {
        when(userService.findUserById(1L)).thenReturn(Optional.of(account));

        assertEquals(0.0, service.getCurrentSavingsBalance(1L), 0.001);
    }

    @Test
    void balanceSumsAllGoals() {
        AccountEntity withGoals = mock(AccountEntity.class);
        when(withGoals.getSavingsGoals()).thenReturn(Set.of(goal(), goal()));
        when(userService.findUserById(1L)).thenReturn(Optional.of(withGoals));

        assertEquals(200.0, service.getCurrentSavingsBalance(1L), 0.001);
    }

    @Test
    void updatesAmount() {
        SavingsGoalEntity goal = goal(); // właściciel ma id = 0
        when(repository.findById(3L)).thenReturn(Optional.of(goal));
        when(userService.getUserAccountId(jwt)).thenReturn(0L);

        service.updateSavingGoal(jwt, 3L, Map.of("currentAmount", 250));

        assertEquals(250.0, goal.getCurrentAmount(), 0.001);
        verify(repository).save(goal);
    }

    @Test
    void rejectsUnknownField() {
        when(repository.findById(3L)).thenReturn(Optional.of(goal()));
        when(userService.getUserAccountId(jwt)).thenReturn(0L);

        assertThrows(IllegalArgumentException.class,
                () -> service.updateSavingGoal(jwt, 3L, Map.of("owner", "x")));
        verify(repository, never()).save(any());
    }

    @Test
    void cannotDeleteSomeoneElsesGoal() {
        when(repository.existsById(3L)).thenReturn(true);
        when(repository.findById(3L)).thenReturn(Optional.of(goal()));
        when(userService.getUserAccountId(jwt)).thenReturn(7L);

        assertThrows(ResponseStatusException.class, () -> service.deleteSavingGoalById(jwt, 3L));
        verify(repository, never()).deleteById(anyLong());
    }

    @Test
    void deletingMissingGoalReturnsNotFound() {
        assertEquals(HttpStatus.NOT_FOUND, service.deleteSavingGoalById(jwt, 3L).getStatusCode());
    }
}
