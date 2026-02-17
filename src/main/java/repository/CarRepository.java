package repository;

import domain.Car;
import domain.CarType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

public class CarRepository {
    private final Map<UUID, Car> cars = new HashMap<>();

    public void addCar(UUID id, CarType type) {
        Car car = new Car(id, type);
        cars.put(id, car);
    }

    public void addCars(Map<CarType, Integer> carsPerType) {
        carsPerType.forEach((type, count) -> {
            for (int i = 0; i < count; i++) {
                addCar(UUID.randomUUID(), type);
            }
        });
    }

    public List<Car> getCarsByType(CarType type) {
        return cars.values().stream()
                .filter(car -> car.type() == type)
                .collect(Collectors.toList());
    }

    public Optional<Car> getCarById(UUID id) {
        return Optional.ofNullable(cars.get(id));
    }

    public List<Car> getAllCars() {
        return new ArrayList<>(cars.values());
    }

    public boolean contains(UUID id) {
        return cars.containsKey(id);
    }

    public void removeCar(UUID id) {
        cars.remove(id);
    }

    public void clear() {
        cars.clear();
    }
}
