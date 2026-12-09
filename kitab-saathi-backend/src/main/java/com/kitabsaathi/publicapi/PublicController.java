package com.kitabsaathi.publicapi;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/public")
public class PublicController {
    private final JdbcTemplate jdbc;
    public PublicController(JdbcTemplate jdbc) { this.jdbc=jdbc; }
    @GetMapping("/impact") public Map<String,Object> impact() { return jdbc.queryForMap("SELECT (SELECT COUNT(*) FROM resources WHERE status <> 'ARCHIVED') listed_resources, (SELECT COALESCE(SUM(quantity_requested),0) FROM resource_requests WHERE status='COMPLETED') fulfilled_resources, (SELECT COUNT(*) FROM organizations WHERE verification_status='APPROVED') approved_organizations, (SELECT COUNT(*) FROM handovers WHERE status='COMPLETED') completed_handovers"); }
    @GetMapping("/stories") public java.util.List<Map<String,Object>> stories() { return jdbc.queryForList("SELECT s.message,s.created_at,u.name FROM stories s JOIN users u ON u.id=s.author_user_id WHERE s.status='PUBLISHED' AND s.consent_to_publish=TRUE ORDER BY s.created_at DESC LIMIT 8"); }
}
