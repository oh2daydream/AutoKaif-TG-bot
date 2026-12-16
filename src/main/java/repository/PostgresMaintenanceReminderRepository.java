package repository;

import model.MaintenanceReminder;
import model.MaintenanceType;
import org.hibernate.SessionFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;

public class PostgresMaintenanceReminderRepository implements MaintenanceReminderRepository {
    private static final Logger log = LoggerFactory.getLogger(PostgresMaintenanceReminderRepository.class);

    private final SessionFactory sessionFactory;

    public PostgresMaintenanceReminderRepository(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public MaintenanceReminder find(UUID carId, MaintenanceType type, UUID maintenanceId) {
        return sessionFactory.fromTransaction(session -> {
            String hql = "FROM MaintenanceReminder r " +
                    "WHERE r.carId = :carId AND r.type = :type AND r.maintenanceId = :mid";
            return session.createSelectionQuery(hql, MaintenanceReminder.class)
                    .setParameter("carId", carId)
                    .setParameter("type", type)
                    .setParameter("mid", maintenanceId)
                    .uniqueResult();
        });
    }

    @Override
    public void save(MaintenanceReminder reminder) {
        log.debug("MaintenanceReminder.save: машина {}, тип {}", reminder.getCarId(), reminder.getType());
        sessionFactory.inTransaction(session -> {
            if (reminder.getId() == null) {
                session.persist(reminder);
            } else {
                session.merge(reminder);
            }
        });
    }

    @Override
    public void deleteByCarId(UUID carId) {
        sessionFactory.inTransaction(session -> {
            session.createMutationQuery("DELETE FROM MaintenanceReminder r WHERE r.carId = :carId")
                    .setParameter("carId", carId)
                    .executeUpdate();
        });
    }
}