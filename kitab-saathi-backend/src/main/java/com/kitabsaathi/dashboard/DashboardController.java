package com.kitabsaathi.dashboard;

import com.kitabsaathi.auth.AuthController;
import com.kitabsaathi.security.CurrentUser;
import com.kitabsaathi.security.SessionService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    private final JdbcTemplate jdbc; private final SessionService sessions;
    public DashboardController(JdbcTemplate jdbc,SessionService sessions){this.jdbc=jdbc;this.sessions=sessions;}
    @GetMapping public Map<String,Object> summary(HttpServletRequest request){CurrentUser u=sessions.require(AuthController.token(request));return jdbc.queryForMap("SELECT (SELECT COUNT(*) FROM resources WHERE donor_user_id=? AND status<>'ARCHIVED') listed_resources,(SELECT COUNT(*) FROM resources WHERE donor_user_id=? AND available_quantity>0 AND status<>'ARCHIVED') available_resources,(SELECT COUNT(*) FROM resource_requests rr JOIN resources r ON r.id=rr.resource_id WHERE r.donor_user_id=? AND rr.status='REQUESTED') pending_requests,(SELECT COUNT(*) FROM resource_requests WHERE requester_user_id=? AND status='COMPLETED') completed_collections",u.id(),u.id(),u.id(),u.id());}
}
