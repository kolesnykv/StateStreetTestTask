package domain;

import java.time.LocalDateTime;
import java.util.UUID;

public record Reservation(UUID id, UUID carId, LocalDateTime start, LocalDateTime end) {
    public Reservation(UUID carId, LocalDateTime start, LocalDateTime end) {
        this(UUID.randomUUID(), carId, start, end);
    }
    public boolean overlaps(LocalDateTime otherStart, LocalDateTime otherEnd) {
        return start.isBefore(otherEnd) && otherStart.isBefore(end);
    }
}
