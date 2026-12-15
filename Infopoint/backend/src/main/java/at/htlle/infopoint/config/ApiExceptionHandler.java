package at.htlle.infopoint.config;

import at.htlle.infopoint.clients.webuntis.WebUntisUnavailableException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Wandelt WebUntis-Fehler in eine einheitliche JSON-Antwort um:
 * HTTP 503 mit { "error", "message", "detail", "untisCode" }.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(WebUntisUnavailableException.class)
    public ResponseEntity<Map<String, Object>> handleWebUntisUnavailable(WebUntisUnavailableException ex) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("error", "WEBUNTIS_UNAVAILABLE");
        body.put("message", ex.getMessage());
        body.put("detail", ex.getDetail());
        body.put("untisCode", ex.getUntisCode());
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(body);
    }
}
