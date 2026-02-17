package service;

import domain.Car;
import domain.CarType;
import domain.Reservation;
import domain.ReservationResult;
import repository.CarRepository;
import repository.ReservationRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class InMemoryCarRentalService implements CarRentalService {
    private final CarRepository carRepository;
    private final ReservationRepository reservationRepository;

    public InMemoryCarRentalService(CarRepository carRepository,
                                    ReservationRepository reservationRepository) {
        this.carRepository = carRepository;
        this.reservationRepository = reservationRepository;
    }
    @Override
    public ReservationResult reserve(CarType carType, LocalDateTime start, int days) {
        if (days <= 0) {
            return new ReservationResult(false, "Number of days must be positive", null);
        }
        if (start == null) {
            return new ReservationResult(false, "Start date cannot be null", null);
        }

        LocalDateTime end = start.plusDays(days);

        Optional<Car> availableCar = carRepository.getCarsByType(carType).stream()
                .filter(car -> reservationRepository.isCarAvailable(car.id(), start, end))
                .findFirst();

        if (availableCar.isPresent()) {
            Reservation reservation = new Reservation(availableCar.get().id(), start, end);
            reservationRepository.addReservation(reservation);
            return new ReservationResult(true, "Reservation successful", reservation);
        }

        return new ReservationResult(false, "No available cars of type " + carType, null);
    }

    @Override
    public List<Reservation> getAllReservations() {
        return reservationRepository.getAllReservations();
    }
}
