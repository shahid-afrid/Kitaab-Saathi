package com.kitabsaathi.matching;

import com.kitabsaathi.auth.AuthController;
import com.kitabsaathi.security.SessionService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/matching")
public class MatchingController {
    private final JdbcTemplate jdbc; private final SessionService sessions;
    public MatchingController(JdbcTemplate jdbc, SessionService sessions) { this.jdbc=jdbc; this.sessions=sessions; }
    @GetMapping("/wanted/{wantedId}") public List<Map<String,Object>> matches(@PathVariable long wantedId,HttpServletRequest request){ long user=sessions.require(AuthController.token(request)).id(); var wanted=jdbc.query("SELECT subject,course,category,language,quantity_required FROM wanted_lists WHERE id=? AND seeker_user_id=?",wantedId,user,rs->rs.next()?new Object[]{rs.getString(1),rs.getString(2),rs.getString(3),rs.getString(4),rs.getInt(5)}:null); if(wanted==null)return List.of(); return jdbc.queryForList("SELECT r.*, (CASE WHEN r.course=? AND ?<>'' THEN 40 ELSE 0 END + CASE WHEN r.subject=? AND ?<>'' THEN 30 ELSE 0 END + CASE WHEN r.language=? AND ?<>'' THEN 15 ELSE 0 END + CASE WHEN r.category=? AND ?<>'' THEN 10 ELSE 0 END + CASE WHEN r.available_quantity>=? THEN 5 ELSE 0 END) score, CONCAT_WS(', ', IF(r.course=? AND ?<>'','course',''), IF(r.subject=? AND ?<>'','subject',''), IF(r.language=? AND ?<>'','language',''), IF(r.category=? AND ?<>'','category','')) match_reason FROM resources r WHERE r.status IN ('AVAILABLE','RESERVED') AND r.available_quantity>=? ORDER BY score DESC,r.created_at DESC",wanted[1],wanted[1],wanted[0],wanted[0],wanted[3],wanted[3],wanted[2],wanted[2],wanted[4],wanted[4],wanted[1],wanted[1],wanted[0],wanted[0],wanted[3],wanted[3],wanted[2],wanted[2],wanted[4]); }
}
