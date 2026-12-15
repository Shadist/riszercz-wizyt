package pl.riszercz.api;
public interface AvailabilityProvider {
    String key();
    SearchResult search(SearchRequest request);
}
