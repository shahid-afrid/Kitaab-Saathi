package com.kitabsaathi.wanted;

import com.kitabsaathi.auth.AuthController;
import com.kitabsaathi.security.CurrentUser;
import com.kitabsaathi.security.SessionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import java.sql.Statement;

@RestController
@RequestMapping("/api/wanted")
public class WantedListController {
    private final JdbcTemplate jdbc; private final SessionService sessions;
    public WantedListController(JdbcTemplate jdbc, SessionService sessions) { this.jdbc=jdbc; this.sessions=sessions; }
    public record WantedInput(@NotBlank String title,String category,String subject,String course,String language,@Min(1) int quantityRequired,String description,String preferredLocation) {}
    @GetMapping("/mine") public List<Map<String,Object>> mine(HttpServletRequest request){ CurrentUser u=sessions.require(AuthController.token(request)); return jdbc.queryForList("SELECT * FROM wanted_lists WHERE seeker_user_id=? ORDER BY created_at DESC",u.id()); }
    @PostMapping public Map<String,Object> create(@Valid @RequestBody WantedInput body,HttpServletRequest request){ CurrentUser u=sessions.require(AuthController.token(request)); KeyHolder keys=new GeneratedKeyHolder(); jdbc.update(connection->{var statement=connection.prepareStatement("INSERT INTO wanted_lists(seeker_user_id,title,category,subject,course,language,quantity_required,description,preferred_location) VALUES (?,?,?,?,?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS); statement.setLong(1,u.id()); statement.setString(2,body.title()); statement.setString(3,body.category()); statement.setString(4,body.subject()); statement.setString(5,body.course()); statement.setString(6,body.language()); statement.setInt(7,body.quantityRequired()); statement.setString(8,body.description()); statement.setString(9,body.preferredLocation()); return statement;},keys); long id=keys.getKey().longValue(); return jdbc.queryForMap("SELECT * FROM wanted_lists WHERE id=?",id); }
    @DeleteMapping("/{id}") public void close(@PathVariable long id,HttpServletRequest request){ CurrentUser u=sessions.require(AuthController.token(request)); jdbc.update("UPDATE wanted_lists SET status='CLOSED' WHERE id=? AND seeker_user_id=?",id,u.id()); }
}
