package pl.riszercz.it;
import org.junit.jupiter.api.Test;
import pl.riszercz.api.*;
import pl.riszercz.core.ChangeDetector;
import pl.riszercz.mock.MockProvider;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
class ObserverTest {
    private static final LocalDate DAY = LocalDate.of(2030,1,1);
    private static final Instant T = Instant.parse("2029-12-01T10:00:00Z");
    private static final SearchRequest SCOPE = new SearchRequest("service","region",DAY,DAY);
    private static final Term TERM = new Term("opaque-key",T.plusSeconds(86400),T.plusSeconds(87000),"facility");
    private SearchResult result(SearchResult.DayState state, Term... terms) {
        return new SearchResult(SearchResult.Outcome.COMPLETE,Map.of(DAY,state),List.of(terms));
    }
    private Observation obs(SearchResult r, long seconds) { return new Observation("mock",SCOPE,T.plusSeconds(seconds),r); }
    @Test void mockImplementsSharedContract() {
        AvailabilityProvider provider = new MockProvider(List.of(result(SearchResult.DayState.AVAILABLE,TERM)));
        assertEquals(List.of(TERM),provider.search(SCOPE).terms());
        assertEquals(SearchResult.Outcome.FAILED,provider.search(SCOPE).outcome());
    }
    @Test void publicationWithoutAvailableTerms() {
        var c = new ChangeDetector().compare(obs(result(SearchResult.DayState.UNPUBLISHED),0),
            obs(result(SearchResult.DayState.PARTIALLY_RELEASED),300)).orElseThrow();
        assertEquals(1,c.days().size()); assertTrue(c.added().isEmpty());
        assertEquals(T,c.lastObservedAt()); assertEquals(T.plusSeconds(300),c.firstChangedAt());
    }
    @Test void newAndUnchangedTerms() {
        var a = obs(result(SearchResult.DayState.FULLY_BOOKED),0);
        var b = obs(result(SearchResult.DayState.AVAILABLE,TERM),300);
        var d = new ChangeDetector();
        assertEquals(List.of(TERM),d.compare(a,b).orElseThrow().added());
        assertTrue(d.compare(b,obs(b.result(),600)).orElseThrow().isEmpty());
        assertEquals(List.of(TERM),d.compare(b,obs(a.result(),600)).orElseThrow().removed());
    }
    @Test void failureAndPartialNeverImplyRemoval() {
        var a = obs(result(SearchResult.DayState.AVAILABLE,TERM),0);
        for (var outcome : List.of(SearchResult.Outcome.FAILED,SearchResult.Outcome.AUTH_REQUIRED,
                SearchResult.Outcome.ACCESS_BLOCKED,SearchResult.Outcome.PARTIAL))
            assertTrue(new ChangeDetector().compare(a,obs(new SearchResult(outcome,Map.of(),List.of()),300)).isEmpty());
    }
    @Test void apiRejectsInvalidScopeAndDuplicateTerms() {
        assertThrows(IllegalArgumentException.class,()->new SearchRequest("s","l",DAY,DAY.minusDays(1)));
        assertThrows(IllegalArgumentException.class,()->result(SearchResult.DayState.AVAILABLE,TERM,TERM));
    }
}
