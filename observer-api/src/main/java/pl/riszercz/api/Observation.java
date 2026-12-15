package pl.riszercz.api;
import java.time.Instant;
import java.util.Objects;
public record Observation(String provider, SearchRequest scope, Instant observedAt, SearchResult result) {
    public Observation {
        Objects.requireNonNull(provider); Objects.requireNonNull(scope);
        Objects.requireNonNull(observedAt); Objects.requireNonNull(result);
    }
}
