package at.htlle.infopoint.clients.webuntis;

/**
 * Wird geworfen, wenn WebUntis keine Stundenplandaten liefert –
 * entweder weil WebUntis selbst einen Fehler meldet (z. B. Anzeigebeschränkung)
 * oder weil WebUntis nicht erreichbar ist.
 */
public class WebUntisUnavailableException extends RuntimeException {

    /** Fehlercode von WebUntis, oder null wenn WebUntis gar nicht erreichbar war. */
    private final Integer untisCode;

    /** Originale Meldung von WebUntis (bzw. technische Ursache). */
    private final String detail;

    public WebUntisUnavailableException(String message, Integer untisCode, String detail, Throwable cause) {
        super(message, cause);
        this.untisCode = untisCode;
        this.detail = detail;
    }

    public Integer getUntisCode() {
        return untisCode;
    }

    public String getDetail() {
        return detail;
    }
}
