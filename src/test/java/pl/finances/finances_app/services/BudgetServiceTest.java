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
class BudgetServiceTest {
    @Mock UserService userService;
    @Mock BudgetRepository repository;
    @Mock CategoryService categoryService;
    @InjectMocks BudgetService service;

    @Test
    void createsEightDefaultBudgets() {
        when(categoryService.findCategoryById(anyLong()))
                .thenReturn(Optional.of(new CategoryEntity("Dom", "expense")));

        service.createDefaultBudgets(new AccountEntity("jan", 0.0, "USER"));

        verify(repository, times(8)).save(any(BudgetEntity.class));
    }

    @Test
    void missingCategoryStopsCreation() {
        assertThrows(EntityNotFoundException.class,
                () -> service.createDefaultBudgets(new AccountEntity("jan", 0.0, "USER")));
        verifyNoInteractions(repository);
    }
}
