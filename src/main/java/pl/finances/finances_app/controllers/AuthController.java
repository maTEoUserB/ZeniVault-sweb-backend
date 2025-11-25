package pl.finances.finances_app.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.finances.finances_app.dto.requestsAndResponsesDto.RegisterDTO;
import pl.finances.finances_app.repositories.entities.UserEntity;
import pl.finances.finances_app.services.AuthService;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {
    @Autowired
    private AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody RegisterDTO body) {
        String username = body.username();
        String email = body.email();
        String password = body.password();
        String firstName = body.firstName();
        String lastName = body.lastName();
        UserEntity user = authService.register(username, email, password, firstName, lastName);

        return ResponseEntity.ok(Map.of("id", user.getId(), "username", username, "email", email));
    }

    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        String token = authService.login(username, password);

        return ResponseEntity.ok(Map.of("token", token));
    }
}
