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
class AccountServiceTest {
    @Mock UserService userService;
    @Mock TransactionService transactionService;
    @Mock SavingsGoalService savingsGoalService;
    @Mock ExchangeRateService exchangeRateService;
    @Mock ObligationService obligationService;
    @Mock TransactionRepository transactionRepository;
    @Mock AccountRepository accountRepository;
    @Mock BudgetService budgetService;
    @Mock Jwt jwt;
    @InjectMocks AccountService service;

    @Test
    void setsFirstSaldo() {
        AccountEntity account = new AccountEntity("jan", 0.0, "USER");
        when(userService.getUserAccountId(jwt)).thenReturn(1L);
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));

        service.setFirstSaldo(jwt, new SaldoDTO(500.0));

        assertEquals(500.0, account.getSaldo(), 0.001);
        verify(accountRepository).save(account);
    }

    @Test
    void convertsSaldoToEuro() {
        when(exchangeRateService.getEuroExchangeRate()).thenReturn(4.0);

        assertEquals(25.0, service.calculateEuroRateSaldo(100.0), 0.001);
    }

    @Test
    void returnsZeroWhenExchangeRateUnavailable() {
        when(exchangeRateService.getEuroExchangeRate()).thenThrow(new RuntimeException("API"));

        assertEquals(0.0, service.calculateEuroRateSaldo(100.0), 0.001);
    }

    @Test
    void weeklyChangeComparesWithPreviousWeek() {
        when(userService.getUserAccountId(jwt)).thenReturn(1L);
        when(transactionService.getWeeklyTransactions(1L, "expense")).thenReturn(150.0);
        when(transactionService.getBeforeWeekExpenses(1L)).thenReturn(100.0);

        var response = service.getMainAccountInformation(jwt);

        assertEquals(50.0, response.getBody().weeklyChange(), 0.001);
    }
}
