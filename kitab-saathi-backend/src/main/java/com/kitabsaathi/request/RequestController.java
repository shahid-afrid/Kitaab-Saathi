package com.kitabsaathi.request;

import com.kitabsaathi.auth.AuthController;
import com.kitabsaathi.common.ApiException;
import com.kitabsaathi.security.CurrentUser;
import com.kitabsaathi.security.SessionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import java.sql.Statement;

@RestController
@RequestMapping("/api/requests")
public class RequestController {
    private final JdbcTemplate jdbc; private final SessionService sessions;
    public RequestController(JdbcTemplate jdbc, SessionService sessions) { this.jdbc=jdbc; this.sessions=sessions; }
    public record CreateRequest(@Min(1) int quantityRequested, String message) {}

    @PostMapping("/resource/{resourceId}")
    @Transactional
    public Map<String,Object> create(@PathVariable long resourceId, @Valid @RequestBody CreateRequest body, HttpServletRequest request) {
        CurrentUser user=sessions.require(AuthController.token(request));
        var resource=jdbc.query("SELECT donor_user_id, available_quantity FROM resources WHERE id=? FOR UPDATE", resourceId, rs -> rs.next() ? new Object[]{rs.getLong(1),rs.getInt(2)} : null);
        if(resource==null) throw new ApiException(HttpStatus.NOT_FOUND,"Resource not found");
        if((long)resource[0] == user.id()) throw new ApiException(HttpStatus.BAD_REQUEST,"You cannot request your own resource");
        if(body.quantityRequested() > (int)resource[1]) throw new ApiException(HttpStatus.CONFLICT,"That quantity is no longer available");
        Integer open=jdbc.queryForObject("SELECT COUNT(*) FROM resource_requests WHERE resource_id=? AND requester_user_id=? AND status IN ('REQUESTED','ACCEPTED')",Integer.class,resourceId,user.id());
        if(open!=null && open>0) throw new ApiException(HttpStatus.CONFLICT,"You already have an active request for this resource");
        KeyHolder keys = new GeneratedKeyHolder();
        jdbc.update(connection -> { var statement=connection.prepareStatement("INSERT INTO resource_requests(resource_id,requester_user_id,quantity_requested,message) VALUES (?,?,?,?)", Statement.RETURN_GENERATED_KEYS); statement.setLong(1,resourceId); statement.setLong(2,user.id()); statement.setInt(3,body.quantityRequested()); statement.setString(4,body.message()); return statement; },keys);
        long id=keys.getKey().longValue();
        return jdbc.queryForMap("SELECT rr.*, r.title resource_title FROM resource_requests rr JOIN resources r ON r.id=rr.resource_id WHERE rr.id=?",id);
    }

    @GetMapping("/mine") public List<Map<String,Object>> mine(HttpServletRequest request) { CurrentUser u=sessions.require(AuthController.token(request)); return jdbc.queryForList("SELECT rr.*,r.title resource_title,r.location FROM resource_requests rr JOIN resources r ON r.id=rr.resource_id WHERE rr.requester_user_id=? ORDER BY rr.created_at DESC",u.id()); }
    @GetMapping("/incoming") public List<Map<String,Object>> incoming(HttpServletRequest request) { CurrentUser u=sessions.require(AuthController.token(request)); return jdbc.queryForList("SELECT rr.*,r.title resource_title,u.name requester_name,u.email requester_email FROM resource_requests rr JOIN resources r ON r.id=rr.resource_id JOIN users u ON u.id=rr.requester_user_id WHERE r.donor_user_id=? ORDER BY rr.created_at DESC",u.id()); }

    @PutMapping("/{id}/decision") @Transactional
    public Map<String,Object> decide(@PathVariable long id, @RequestParam String decision, HttpServletRequest request) {
        CurrentUser u=sessions.require(AuthController.token(request));
        var row=jdbc.query("SELECT rr.status,rr.quantity_requested,rr.resource_id,r.donor_user_id FROM resource_requests rr JOIN resources r ON r.id=rr.resource_id WHERE rr.id=? FOR UPDATE",id,rs->rs.next()?new Object[]{rs.getString(1),rs.getInt(2),rs.getLong(3),rs.getLong(4)}:null);
        if(row==null || (long)row[3] != u.id()) throw new ApiException(HttpStatus.NOT_FOUND,"Request not found");
        if(!"REQUESTED".equals(row[0])) throw new ApiException(HttpStatus.CONFLICT,"This request has already been decided");
        if("reject".equalsIgnoreCase(decision)) jdbc.update("UPDATE resource_requests SET status='REJECTED' WHERE id=?",id);
        else if("accept".equalsIgnoreCase(decision)) { int changed=jdbc.update("UPDATE resources SET available_quantity=available_quantity-?, status=CASE WHEN available_quantity-?=0 THEN 'RESERVED' ELSE status END WHERE id=? AND available_quantity>=?",row[1],row[1],row[2],row[1]); if(changed==0) throw new ApiException(HttpStatus.CONFLICT,"The resource quantity is no longer available"); jdbc.update("UPDATE resource_requests SET status='ACCEPTED' WHERE id=?",id); jdbc.update("INSERT INTO handovers(resource_request_id) VALUES (?)",id); }
        else throw new ApiException(HttpStatus.BAD_REQUEST,"Decision must be accept or reject");
        return jdbc.queryForMap("SELECT * FROM resource_requests WHERE id=?",id);
    }
}
