package model;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.UUID;
@Entity
@Table(name = "maintenance")
public class Maintenance {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "car_id", nullable = false)
    private UUID carId;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private MaintenanceType type;

    @Column(name = "maintenance_date", nullable = false)
    private LocalDate date;

    @Column(name = "mileage", nullable = false)
    private int mileage;

    @Column(name = "cost", nullable = false)
    private double cost;

    @Column(name = "note", length = 500)
    private String note;

    protected Maintenance(){}

    public Maintenance(UUID carId, MaintenanceType type, LocalDate date, int mileage, double cost, String note){
        this.carId = carId;
        this.type = type;
        this.date = date;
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
