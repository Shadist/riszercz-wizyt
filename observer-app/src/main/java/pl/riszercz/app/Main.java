package pl.riszercz.app;
import pl.riszercz.api.*;
import pl.riszercz.core.Observer;
import pl.riszercz.mock.MockProvider;
import java.time.*;
import java.util.*;
public final class Main {
    public static void main(String[] args) {
        var day = LocalDate.now(Clock.systemUTC()).plusDays(1);
        var scope = new SearchRequest("demo-service", "demo-location", day, day);
        var provider = new MockProvider(List.of(
            new SearchResult(SearchResult.Outcome.COMPLETE, Map.of(day, SearchResult.DayState.UNPUBLISHED), List.of()),
            new SearchResult(SearchResult.Outcome.COMPLETE, Map.of(day, SearchResult.DayState.PARTIALLY_RELEASED), List.of())
        ));
        var observer = new Observer(new InMemoryObservationStore(), Clock.systemUTC());
        observer.poll(provider, scope);
        System.out.println(observer.poll(provider, scope).orElseThrow());
    }
}
