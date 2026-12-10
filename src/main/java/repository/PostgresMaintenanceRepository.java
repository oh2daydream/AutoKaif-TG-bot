package repository;

import model.Maintenance;
import model.MaintenanceType;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.UUID;

public class PostgresMaintenanceRepository implements MaintenanceRepository {
    private final SessionFactory sessionFactory;

    public PostgresMaintenanceRepository(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public void save(Maintenance maintenance) {
        sessionFactory.inTransaction(session -> {
            session.persist(maintenance);
        });
    }

    @Override
    public Maintenance findById(UUID id) {
        return sessionFactory.fromTransaction(session -> {
            return session.get(Maintenance.class, id);
        });
    }

    @Override
    public List<Maintenance> findAll() {
        return sessionFactory.fromTransaction(session -> {
            return session.createSelectionQuery("FROM Maintenance", Maintenance.class)
                    .getResultList();
        });
    }

    @Override
    public List<Maintenance> findByCarId(UUID carId) {
        return sessionFactory.fromTransaction(session -> {
            String hql = "FROM Maintenance m WHERE m.carId = :carId ORDER BY m.date DESC, m.mileage DESC";

            return session.createSelectionQuery(hql, Maintenance.class)
                    .setParameter("carId", carId)
                    .getResultList();
        });
    }

    @Override
    public Maintenance findLastByType(UUID carId, MaintenanceType type) {
        return sessionFactory.fromTransaction(session -> {
            String hql = "FROM Maintenance m WHERE m.carId = :carId AND m.type = :type " +
                    "ORDER BY m.date DESC, m.mileage DESC";

            return session.createSelectionQuery(hql, Maintenance.class)
                    .setParameter("carId", carId)
                    .setParameter("type", type)
                    .setMaxResults(1)
                    .uniqueResult();
        });
    }

    @Override
    public void deleteByID(UUID id) {
        sessionFactory.inTransaction(session -> {
            Maintenance maintenance = session.get(Maintenance.class, id);
            if (maintenance != null) {
                session.remove(maintenance);
            }
        });
    }
    @Override
    public void deleteByCarId(UUID carId) {
        sessionFactory.inTransaction(session -> {
            session.createMutationQuery("DELETE FROM Maintenance m WHERE m.carId = :carId")
                    .setParameter("carId", carId)
                    .executeUpdate();
        });
    }
}