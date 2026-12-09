package com.kitabsaathi.story;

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
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import java.sql.Statement;

@RestController
@RequestMapping("/api/stories")
public class StoryController {
    private final JdbcTemplate jdbc; private final SessionService sessions;
    public StoryController(JdbcTemplate jdbc, SessionService sessions) { this.jdbc=jdbc; this.sessions=sessions; }
    public record StoryInput(@NotBlank String message, boolean consentToPublish) {}
    @PostMapping("/handover/{handoverId}") public Map<String,Object> create(@PathVariable long handoverId,@Valid @RequestBody StoryInput body,HttpServletRequest request){ CurrentUser u=sessions.require(AuthController.token(request)); Integer allowed=jdbc.queryForObject("SELECT COUNT(*) FROM handovers h JOIN resource_requests rr ON rr.id=h.resource_request_id WHERE h.id=? AND rr.requester_user_id=? AND h.status='COMPLETED'",Integer.class,handoverId,u.id()); if(allowed==null||allowed==0) throw new ApiException(HttpStatus.FORBIDDEN,"Only the recipient of a completed handover can add a story"); KeyHolder keys=new GeneratedKeyHolder(); jdbc.update(connection->{var statement=connection.prepareStatement("INSERT INTO stories(handover_id,author_user_id,message,consent_to_publish,status) VALUES (?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS); statement.setLong(1,handoverId); statement.setLong(2,u.id()); statement.setString(3,body.message()); statement.setBoolean(4,body.consentToPublish()); statement.setString(5,body.consentToPublish()?"PUBLISHED":"PENDING"); return statement;},keys); long id=keys.getKey().longValue(); return jdbc.queryForMap("SELECT * FROM stories WHERE id=?",id); }
}
