package pl.riszercz.api;
import java.time.LocalDate;
import java.util.*;
public record SearchResult(Outcome outcome, Map<LocalDate, DayState> days, List<Term> terms) {
    public enum Outcome { COMPLETE, PARTIAL, AUTH_REQUIRED, ACCESS_BLOCKED, FAILED }
    public enum DayState { UNPUBLISHED, PARTIALLY_RELEASED, FULLY_BOOKED, NOT_OFFERED, AVAILABLE, UNKNOWN }
    public SearchResult {
        Objects.requireNonNull(outcome);
        days = Map.copyOf(days); terms = List.copyOf(terms);
        if (terms.stream().map(Term::identity).distinct().count() != terms.size())
            throw new IllegalArgumentException("Duplicate term identity");
        if (outcome != Outcome.COMPLETE && outcome != Outcome.PARTIAL && (!days.isEmpty() || !terms.isEmpty()))
            throw new IllegalArgumentException("Failed search cannot carry availability");
    }
}
