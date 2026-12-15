package pl.riszercz.app;
import pl.riszercz.api.*;
import java.util.*;
public final class InMemoryObservationStore implements ObservationStore {
    private final List<Observation> history = new ArrayList<>();
    @Override public synchronized void append(Observation observation) { history.add(observation); }
    @Override public synchronized Optional<Observation> latestComplete(String provider, SearchRequest scope) {
        return history.stream().filter(o -> o.provider().equals(provider) && o.scope().equals(scope)
                && o.result().outcome() == SearchResult.Outcome.COMPLETE)
                .reduce((a,b) -> b);
    }
}
