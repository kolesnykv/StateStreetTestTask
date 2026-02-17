package domain;

public record ReservationResult(boolean success, String message, Reservation reservation) {
}
