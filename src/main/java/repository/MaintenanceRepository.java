package repository;

import model.Maintenance;
import model.MaintenanceType;

import java.util.List;
import java.util.UUID;

public interface MaintenanceRepository {
    void save(Maintenance maintenance);
    Maintenance findById(UUID id);
    List<Maintenance> findAll();
    List<Maintenance> findByCarId(UUID carId);
    Maintenance findLastByType(UUID carId, MaintenanceType type); // null, если ТО такого типа ещё не было
    void deleteByID(UUID id);
    void deleteByCarId(UUID carId);

}