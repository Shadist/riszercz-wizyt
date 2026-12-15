package pl.riszercz.api;
import java.util.Optional;
public interface ObservationStore {
    void append(Observation observation);
    Optional<Observation> latestComplete(String provider, SearchRequest scope);
}
