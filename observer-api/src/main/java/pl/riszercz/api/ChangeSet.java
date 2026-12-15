package pl.riszercz.api;
import java.time.*;
import java.util.*;
public record ChangeSet(Instant lastObservedAt, Instant firstChangedAt, List<Term> added,
                        List<Term> removed, List<DayChange> days) {
    public record DayChange(LocalDate day, SearchResult.DayState before, SearchResult.DayState after) {}
    public ChangeSet {
        Objects.requireNonNull(lastObservedAt); Objects.requireNonNull(firstChangedAt);
        if (firstChangedAt.isBefore(lastObservedAt)) throw new IllegalArgumentException("Invalid observation interval");
        added = List.copyOf(added); removed = List.copyOf(removed); days = List.copyOf(days);
    }
    public boolean isEmpty() { return added.isEmpty() && removed.isEmpty() && days.isEmpty(); }
}
