package com.kitabsaathi.handover;

import com.kitabsaathi.auth.AuthController;
import com.kitabsaathi.common.ApiException;
import com.kitabsaathi.security.CurrentUser;
import com.kitabsaathi.security.SessionService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/handovers")
public class HandoverController {
    private final JdbcTemplate jdbc; private final SessionService sessions;
    public HandoverController(JdbcTemplate jdbc, SessionService sessions) { this.jdbc=jdbc; this.sessions=sessions; }

    @PostMapping("/{id}/confirm") @Transactional
    public Map<String,Object> confirm(@PathVariable long id, HttpServletRequest request) {
        CurrentUser user=sessions.require(AuthController.token(request));
        var row=jdbc.query("SELECT h.donor_confirmed,h.recipient_confirmed,rr.requester_user_id,r.donor_user_id FROM handovers h JOIN resource_requests rr ON rr.id=h.resource_request_id JOIN resources r ON r.id=rr.resource_id WHERE h.id=? FOR UPDATE",id,rs->rs.next()?new Object[]{rs.getBoolean(1),rs.getBoolean(2),rs.getLong(3),rs.getLong(4)}:null);
        if(row==null || ((long)row[2]!=user.id() && (long)row[3]!=user.id())) throw new ApiException(HttpStatus.NOT_FOUND,"Handover not found");
        if((long)row[3]==user.id()) jdbc.update("UPDATE handovers SET donor_confirmed=TRUE WHERE id=?",id); else jdbc.update("UPDATE handovers SET recipient_confirmed=TRUE WHERE id=?",id);
        jdbc.update("UPDATE handovers SET status='COMPLETED',handover_date=CURDATE() WHERE id=? AND donor_confirmed=TRUE AND recipient_confirmed=TRUE",id);
        jdbc.update("UPDATE resource_requests rr JOIN handovers h ON h.resource_request_id=rr.id SET rr.status='COMPLETED' WHERE h.id=? AND h.status='COMPLETED'",id);
        return jdbc.queryForMap("SELECT * FROM handovers WHERE id=?",id);
    }
    @GetMapping("/mine") public java.util.List<Map<String,Object>> mine(HttpServletRequest request){ CurrentUser u=sessions.require(AuthController.token(request)); return jdbc.queryForList("SELECT h.*,r.title resource_title,CASE WHEN r.donor_user_id=? THEN 'DONOR' ELSE 'RECIPIENT' END participant_role FROM handovers h JOIN resource_requests rr ON rr.id=h.resource_request_id JOIN resources r ON r.id=rr.resource_id WHERE r.donor_user_id=? OR rr.requester_user_id=? ORDER BY h.id DESC",u.id(),u.id(),u.id()); }
}
