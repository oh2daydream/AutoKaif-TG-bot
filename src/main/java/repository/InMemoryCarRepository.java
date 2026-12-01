package repository;

import model.Car;

import java.util.*;

public class InMemoryCarRepository implements CarRepository {
    private final Map<UUID, Car> storage = new LinkedHashMap<>();

    @Override
    public Car save(Car car) {
        if (car.getId() == null) {
            car.setId(UUID.randomUUID());
        }
        storage.put(car.getId(), car);
        return car;
    }

    @Override
    public List<Car> findByUserId(long userId) {
        List<Car> result = new ArrayList<>();
        for (Car car : storage.values()) {
            if (car.getUserId() == userId) {
                result.add(car);
            }
        }
        return result;
    }

    @Override
    public Car findById(UUID id) {
        return storage.get(id);
    }

    @Override
    public List<Car> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public boolean deleteByID(UUID id) {
        return storage.remove(id) != null;
    }
}
