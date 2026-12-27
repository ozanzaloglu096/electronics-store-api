package pl.vistula.electronics.common;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Lightweight status endpoint. It does not touch the database, so it is also the health check. */
@RestController
public class InfoController {

    @GetMapping("/api/info")
    public Map<String, String> info() {
        return Map.of(
                "application", "Ozan Electronics",
                "studentId", "79789",
                "partnerStudentId", "79865",
                "status", "UP");
    }
}
