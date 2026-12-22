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
class ObligationServiceTest {
    @Mock UserService userService;
    @Mock ObligationRepository repository;
    @Mock CategoryService categoryService;
    @Mock TransactionService transactionService;
    @Mock Jwt jwt;
    @InjectMocks ObligationService service;

    private ObligationEntity obligation() {
        return new ObligationEntity(new AccountEntity("jan", 0.0, "USER"), "Czynsz", 900.0,
                LocalDate.of(2027, 1, 10), new CategoryEntity("Dom", "expense"));
    }

    @Test
    void payingCreatesExpenseTransaction() {
        ObligationEntity obligation = obligation();
        when(repository.findById(2L)).thenReturn(Optional.of(obligation));
        when(userService.getUserAccountId(jwt)).thenReturn(0L);

        service.updateObligation(jwt, 2L);

        assertTrue(obligation.isDone());
        ArgumentCaptor<CreateTransactionDTO> created = ArgumentCaptor.forClass(CreateTransactionDTO.class);
        verify(transactionService).createNewTransaction(eq(jwt), created.capture());
        assertEquals("expense", created.getValue().getTransactionType());
        assertEquals(900.0, created.getValue().getTransactionAmount(), 0.001);
    }

    @Test
    void cannotPayTwice() {
        ObligationEntity obligation = obligation();
        obligation.setDone(true);
        when(repository.findById(2L)).thenReturn(Optional.of(obligation));

        assertThrows(ResponseStatusException.class, () -> service.updateObligation(jwt, 2L));
        verifyNoInteractions(transactionService);
    }

    @Test
    void cannotPaySomeoneElsesObligation() {
        when(repository.findById(2L)).thenReturn(Optional.of(obligation()));
        when(userService.getUserAccountId(jwt)).thenReturn(7L);

        assertThrows(ResponseStatusException.class, () -> service.updateObligation(jwt, 2L));
        verifyNoInteractions(transactionService);
    }

    @Test
    void cannotDeletePaidObligation() {
        ObligationEntity obligation = obligation();
        obligation.setDone(true);
        when(repository.findById(2L)).thenReturn(Optional.of(obligation));

        assertThrows(ResponseStatusException.class, () -> service.deleteObligation(2L));
        verify(repository, never()).deleteById(anyLong());
    }
}
