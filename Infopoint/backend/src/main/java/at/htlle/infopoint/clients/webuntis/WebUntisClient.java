package at.htlle.infopoint.clients.webuntis;

import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.Map;

@Component
@SuppressWarnings("null")
public class WebUntisClient {

    private static final Logger log = LoggerFactory.getLogger(WebUntisClient.class);

    /** WebUntis-Fehlercode, wenn das angefragte Monitor-Format nicht existiert bzw. nicht freigegeben ist. */
    private static final int UNTIS_CODE_ACCESS_NOT_ALLOWED = -8520;

    /** WebUntis-Fehlercode für "Anzeigebeschränkungen erlauben keine Anzeige für das Abfragedatum". */
    private static final int UNTIS_CODE_DISPLAY_RESTRICTED = -7004;

    private final WebClient webClient;

    public WebUntisClient(WebClient.Builder webClient) {
        this.webClient = webClient
                .baseUrl("https://htlleoben.webuntis.com/WebUntis")
                .build();
    }

    /**
     * Holt die Tagesübersicht der Lehrer von WebUntis.
     *
     * @throws WebUntisUnavailableException wenn WebUntis einen Fehler meldet oder nicht erreichbar ist
     */
    public JsonNode getDayOverview(String date) {
        return fetchDayOverview(normalizeDate(date), "Tagesübersicht Lehre");
    }

    /**
     * Holt die Tagesübersicht für Klassen von WebUntis.
     * Format: "Tagesübersicht Klass"; Fallback auf "Tagesübersicht Klassen",
     * falls das erste Format nicht existiert.
     *
     * @throws WebUntisUnavailableException wenn WebUntis einen Fehler meldet oder nicht erreichbar ist
     */
    public JsonNode getClassOverview(String date) {
        String normalizedDate = normalizeDate(date);
        try {
            return fetchDayOverview(normalizedDate, "Tagesübersicht Klass");
        } catch (WebUntisUnavailableException ex) {
            if (Integer.valueOf(UNTIS_CODE_ACCESS_NOT_ALLOWED).equals(ex.getUntisCode())) {
                return fetchDayOverview(normalizedDate, "Tagesübersicht Klassen");
            }
            throw ex;
        }
    }

    private JsonNode fetchDayOverview(String date, String format) {
        JsonNode response;
        try {
            response = fetchDayOverviewByFormat(date, format);
        } catch (Exception ex) {
            log.warn("WebUntis dayoverview nicht erreichbar (format '{}', date '{}'): {}", format, date, ex.toString());
            throw new WebUntisUnavailableException(
                    "WebUntis ist derzeit nicht erreichbar.", null, ex.getMessage(), ex);
        }

        if (response == null) {
            log.warn("WebUntis dayoverview lieferte leere Antwort (format '{}', date '{}')", format, date);
            throw new WebUntisUnavailableException(
                    "WebUntis hat keine Daten geliefert.", null, "Leere Antwort", null);
        }

        // WebUntis antwortet auch bei Fehlern mit HTTP 200, aber mit { "error": { message, code } }
        JsonNode error = response.get("error");
        if (error != null && !error.isNull()) {
            String untisMessage = error.path("message").asText("Unbekannter Fehler");
            Integer untisCode = error.hasNonNull("code") ? error.get("code").asInt() : null;
            log.warn("WebUntis-Fehler (format '{}', date '{}'): code={} message={}", format, date, untisCode, untisMessage);
            throw new WebUntisUnavailableException(userMessageFor(untisCode), untisCode, untisMessage, null);
        }

        if (!response.has("payload")) {
            log.warn("WebUntis-Antwort ohne 'payload' (format '{}', date '{}'): {}", format, date, response);
            throw new WebUntisUnavailableException(
                    "WebUntis hat keine Stundenplandaten geliefert.", null, "Antwort ohne payload", null);
        }

        return response;
    }

    private String userMessageFor(Integer untisCode) {
        if (untisCode != null && untisCode == UNTIS_CODE_DISPLAY_RESTRICTED) {
            return "Die Stundenplandaten sind zu dieser Zeit nicht verfügbar.";
        }
        return "Die Stundenplandaten konnten nicht von WebUntis geladen werden.";
    }

    private JsonNode fetchDayOverviewByFormat(String date, String format) {
        Map<String, String> requestBody = Map.of(
                "date", date,
                "format", format
        );
        return webClient
                .post()
                .uri(uriBuilder -> uriBuilder
                        .path("/monitor/dayoverview/data")
                        .queryParam("school", "htlleoben")
                        .build()
                )
                .header("X-Requested-With", "XMLHttpRequest")
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block();
    }

    private String normalizeDate(String date) {
        String fallback = LocalDate.now(ZoneId.of("Europe/Vienna")).toString();
        if (date == null || date.isBlank()) {
            return fallback;
        }
        try {
            return LocalDate.parse(date).toString();
        } catch (DateTimeParseException ex) {
            log.warn("Invalid date '{}' for WebUntis request, fallback to '{}'", date, fallback);
            return fallback;
        }
    }
}
