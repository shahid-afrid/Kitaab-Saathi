package com.kitabsaathi.auth;

import com.kitabsaathi.common.ApiException;
import com.kitabsaathi.security.CurrentUser;
import com.kitabsaathi.security.SessionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import java.sql.Statement;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final JdbcTemplate jdbc; private final PasswordEncoder encoder; private final SessionService sessions;
    public AuthController(JdbcTemplate jdbc, PasswordEncoder encoder, SessionService sessions) { this.jdbc=jdbc; this.encoder=encoder; this.sessions=sessions; }

    public record Credentials(@NotBlank @Size(max=120) String name, @NotBlank @Email String email, @NotBlank @Size(min=8, max=72) String password) {}
    public record Login(@NotBlank @Email String email, @NotBlank String password) {}

    @PostMapping("/register")
    public Map<String, Object> register(@Valid @RequestBody Credentials body) {
        if (jdbc.queryForObject("SELECT COUNT(*) FROM users WHERE email=?", Integer.class, body.email()) > 0) throw new ApiException(HttpStatus.CONFLICT, "An account already uses that email");
        KeyHolder keys = new GeneratedKeyHolder();
        jdbc.update(connection -> { var statement = connection.prepareStatement("INSERT INTO users(name,email,password_hash) VALUES (?,?,?)", Statement.RETURN_GENERATED_KEYS); statement.setString(1, body.name().trim()); statement.setString(2, body.email().trim().toLowerCase()); statement.setString(3, encoder.encode(body.password())); return statement; }, keys);
        long id = keys.getKey().longValue();
        return Map.of("token", sessions.create(id), "user", user(id));
    }

    @PostMapping("/login")
    public Map<String, Object> login(@Valid @RequestBody Login body) {
        var row = jdbc.query("SELECT id, name, email, password_hash, role FROM users WHERE email=? AND account_status='ACTIVE'", body.email().trim().toLowerCase(), rs -> rs.next() ? new Object[]{rs.getLong("id"), rs.getString("name"), rs.getString("email"), rs.getString("password_hash"), rs.getString("role")} : null);
        if (row == null || !encoder.matches(body.password(), (String) row[3])) throw new ApiException(HttpStatus.UNAUTHORIZED, "Email or password is incorrect");
        return Map.of("token", sessions.create((Long) row[0]), "user", Map.of("id", row[0], "name", row[1], "email", row[2], "role", row[4]));
    }

    @PostMapping("/logout") public void logout(HttpServletRequest request) { sessions.delete(token(request)); }
    @GetMapping("/me") public CurrentUser me(HttpServletRequest request) { return sessions.require(token(request)); }

    private Map<String,Object> user(long id) { return jdbc.queryForMap("SELECT id,name,email,role FROM users WHERE id=?", id); }
    public static String token(HttpServletRequest request) { String header=request.getHeader("Authorization"); return header != null && header.startsWith("Bearer ") ? header.substring(7) : null; }
}
