package edu.mdu.smartbrew.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a diagnostic or hardware error event displayed on the admin dashboard
 * and stored in the remote diagnostic log.
 */
public class DiagnosticEvent {
    private final String code;
    private final String severity;
    private final String message;
    private final LocalDateTime timestamp;
    private boolean resolved;

    /**
     * Purpose: Constructs a DiagnosticEvent with severity, code, and descriptive message.
     *
     * @param code     Expected input: short error or audit code (e.g., "ERR_GRINDER").
     * @param severity Expected input: severity level ("INFO", "WARN", "CRITICAL").
     * @param message  Expected input: detailed diagnostic description.
     */
    public DiagnosticEvent(String code, String severity, String message) {
        this.code = code;
        this.severity = severity;
        this.message = message;
        this.timestamp = LocalDateTime.now();
        this.resolved = false;
    }

    /**
     * Purpose: Returns the diagnostic event code.
     *
     * @return Expected output: event code string.
     */
    public String getCode() {
        return code;
    }

    /**
     * Purpose: Returns the event severity level.
     *
     * @return Expected output: severity string ("INFO", "WARN", or "CRITICAL").
     */
    public String getSeverity() {
        return severity;
    }

    /**
     * Purpose: Returns the diagnostic message text.
     *
     * @return Expected output: descriptive event message.
     */
    public String getMessage() {
        return message;
    }

    /**
     * Purpose: Indicates whether a fault event has been resolved by maintenance.
     *
     * @return Expected output: true if resolved; false if active.
     */
    public boolean isResolved() {
        return resolved;
    }

    /**
     * Purpose: Marks this diagnostic event as resolved.
     */
    public void resolve() {
        this.resolved = true;
    }

    /**
     * Purpose: Formats the diagnostic event for display on the admin dashboard and log export.
     *
     * @return Expected output: formatted log line string.
     */
    public String formatLogEntry() {
        String state = resolved ? "RESOLVED" : "ACTIVE";
        return String.format("[%s] [%s] [%s] (%s) %s",
                timestamp.format(DateTimeFormatter.ofPattern("HH:mm:ss")),
                severity, code, state, message);
    }
}
