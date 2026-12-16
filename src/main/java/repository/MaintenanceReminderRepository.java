package repository;

import model.MaintenanceReminder;
import model.MaintenanceType;

import java.util.UUID;

public interface MaintenanceReminderRepository {
    MaintenanceReminder find(UUID carId, MaintenanceType type, UUID maintenanceId);

    void save(MaintenanceReminder reminder);

    void deleteByCarId(UUID carId);
}