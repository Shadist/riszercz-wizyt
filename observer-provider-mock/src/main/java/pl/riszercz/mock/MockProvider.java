package pl.riszercz.mock;
import pl.riszercz.api.*;
import java.util.*;
public final class MockProvider implements AvailabilityProvider {
    private final Queue<SearchResult> results;
    public MockProvider(List<SearchResult> results) { this.results = new ArrayDeque<>(results); }
    @Override public String key() { return "mock"; }
    @Override public synchronized SearchResult search(SearchRequest request) {
        Objects.requireNonNull(request);
        return results.isEmpty() ? new SearchResult(SearchResult.Outcome.FAILED, Map.of(), List.of()) : results.remove();
    }
}
