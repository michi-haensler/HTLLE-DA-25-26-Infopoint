/**
 * Liest die Fehlermeldung aus einer fehlgeschlagenen Backend-Antwort.
 * Das Backend liefert bei WebUntis-Problemen HTTP 503 mit
 * { error, message, detail, untisCode }.
 */
export async function errorFromResponse(res: Response, fallback: string): Promise<Error> {
    try {
        const body = await res.json();
        if (body && typeof body.message === "string" && body.message.trim()) {
            if (body.detail) console.warn(`[API] ${body.error ?? res.status}: ${body.detail}`);
            return new Error(body.message);
        }
    } catch {
        // Antwort war kein JSON – Fallback verwenden
    }
    console.warn(`[API] HTTP ${res.status}`);
    return new Error(fallback);
}
