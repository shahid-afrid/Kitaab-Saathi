package com.kitabsaathi.admin;

import com.kitabsaathi.auth.AuthController;
import com.kitabsaathi.common.ApiException;
import com.kitabsaathi.security.CurrentUser;
import com.kitabsaathi.security.SessionService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final JdbcTemplate jdbc; private final SessionService sessions;
    public AdminController(JdbcTemplate jdbc,SessionService sessions){this.jdbc=jdbc;this.sessions=sessions;}
    private void requireAdmin(HttpServletRequest request){CurrentUser u=sessions.require(AuthController.token(request));if(!"ADMIN".equals(u.role()))throw new ApiException(HttpStatus.FORBIDDEN,"Admin access required");}
    @GetMapping("/overview") public Map<String,Object> overview(HttpServletRequest request){requireAdmin(request);return jdbc.queryForMap("SELECT (SELECT COUNT(*) FROM users) users,(SELECT COUNT(*) FROM resources WHERE status<>'ARCHIVED') resources,(SELECT COUNT(*) FROM resource_requests WHERE status='REQUESTED') pending_requests,(SELECT COUNT(*) FROM organizations WHERE verification_status='PENDING') pending_organizations");}
    @GetMapping("/organizations") public List<Map<String,Object>> organizations(HttpServletRequest request){requireAdmin(request);return jdbc.queryForList("SELECT * FROM organizations WHERE verification_status='PENDING' ORDER BY created_at");}
    @PutMapping("/organizations/{id}") public void decide(@PathVariable long id,@RequestParam boolean approve,HttpServletRequest request){requireAdmin(request);jdbc.update("UPDATE organizations SET verification_status=? WHERE id=?",approve?"APPROVED":"REJECTED",id);}
}
