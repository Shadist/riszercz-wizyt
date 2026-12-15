package pl.riszercz.core;
import pl.riszercz.api.*;
import java.time.Clock;
import java.util.*;
public final class Observer {
    private final ObservationStore store;
    private final Clock clock;
    private final ChangeDetector detector = new ChangeDetector();
    public Observer(ObservationStore store, Clock clock) {
        this.store = Objects.requireNonNull(store); this.clock = Objects.requireNonNull(clock);
    }
    // Serialized single-process polling primitive; scheduling and persistent locking are not implemented.
    public synchronized Optional<ChangeSet> poll(AvailabilityProvider provider, SearchRequest scope) {
        var previous = store.latestComplete(provider.key(), scope);
        var observation = new Observation(provider.key(), scope, clock.instant(), provider.search(scope));
        store.append(observation);
        return previous.flatMap(p -> detector.compare(p, observation));
    }
}
