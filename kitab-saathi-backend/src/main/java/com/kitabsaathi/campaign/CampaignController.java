package com.kitabsaathi.campaign;

import com.kitabsaathi.auth.AuthController;
import com.kitabsaathi.common.ApiException;
import com.kitabsaathi.security.CurrentUser;
import com.kitabsaathi.security.SessionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import java.sql.Date;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

@RestController
@RequestMapping("/api/campaigns")
public class CampaignController {
    private final JdbcTemplate jdbc; private final SessionService sessions;
    public CampaignController(JdbcTemplate jdbc, SessionService sessions) { this.jdbc=jdbc; this.sessions=sessions; }
    public record CampaignInput(@NotBlank String title,@NotBlank String description,@FutureOrPresent LocalDate startDate,@FutureOrPresent LocalDate endDate,@Min(1) int targetQuantity) {}
    @GetMapping public List<Map<String,Object>> list() { return jdbc.queryForList("SELECT c.*,o.organization_name,COALESCE((SELECT SUM(rr.quantity_requested) FROM resource_requests rr JOIN resources r ON r.id=rr.resource_id WHERE r.organization_id=c.organization_id AND rr.status='COMPLETED'),0) fulfilled_quantity FROM campaigns c JOIN organizations o ON o.id=c.organization_id WHERE c.status IN ('ACTIVE','COMPLETED') ORDER BY c.end_date"); }
    @PostMapping public Map<String,Object> create(@Valid @RequestBody CampaignInput body,HttpServletRequest request) {
        CurrentUser u=sessions.require(AuthController.token(request)); var org=jdbc.query("SELECT id,verification_status FROM organizations WHERE owner_user_id=?",u.id(),rs->rs.next()?new Object[]{rs.getLong(1),rs.getString(2)}:null);
        if(org==null || !"APPROVED".equals(org[1])) throw new ApiException(HttpStatus.FORBIDDEN,"Only approved organizations can publish campaigns");
        if(body.endDate().isBefore(body.startDate())) throw new ApiException(HttpStatus.BAD_REQUEST,"End date must be after the start date");
        KeyHolder keys=new GeneratedKeyHolder(); jdbc.update(c->{var s=c.prepareStatement("INSERT INTO campaigns(organization_id,title,description,start_date,end_date,target_quantity,status) VALUES (?,?,?,?,?,?,?)",Statement.RETURN_GENERATED_KEYS);s.setLong(1,(long)org[0]);s.setString(2,body.title());s.setString(3,body.description());s.setDate(4,Date.valueOf(body.startDate()));s.setDate(5,Date.valueOf(body.endDate()));s.setInt(6,body.targetQuantity());s.setString(7,"ACTIVE");return s;},keys);return jdbc.queryForMap("SELECT * FROM campaigns WHERE id=?",keys.getKey().longValue());
    }
}
