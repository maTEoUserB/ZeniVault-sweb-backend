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
class TransactionServiceTest {
    @Mock UserService userService;
    @Mock TransactionRepository transactionRepository;
    @Mock CategoryService categoryService;
    @Mock Jwt jwt;
    @InjectMocks TransactionService service;

    private final AccountEntity account = new AccountEntity("jan", 1000.0, "USER");

    private CreateTransactionDTO dto(String type) {
        return new CreateTransactionDTO("Zakupy", 200.0, "", 8L, type, LocalDateTime.now());
    }

    private void givenAccountAndCategory() {
        when(userService.getUserAccountId(jwt)).thenReturn(1L);
        when(userService.findUserById(1L)).thenReturn(Optional.of(account));
        when(categoryService.findCategoryById(8L)).thenReturn(Optional.of(new CategoryEntity("Jedzenie", "expense")));
    }

    @Test
    void expenseDecreasesSaldo() {
        givenAccountAndCategory();

        var response = service.createNewTransaction(jwt, dto("expense"));

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(800.0, account.getSaldo(), 0.001);
        verify(transactionRepository).save(any(TransactionEntity.class));
    }

    @Test
    void incomeIncreasesSaldo() {
        givenAccountAndCategory();

        service.createNewTransaction(jwt, dto("income"));

        assertEquals(1200.0, account.getSaldo(), 0.001);
    }

    @Test
    void unknownCategoryIsRejected() {
        when(userService.getUserAccountId(jwt)).thenReturn(1L);
        when(userService.findUserById(1L)).thenReturn(Optional.of(account));

        assertThrows(EntityNotFoundException.class, () -> service.createNewTransaction(jwt, dto("expense")));
        verifyNoInteractions(transactionRepository);
    }

    @Test
    void deletingExpenseReturnsMoney() {
        TransactionEntity transaction = mock(TransactionEntity.class);
        AccountEntity owner = mock(AccountEntity.class);
        when(owner.getId()).thenReturn(1L);
        when(transaction.getUserAccount()).thenReturn(owner);
        when(transaction.getTransactionType()).thenReturn("expense");
        when(transaction.getTransactionAmount()).thenReturn(200.0);
        when(transactionRepository.existsById(5L)).thenReturn(true);
        when(transactionRepository.findById(5L)).thenReturn(Optional.of(transaction));
        when(userService.getUserAccountId(jwt)).thenReturn(1L);
        when(userService.findUserById(1L)).thenReturn(Optional.of(account));

        service.deleteTransaction(jwt, 5L);

        assertEquals(1200.0, account.getSaldo(), 0.001);
        verify(transactionRepository).deleteById(5L);
    }

    @Test
    void cannotDeleteSomeoneElsesTransaction() {
        TransactionEntity transaction = new TransactionEntity();
        transaction.setUserAccount(account); // id = 0
        when(transactionRepository.existsById(5L)).thenReturn(true);
        when(transactionRepository.findById(5L)).thenReturn(Optional.of(transaction));
        when(userService.getUserAccountId(jwt)).thenReturn(1L);

        var error = assertThrows(ResponseStatusException.class, () -> service.deleteTransaction(jwt, 5L));

        assertEquals(HttpStatus.FORBIDDEN, error.getStatusCode());
        verify(transactionRepository, never()).deleteById(anyLong());
    }

    @Test
    void emptyFiltersAreTreatedAsNoFilter() {
        when(userService.getUserAccountId(jwt)).thenReturn(1L);

        service.filterAndGetTransactions(jwt, "", List.of(), null, null, null, null);

        verify(transactionRepository).findFilteredTransactions(eq(1L), isNull(), isNull(),
                eq(Double.MIN_VALUE), eq(Double.MAX_VALUE), any(), any());
    }
}
