import styles from "./StatusMessage.module.css";

type Props = {
    /** Material-Icon-Name, z. B. "event_busy" */
    icon?: string;
    title: string;
    message?: string;
    /** Zeigt einen „Erneut versuchen“-Button an */
    onRetry?: () => void;
    /** "panel" = eigene Karte (Detailseiten), "inline" = innerhalb einer bestehenden Karte */
    variant?: "panel" | "inline";
};

export default function StatusMessage({
    icon = "event_busy",
    title,
    message,
    onRetry,
    variant = "inline",
}: Props) {
    return (
        <div className={`${styles.wrapper} ${variant === "panel" ? styles.panel : ""}`} role="status">
            <div className={styles.iconCircle}>
                <span className="material-icons" aria-hidden="true">{icon}</span>
            </div>
            <h2 className={styles.title}>{title}</h2>
            {message && <p className={styles.message}>{message}</p>}
            {onRetry && (
                <button type="button" className={styles.retry} onClick={onRetry}>
                    <span className="material-icons" aria-hidden="true">refresh</span>
                    Erneut versuchen
                </button>
            )}
        </div>
    );
}
