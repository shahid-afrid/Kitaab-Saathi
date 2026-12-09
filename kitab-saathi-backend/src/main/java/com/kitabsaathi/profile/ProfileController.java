package com.kitabsaathi.profile;

import com.kitabsaathi.auth.AuthController;
import com.kitabsaathi.common.ApiException;
import com.kitabsaathi.security.CurrentUser;
import com.kitabsaathi.security.SessionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {
    private final JdbcTemplate jdbc; private final SessionService sessions;
    public ProfileController(JdbcTemplate jdbc, SessionService sessions){this.jdbc=jdbc;this.sessions=sessions;}
    public record ProfileInput(@NotBlank String name){ }
    @GetMapping public Map<String,Object> get(HttpServletRequest request){CurrentUser u=sessions.require(AuthController.token(request));return jdbc.queryForMap("SELECT id,name,email,role,account_status,created_at FROM users WHERE id=?",u.id());}
    @PutMapping public Map<String,Object> update(@Valid @RequestBody ProfileInput body,HttpServletRequest request){CurrentUser u=sessions.require(AuthController.token(request));if(body.name().trim().length()<2)throw new ApiException(HttpStatus.BAD_REQUEST,"Name must contain at least two characters");jdbc.update("UPDATE users SET name=? WHERE id=?",body.name().trim(),u.id());return get(request);}
}
