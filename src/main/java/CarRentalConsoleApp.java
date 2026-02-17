import domain.Car;
import domain.CarType;
import domain.Reservation;
import domain.ReservationResult;
import repository.CarRepository;
import repository.ReservationRepository;
import service.CarRentalService;
import service.InMemoryCarRentalService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Scanner;

public class CarRentalConsoleApp {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        CarRepository carRepository = new CarRepository();
        ReservationRepository reservationRepository = new ReservationRepository();

        carRepository.addCars(Map.of(
                CarType.SEDAN, 2,
                CarType.SUV, 2,
                CarType.VAN, 1
        ));

        CarRentalService rentalService = new InMemoryCarRentalService(carRepository, reservationRepository);

        while (true) {
            System.out.println("\n--- Car Rental Menu ---");
            System.out.println("1. New Reservation");
            System.out.println("2. Show All Reservations");
            System.out.println("3. Cancel All Reservations");
            System.out.println("4. Exit");
            System.out.print("Choose an option: ");

            String input = scanner.nextLine();

            switch (input) {
                case "1" -> handleNewReservation(scanner, rentalService);
                case "2" -> showAllReservations(rentalService, carRepository);
                case "3" -> cancelAllReservations(reservationRepository);
                case "4" -> {
                    System.out.println("Exiting application...");
                    return;
                }
                default -> System.out.println("Invalid option, try again.");
            }
        }
    }

    private static void handleNewReservation(Scanner scanner, CarRentalService rentalService) {
        try {
            System.out.print("Enter car type (SEDAN, SUV, VAN): ");
            CarType type = CarType.valueOf(scanner.nextLine().toUpperCase());

            System.out.print("Enter start date and time (yyyy-MM-dd HH:mm): ");
            LocalDateTime start = LocalDateTime.parse(scanner.nextLine(), DATE_FORMAT);

            System.out.print("Enter number of days: ");
            int days = Integer.parseInt(scanner.nextLine());

            ReservationResult result = rentalService.reserve(type, start, days);

            if (result.success()) {
                System.out.println("Reservation successful! Reservation ID: " + result.reservation().id());
            } else {
                System.out.println("Reservation failed: " + result.message());
            }

        } catch (IllegalArgumentException e) {
            System.out.println("Invalid input: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void cancelAllReservations(ReservationRepository reservationRepository) {
        reservationRepository.clear();
        System.out.println("All reservations have been canceled.");
    }

    private static void showAllReservations(CarRentalService rentalService, CarRepository carRepository) {
        System.out.println("\n--- All Reservations ---");
        for (Reservation r : rentalService.getAllReservations()) {
            String carType = carRepository.getCarById(r.carId())
                    .map(Car::type)
                    .map(Enum::name)
                    .orElse("UNKNOWN");

            System.out.printf("Reservation ID: %s, Car Type: %s, Car ID: %s, Start: %s, End: %s%n",
                    r.id(), carType, r.carId(),
                    r.start().format(DATE_FORMAT),
                    r.end().format(DATE_FORMAT));
        }
        if (rentalService.getAllReservations().isEmpty()) {
            System.out.println("No reservations yet.");
        }
    }
}
