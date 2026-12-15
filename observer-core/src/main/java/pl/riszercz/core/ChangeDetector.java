package pl.riszercz.core;
import pl.riszercz.api.*;
import java.util.*;
import static pl.riszercz.api.SearchResult.Outcome.COMPLETE;
public final class ChangeDetector {
    public Optional<ChangeSet> compare(Observation before, Observation after) {
        if (!before.provider().equals(after.provider()) || !before.scope().equals(after.scope())
                || before.result().outcome() != COMPLETE || after.result().outcome() != COMPLETE
                || after.observedAt().isBefore(before.observedAt())) return Optional.empty();
        var old = before.result(); var now = after.result();
        var oldIds = new HashSet<String>(); old.terms().forEach(t -> oldIds.add(t.identity()));
        var newIds = new HashSet<String>(); now.terms().forEach(t -> newIds.add(t.identity()));
        var added = now.terms().stream().filter(t -> !oldIds.contains(t.identity())).toList();
        var removed = old.terms().stream().filter(t -> !newIds.contains(t.identity())).toList();
        var days = new ArrayList<ChangeSet.DayChange>();
        for (var entry : new TreeMap<>(now.days()).entrySet()) {
            var previous = old.days().get(entry.getKey());
            if (previous != null && previous != SearchResult.DayState.UNKNOWN
                    && entry.getValue() != SearchResult.DayState.UNKNOWN && previous != entry.getValue())
                days.add(new ChangeSet.DayChange(entry.getKey(), previous, entry.getValue()));
        }
        return Optional.of(new ChangeSet(before.observedAt(), after.observedAt(), added, removed, days));
    }
}
