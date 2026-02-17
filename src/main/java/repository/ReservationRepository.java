package repository;

import domain.Reservation;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public class ReservationRepository {

    private final Map<UUID, Reservation> reservations = new HashMap<>();

    public void addReservation(Reservation reservation) {
        reservations.put(reservation.id(), reservation);
    }

    public void removeReservation(UUID reservationId) {
        reservations.remove(reservationId);
    }

    public List<Reservation> getAllReservations() {
        return new ArrayList<>(reservations.values());
    }

    public List<Reservation> getReservationsForCar(UUID carId) {
        return reservations.values().stream()
                .filter(r -> r.carId().equals(carId))
                .collect(Collectors.toList());
    }

    public boolean isCarAvailable(UUID carId, LocalDateTime start, LocalDateTime end) {
        return getReservationsForCar(carId).stream()
                .noneMatch(r -> r.overlaps(start, end));
    }

    public void clear() {
        reservations.clear();
    }
}
