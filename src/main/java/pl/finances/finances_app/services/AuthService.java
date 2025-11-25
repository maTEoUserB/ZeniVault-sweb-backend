package pl.finances.finances_app.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.finances.finances_app.config.JwtUtil;
import pl.finances.finances_app.repositories.UserRepository;
import pl.finances.finances_app.repositories.entities.UserEntity;


@Service
@Transactional
public class AuthService {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private AccountService accountService;

    @Value("${jwt.secret}")
    private String jwtSecret;

    public UserEntity register(String username, String email, String password, String firstName, String lastName) {
        if(userRepository.findByEmail(email).isPresent()){
            throw new RuntimeException("User with email " + email + " already exists");
        }
        UserEntity user = new UserEntity();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole("USER");
        user.setFirstName(firstName);
        user.setLastName(lastName);
        accountService.createAccount(username);

        return userRepository.save(user);
    }

    public String login(String username, String password) {
        UserEntity user = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("Niepoprawna nazwa użytkownika"));
        if(!passwordEncoder.matches(password, user.getPassword())){
            throw new RuntimeException("Niepoprawne hasło");
        }

        return JwtUtil.generateJwtToken(user.getUsername(), user.getRole(), jwtSecret);
    }
}
