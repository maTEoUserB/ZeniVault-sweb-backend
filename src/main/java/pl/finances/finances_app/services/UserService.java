package pl.finances.finances_app.services;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.finances.finances_app.repositories.AccountRepository;
import pl.finances.finances_app.repositories.entities.AccountEntity;
import java.util.Optional;
import org.springframework.security.oauth2.jwt.Jwt;

/**
 * Provides business logic for managing users in the system.
 */
@Service
@Transactional
public class UserService {
    private final AccountRepository accountRepository;
    private BudgetService budgetService;

    /**
     * Constructs a new UserService with the required repository and service.
     *
     * @param userRepository the repository for user data access
     */
    @Autowired
    public UserService(AccountRepository userRepository) {
        this.accountRepository = userRepository;
    }

    /**
     * Setter to inject the budget service object when needed.
     *
     * @param budgetService the service for budget data managing
     */
    @Autowired
    public void setBudgetService(@Lazy BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    public long getUserAccountId(Jwt jwt){
        String username = jwt.getSubject();
        AccountEntity userAccount = accountRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        return userAccount.getId();
    }

    public Double getUserSaldo(long id){
        return accountRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("User not found")).getSaldo();
    }

    public Optional<AccountEntity> findUserById(long id) {
        return accountRepository.findById(id);
    }

    public boolean existsUserByUsername(String username) {
        return accountRepository.existsByUsername(username);
    }
}
