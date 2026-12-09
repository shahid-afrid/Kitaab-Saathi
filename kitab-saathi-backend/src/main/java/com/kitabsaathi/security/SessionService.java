package com.kitabsaathi.security;

import com.kitabsaathi.common.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class SessionService {
    private final JdbcTemplate jdbc;
    public SessionService(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public String create(long userId) {
        String token = UUID.randomUUID().toString();
        jdbc.update("INSERT INTO sessions(token, user_id, expires_at) VALUES (?, ?, ?)", token, userId, LocalDateTime.now().plusHours(24));
        return token;
    }

    public CurrentUser require(String token) {
        if (token == null || token.isBlank()) throw new ApiException(HttpStatus.UNAUTHORIZED, "Sign in to continue");
        CurrentUser user = jdbc.query("SELECT u.id, u.name, u.email, u.role FROM sessions s JOIN users u ON u.id=s.user_id WHERE s.token=? AND s.expires_at > NOW() AND u.account_status='ACTIVE'", token,
                rs -> rs.next() ? new CurrentUser(rs.getLong("id"), rs.getString("name"), rs.getString("email"), rs.getString("role")) : null);
        if (user == null) throw new ApiException(HttpStatus.UNAUTHORIZED, "Your session has expired");
        return user;
    }

    public void delete(String token) { if (token != null) jdbc.update("DELETE FROM sessions WHERE token=?", token); }
}
