package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class MaintenanceDue {
    private final MaintenanceType type;
    private final int dueMileage;
    private final LocalDate dueDate;
    private final int kmLeft;
    private final DueStatus status;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    public MaintenanceDue(MaintenanceType type, int dueMileage, LocalDate dueDate,
                          int kmLeft, DueStatus status) {
        this.type = type;
        this.dueMileage = dueMileage;
        this.dueDate = dueDate;
        this.kmLeft = kmLeft;
        this.status = status;
    }

    public MaintenanceType getType() { return type; }
    public Integer getDueMileage() { return dueMileage; }
    public LocalDate getDueDate() { return dueDate; }
    public Integer getKmLeft() { return kmLeft; }
    public DueStatus getStatus() { return status; }

    @Override
    public String toString() {
        String icon = status == DueStatus.OVERDUE ? "🔴"
                : status == DueStatus.SOON ? "🟡" : "🟢";
        StringBuilder sb = new StringBuilder(icon).append(" ").append(type.getTitle());
        if (kmLeft != 0) {
            sb.append(kmLeft > 0
                    ? ": осталось " + kmLeft + " км"
                    : ": просрочено на " + (-kmLeft) + " км");
        }
        if (dueDate != null) {
            sb.append(" (до ").append(dueDate.format(DATE_FMT)).append(")");
        }
        return sb.toString();
    }
}