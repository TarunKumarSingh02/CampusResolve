package campus;

import java.time.*;
import java.util.*;

public record Ticket(long id, String student, String category, String title, String description,
                     int severity, int impact, Status status, Instant created, Instant updated,
                     String note, List<String> history) {
    public enum Status { OPEN, IN_PROGRESS, RESOLVED, REOPENED }
    public Ticket { history = List.copyOf(history); }
    public int score(Instant now) {
        long days = Math.max(0, Duration.between(created, now).toDays());
        return Math.min(100, severity * 12 + impact * 7 + (int)Math.min(20, days * 2));
    }
    public String priority(Instant now) {
        int score = score(now);
        return score >= 75 ? "CRITICAL" : score >= 55 ? "HIGH" : score >= 35 ? "MEDIUM" : "LOW";
    }
    // SLA is fixed at submission to avoid a moving deadline as priority ages.
    public Instant deadline() {
        int base = severity * 12 + impact * 7;
        return created.plus(Duration.ofHours(base >= 75 ? 12 : base >= 55 ? 24 : base >= 35 ? 72 : 120));
    }
    public boolean overdue(Instant now) { return status != Status.RESOLVED && now.isAfter(deadline()); }
    public Ticket transition(Status next, String note, Instant now) {
        boolean allowed = switch (status) {
            case OPEN, REOPENED -> next == Status.IN_PROGRESS;
            case IN_PROGRESS -> next == Status.RESOLVED;
            case RESOLVED -> next == Status.REOPENED;
        };
        if (!allowed) throw new IllegalArgumentException("Invalid status transition");
        if ((next == Status.RESOLVED || next == Status.REOPENED) && note.isBlank())
            throw new IllegalArgumentException("A resolution or reopening note is required");
        var log = new ArrayList<>(history);
        log.add(now + " | " + status + " -> " + next + (note.isBlank() ? "" : " | " + note));
        return new Ticket(id,student,category,title,description,severity,impact,next,created,now,note,log);
    }
}
