import domain.CarType;
import domain.ReservationResult;
import org.junit.jupiter.api.Test;
import repository.CarRepository;
import repository.ReservationRepository;
import service.CarRentalService;
import service.InMemoryCarRentalService;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class CarRentalServiceTest {

    @Test
    void shouldReserveCarWhenAvailable() {
        CarRepository carRepository = new CarRepository();
        ReservationRepository reservationRepository = new ReservationRepository();

        carRepository.addCar(UUID.randomUUID(), CarType.SEDAN);

        CarRentalService service = new InMemoryCarRentalService(carRepository, reservationRepository);

        LocalDateTime start = LocalDateTime.of(2026, 1, 1, 10, 0);

        ReservationResult result = service.reserve(CarType.SEDAN, start, 3);

        assertTrue(result.success());
        assertNotNull(result.reservation());
        assertEquals(CarType.SEDAN, carRepository.getCarById(result.reservation().carId()).orElseThrow().type());
    }

    @Test
    void shouldFailWhenNoCarsAvailable() {
        CarRepository carRepository = new CarRepository();
        ReservationRepository reservationRepository = new ReservationRepository();

        UUID sedanId = UUID.randomUUID();
        carRepository.addCar(sedanId, CarType.SEDAN);

        CarRentalService service = new InMemoryCarRentalService(carRepository, reservationRepository);

        LocalDateTime start = LocalDateTime.of(2026, 1, 1, 10, 0);

        service.reserve(CarType.SEDAN, start, 3);

        ReservationResult secondAttempt = service.reserve(CarType.SEDAN, start.plusHours(1), 2);

        assertFalse(secondAttempt.success());
        assertNull(secondAttempt.reservation());
        assertEquals("No available cars of type SEDAN", secondAttempt.message());
    }

    @Test
    void shouldAllowReservationIfNoOverlap() {
        CarRepository carRepository = new CarRepository();
        ReservationRepository reservationRepository = new ReservationRepository();

        UUID sedanId = UUID.randomUUID();
        carRepository.addCar(sedanId, CarType.SEDAN);

        CarRentalService service = new InMemoryCarRentalService(carRepository, reservationRepository);

        LocalDateTime start = LocalDateTime.of(2026, 1, 1, 10, 0);

        service.reserve(CarType.SEDAN, start, 3);

        ReservationResult next = service.reserve(CarType.SEDAN, start.plusDays(3), 2);

        assertTrue(next.success());
        assertNotNull(next.reservation());
    }

    @Test
    void shouldUseAnotherCarIfAvailable() {
        CarRepository carRepository = new CarRepository();
        ReservationRepository reservationRepository = new ReservationRepository();

        UUID sedan1 = UUID.randomUUID();
        UUID sedan2 = UUID.randomUUID();
        carRepository.addCar(sedan1, CarType.SEDAN);
        carRepository.addCar(sedan2, CarType.SEDAN);

        CarRentalService service = new InMemoryCarRentalService(carRepository, reservationRepository);

        LocalDateTime start = LocalDateTime.of(2026, 1, 1, 10, 0);

        ReservationResult first = service.reserve(CarType.SEDAN, start, 3);
        assertTrue(first.success());

        ReservationResult second = service.reserve(CarType.SEDAN, start.plusHours(1), 2);
        assertTrue(second.success());

        assertNotEquals(first.reservation().carId(), second.reservation().carId());
    }
}
