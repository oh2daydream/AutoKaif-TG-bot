package repository;

import model.Maintenance;
import model.MaintenanceType;

import java.util.*;

public class InMemoryMaintenanceRepository implements MaintenanceRepository {

    private final Map<UUID, Maintenance> storage = new LinkedHashMap<>();

    @Override
    public void save(Maintenance maintenance) {
        if (maintenance != null) {
            UUID id = maintenance.getId() != null ? maintenance.getId() : UUID.randomUUID();
            storage.put(id, maintenance);
        }
    }
    public void deleteByCarId(UUID carId) {
        storage.values().removeIf(item -> item.getCarId().equals(carId));
    }
    @Override
    public Maintenance findById(UUID id) {
        return storage.get(id);
    }

    @Override
    public List<Maintenance> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public List<Maintenance> findByCarId(UUID carId) {
        List<Maintenance> result = new ArrayList<>();
        for (Maintenance m : storage.values()) {
            if (m.getCarId().equals(carId)) {
                result.add(m);
            }
        }
        result.sort(Comparator.comparing(Maintenance::getDate).reversed());
        return result;
    }

    @Override
    public Maintenance findLastByType(UUID carId, MaintenanceType type) {
        Maintenance last = null;
        for (Maintenance m : storage.values()) {
            if (m.getCarId().equals(carId) && m.getType() == type) {
                if (last == null || m.getDate().isAfter(last.getDate())) {
                    last = m;
                }
            }
        }
        return last;
    }

    @Override
    public void deleteByID(UUID id) {
        storage.remove(id);
    }
}