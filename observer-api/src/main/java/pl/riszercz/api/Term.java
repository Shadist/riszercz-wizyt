package pl.riszercz.api;
import java.time.Instant;
import java.util.Objects;
public record Term(String identity, Instant start, Instant end, String facility) {
    public Term {
        if (identity == null || identity.isBlank()) throw new IllegalArgumentException("Missing identity");
        Objects.requireNonNull(start); Objects.requireNonNull(end); Objects.requireNonNull(facility);
        if (!end.isAfter(start)) throw new IllegalArgumentException("Invalid term interval");
    }
}
