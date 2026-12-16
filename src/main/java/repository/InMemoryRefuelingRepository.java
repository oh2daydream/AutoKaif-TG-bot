package repository;

import model.Refueling;

import java.util.*;

public class InMemoryRefuelingRepository implements RefuelingRepository {
    private final Map<UUID, Refueling> storage = new LinkedHashMap<>();

    @Override
    public void save(Refueling refueling) {
        if (refueling != null) {
            storage.put(refueling.getId(), refueling);
        }
    }
    @Override
    public Refueling findById(UUID id) {
        return storage.get(id);
    }

    @Override
    public List<Refueling> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public List<Refueling> findByCarID(UUID carId) {
        List<Refueling> carRefueling = new ArrayList<>();
        for (Refueling refueling : storage.values()) {
            if (refueling.getCarId().equals(carId)) {
                carRefueling.add(refueling);
            }
        }
        return carRefueling;
    }

    @Override
    public void deleteByID(UUID id){ storage.remove(id); }

    @Override
    public void deleteByCarId(UUID carId) {
        storage.values().removeIf(item -> item.getCarId().equals(carId));
    }

    @Override
    public void deleteAllByCarID(UUID carId) {
        storage.values().removeIf(r -> r.getCarId().equals(carId)); //лямбда выражение
    }
}

