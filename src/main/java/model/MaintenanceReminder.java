package model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "maintenance_reminders", uniqueConstraints = @UniqueConstraint(columnNames = {"car_id", "type", "maintenance_id"}))
//защита от дублей
public class MaintenanceReminder {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "car_id", nullable = false)
    private UUID carId;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private MaintenanceType type;

    @Column(name = "maintenance_id", nullable = false)
    private UUID maintenanceId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private DueStatus status;

    @Column(name = "sent_date", nullable = false)
    private LocalDate sentDate;

    protected MaintenanceReminder() {}

    public MaintenanceReminder(UUID carId, MaintenanceType type, UUID maintenanceId,
                               DueStatus status, LocalDate sentDate) {
        this.carId = carId;
        this.type = type;
        this.maintenanceId = maintenanceId;
        this.status = status;
        this.sentDate = sentDate;
    }

    public UUID getId() { return id; }
    public UUID getCarId() { return carId; }
    public MaintenanceType getType() { return type; }
    public UUID getMaintenanceId() { return maintenanceId; }
    public DueStatus getStatus() { return status; }
    public LocalDate getSentDate() { return sentDate; }

    public void markSent(DueStatus status, LocalDate date) { //обновление записи напоминания
        this.status = status;
        this.sentDate = date;
    }
}