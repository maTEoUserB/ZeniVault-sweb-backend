package pl.finances.finances_app.controllers;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.*;
import pl.finances.finances_app.services.AuthService;
import pl.finances.finances_app.dto.*;
import pl.finances.finances_app.dto.requestsAndResponsesDto.*;
import java.util.*;

@RestController
@RequestMapping("/auth/mobile")
public class MobileAuthController {
    private final AuthService auth;
    private final RestTemplate http = new RestTemplate();
    @Value("${keycloak.url}") String url;
    @Value("${keycloak.realm}") String realm;
    @Value("${keycloak.client-id}") String clientId;
    @Value("${keycloak.client-secret}") String secret;

    public MobileAuthController(AuthService auth) { this.auth = auth; }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterDTO b) {
        try {
            auth.register(b.username(), b.email(), b.password(), b.firstName(), b.lastName());
            create(b.username(), b.password(), b.email(), b.firstName(), b.lastName());
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Nie udało się zarejestrować: " + e.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> b) {
        String user = b.get("username"), pass = b.get("password");
        try {
            try {
                token(Map.of("grant_type", "password", "username", user, "password", pass));
            } catch (HttpClientErrorException e) {
                // konto z wersji webowej: sprawdź hasło lokalnie i przenieś do Keycloak
                // (gdy już istnieje w Keycloak, create zwróci 409 i logowanie zostanie odrzucone)
                auth.login(user, pass);
                create(user, pass, null, null, null);
            }
            return ResponseEntity.ok(Map.of("token", auth.login(user, pass)));
        } catch (RuntimeException e) {
            return ResponseEntity.status(401).body("Niepoprawne dane logowania");
        }
    }

    private String token(Map<String, String> params) {
        var form = new LinkedMultiValueMap<String, String>();
        params.forEach(form::add);
        form.add("client_id", clientId);
        form.add("client_secret", secret);
        var headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        Map<?, ?> res = http.postForObject(url + "/realms/" + realm + "/protocol/openid-connect/token",
                new HttpEntity<>(form, headers), Map.class);
        return (String) res.get("access_token");
    }

    private void create(String user, String pass, String email, String first, String last) {
        var headers = new HttpHeaders();
        headers.setBearerAuth(token(Map.of("grant_type", "client_credentials")));
        var body = new HashMap<String, Object>(Map.of("username", user, "enabled", true,
                "credentials", List.of(Map.of("type", "password", "value", pass, "temporary", false))));
        if (email != null) { body.put("email", email); body.put("firstName", first); body.put("lastName", last); }
        http.postForEntity(url + "/admin/realms/" + realm + "/users", new HttpEntity<>(body, headers), Void.class);
    }
}
