package service;

import model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import repository.MaintenanceRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public class MaintenanceService {
    private static final Logger log = LoggerFactory.getLogger(MaintenanceService.class);

    private final static int SOON_KM = 1000;
    private final static int SOON_DAYS = 14;

    private final MaintenanceRepository repository;

    public MaintenanceService(MaintenanceRepository repository){
        this.repository = repository;
    }

    public Maintenance add(UUID carId, MaintenanceType type, LocalDate date, int mileage, double cost, String note){
        log.debug("Сохраняю ТО: машина {}, тип {}, {} км", carId, type, mileage);
        Maintenance maintenance = new Maintenance(
                carId, type, date, mileage, cost, note);
        repository.save(maintenance);
        return maintenance;
    }

    public double getTotalCost(UUID carId) {
        double sum = 0;
        for (Maintenance m : repository.findByCarId(carId)) {
            sum += m.getCost();
        }
        return sum;
    }

    public void delete(UUID maintenanceId) {
        repository.deleteByID(maintenanceId);
    }

    public List<Maintenance> getHistory(UUID carId) {
        List<Maintenance> all = repository.findByCarId(carId);
        return all;
    }

    public Maintenance getLastByType(UUID carId, MaintenanceType type) {
        return repository.findLastByType(carId, type);
    }

    public MaintenanceDue calcDue(UUID carId, MaintenanceType type, int currentMileage) {
        if (!type.isTrackable()) {
            return null;
        }
        Maintenance last = repository.findLastByType(carId, type);
        if (last == null) {
            return null;
        }

        int dueMileage = 0;
        int kmLeft = 0;
        if (type.getDefaultIntervalKm() != null) {
            dueMileage = last.getMileage() + type.getDefaultIntervalKm();
            kmLeft = dueMileage - currentMileage;
        }

        LocalDate dueDate = null;
        if (type.getDefaultIntervalMonths() != null) {
            dueDate = last.getDate().plusMonths(type.getDefaultIntervalMonths());
        }

        LocalDate today = LocalDate.now();
        boolean overdue = (kmLeft != 0 && kmLeft <= 0)
                || (dueDate != null && !today.isBefore(dueDate));
        boolean soon = (kmLeft != 0 && kmLeft <= SOON_KM)
                || (dueDate != null && !today.plusDays(SOON_DAYS).isBefore(dueDate));

        DueStatus status = overdue ? DueStatus.OVERDUE : soon ? DueStatus.SOON : DueStatus.OK;
        log.debug("ТО по машине {}: {} — {}, осталось {} км", carId, type, status, kmLeft);
        return new MaintenanceDue(type, dueMileage, dueDate, kmLeft, status);
    }
    public List<MaintenanceDue> getUpcoming(UUID carId, int currentMileage) {
        List<MaintenanceDue> result = new ArrayList<>();
        for (MaintenanceType type : MaintenanceType.values()) {
            MaintenanceDue due = calcDue(carId, type, currentMileage);
            if (due != null) {
                result.add(due);
            }
        }
        result.sort(Comparator.comparing(MaintenanceDue::getStatus).reversed());
        return result;
    }
    public List<Maintenance> getAllMaintenanceByCarId(UUID carId) {
        List<Maintenance> carRecords = repository.findByCarId(carId);
        carRecords.sort(Comparator.comparingInt(Maintenance::getMileage));
        return carRecords;
    }
    public void deleteMaintenance(UUID carId, UUID maintenanceId) {
        Maintenance maintenance = repository.findById(maintenanceId);
        if (maintenance == null || !maintenance.getCarId().equals(carId)) {
            log.warn("ТО {} не найдено или относится к другой машине ({}), удалять нечего", maintenanceId, carId);
            return;
        }
        repository.deleteByID(maintenanceId);
    }
    public void deleteAllByCarId(UUID carId) {
        log.info("Чищу все записи ТО машины {}", carId);
        repository.deleteByCarId(carId);
    }
}
