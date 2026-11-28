package model;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.UUID;
@Entity
@Table(name = "maintenance")
public class Maintenance {
    private UUID id;
    private UUID carId;
    private int mileage;
    private double cost;
    private String note;
    private LocalDate date;
    private MaintenanceType type;

    protected Maintenance(){}

    public Maintenance(UUID id, UUID carId, MaintenanceType type, int mileage, double cost, String note){
        this.id = id;
        this.carId = carId;
        this.type = type;
        this.mileage = mileage;
        this.cost = cost;
        this.note = note;
    }

    public UUID getId(){ return id; }

    public UUID getCarId(){ return carId; }

    public int getMileage(){ return mileage; }

    public double getCost(){ return cost; }

    public String getNote(){ return note; }

    public MaintenanceType getType() { return type; }

    public LocalDate getDate() { return date; }
}
