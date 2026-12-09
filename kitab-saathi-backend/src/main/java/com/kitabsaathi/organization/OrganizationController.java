package com.kitabsaathi.organization;

import com.kitabsaathi.auth.AuthController;
import com.kitabsaathi.security.CurrentUser;
import com.kitabsaathi.security.SessionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import java.sql.Statement;

@RestController
@RequestMapping("/api/organizations")
public class OrganizationController {
    private final JdbcTemplate jdbc; private final SessionService sessions;
    public OrganizationController(JdbcTemplate jdbc, SessionService sessions){this.jdbc=jdbc;this.sessions=sessions;}
    public record OrganizationInput(@NotBlank String name,@NotBlank String type,String description,String location,String contactEmail){}
    @PostMapping public Map<String,Object> register(@Valid @RequestBody OrganizationInput body,HttpServletRequest request){CurrentUser u=sessions.require(AuthController.token(request));KeyHolder keys=new GeneratedKeyHolder();jdbc.update(c->{var s=c.prepareStatement("INSERT INTO organizations(owner_user_id,organization_name,organization_type,description,location,contact_email) VALUES (?,?,?,?,?,?)",Statement.RETURN_GENERATED_KEYS);s.setLong(1,u.id());s.setString(2,body.name());s.setString(3,body.type());s.setString(4,body.description());s.setString(5,body.location());s.setString(6,body.contactEmail());return s;},keys);return jdbc.queryForMap("SELECT * FROM organizations WHERE id=?",keys.getKey().longValue());}
    @GetMapping("/mine") public Map<String,Object> mine(HttpServletRequest request){CurrentUser u=sessions.require(AuthController.token(request));return jdbc.queryForMap("SELECT * FROM organizations WHERE owner_user_id=?",u.id());}
}
