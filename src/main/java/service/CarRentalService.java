package service;

import domain.CarType;
import domain.Reservation;
import domain.ReservationResult;

import java.time.LocalDateTime;
import java.util.List;

public interface CarRentalService {
    ReservationResult reserve(CarType car, LocalDateTime start, int days);
    List<Reservation> getAllReservations();
}
