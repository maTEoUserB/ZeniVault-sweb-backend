package pl.finances.finances_app.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {
    private static final String SECRET = "testowy-klucz-ktory-ma-co-najmniej-32-znaki";

    @Test
    void tokenContainsUserAndRole() {
        var claims = JwtUtil.validateToken(JwtUtil.generateJwtToken("jan", "USER", SECRET), SECRET);

        assertEquals("jan", claims.getSubject());
        assertEquals("USER", claims.get("role"));
    }

    @Test
    void tokenSignedWithOtherKeyIsRejected() {
        String token = JwtUtil.generateJwtToken("jan", "USER", "inny-klucz-ktory-tez-ma-co-najmniej-32-znaki");

        assertThrows(RuntimeException.class, () -> JwtUtil.validateToken(token, SECRET));
    }
}
