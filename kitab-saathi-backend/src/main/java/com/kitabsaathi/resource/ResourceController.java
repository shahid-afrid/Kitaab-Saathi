package com.kitabsaathi.resource;

import com.kitabsaathi.auth.AuthController;
import com.kitabsaathi.common.ApiException;
import com.kitabsaathi.security.CurrentUser;
import com.kitabsaathi.security.SessionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import java.sql.Statement;

@RestController
@RequestMapping("/api/resources")
public class ResourceController {
    private final JdbcTemplate jdbc; private final SessionService sessions;
    public ResourceController(JdbcTemplate jdbc, SessionService sessions) { this.jdbc=jdbc; this.sessions=sessions; }
    public record ResourceInput(@NotBlank String title, @NotBlank String category, String subject, String course, String language, @NotBlank String itemCondition, @Min(1) int quantity, @NotBlank String description, String imageUrl, String location, String donorNote) {}

    @GetMapping public List<Map<String,Object>> list(@RequestParam(required=false) String search, @RequestParam(required=false) String category) {
        String term = search == null ? "" : "%" + search.trim() + "%";
        return jdbc.queryForList("SELECT r.*, u.name donor_name FROM resources r JOIN users u ON u.id=r.donor_user_id WHERE r.status IN ('AVAILABLE','RESERVED') AND r.available_quantity > 0 AND (?='' OR r.title LIKE ? OR r.subject LIKE ? OR r.description LIKE ?) AND (?='' OR r.category=?) ORDER BY r.created_at DESC", term.equals("") ? "" : term, term, term, term, category == null ? "" : category, category == null ? "" : category);
    }

    @GetMapping("/{id}") public Map<String,Object> get(@PathVariable long id) { try { return jdbc.queryForMap("SELECT r.*, u.name donor_name FROM resources r JOIN users u ON u.id=r.donor_user_id WHERE r.id=?", id); } catch (Exception e) { throw new ApiException(HttpStatus.NOT_FOUND,"Resource not found"); } }

    @PostMapping public Map<String,Object> create(@Valid @RequestBody ResourceInput body, HttpServletRequest request) {
        CurrentUser user=sessions.require(AuthController.token(request));
        KeyHolder keys = new GeneratedKeyHolder();
        jdbc.update(connection -> { var statement = connection.prepareStatement("INSERT INTO resources(donor_user_id,title,category,subject,course,language,item_condition,quantity,available_quantity,description,image_url,location,donor_note) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS); statement.setLong(1,user.id()); statement.setString(2,body.title().trim()); statement.setString(3,body.category()); statement.setString(4,body.subject()); statement.setString(5,body.course()); statement.setString(6,body.language()); statement.setString(7,body.itemCondition()); statement.setInt(8,body.quantity()); statement.setInt(9,body.quantity()); statement.setString(10,body.description().trim()); statement.setString(11,body.imageUrl()); statement.setString(12,body.location()); statement.setString(13,body.donorNote()); return statement; }, keys);
        long id = keys.getKey().longValue();
        return get(id);
    }

    @PutMapping("/{id}") public Map<String,Object> update(@PathVariable long id,@Valid @RequestBody ResourceInput body,HttpServletRequest request){
        CurrentUser user=sessions.require(AuthController.token(request));
        int changed=jdbc.update("UPDATE resources SET title=?,category=?,subject=?,course=?,language=?,item_condition=?,quantity=available_quantity+?,description=?,image_url=?,location=?,donor_note=? WHERE id=? AND donor_user_id=? AND status<>'ARCHIVED'",body.title().trim(),body.category(),body.subject(),body.course(),body.language(),body.itemCondition(),body.quantity(),body.description().trim(),body.imageUrl(),body.location(),body.donorNote(),id,user.id());
        if(changed==0)throw new ApiException(HttpStatus.NOT_FOUND,"Resource not found or not owned by you"); return get(id);
    }

    @DeleteMapping("/{id}") public void archive(@PathVariable long id, HttpServletRequest request) { CurrentUser user=sessions.require(AuthController.token(request)); int changed=jdbc.update("UPDATE resources SET status='ARCHIVED' WHERE id=? AND donor_user_id=?",id,user.id()); if(changed==0) throw new ApiException(HttpStatus.NOT_FOUND,"Resource not found or not owned by you"); }
}
