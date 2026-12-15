package pl.riszercz.api;
import java.time.LocalDate;
import java.util.Objects;
public record SearchRequest(String service, String location, LocalDate from, LocalDate to) {
    public SearchRequest {
        if (service == null || service.isBlank() || location == null || location.isBlank())
            throw new IllegalArgumentException("Search scope must not be blank");
        Objects.requireNonNull(from); Objects.requireNonNull(to);
        if (to.isBefore(from)) throw new IllegalArgumentException("Invalid date range");
    }
}
