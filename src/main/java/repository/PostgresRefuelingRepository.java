package repository;

import model.Refueling;
import org.hibernate.SessionFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.UUID;

public class PostgresRefuelingRepository implements RefuelingRepository {
    private static final Logger log = LoggerFactory.getLogger(PostgresRefuelingRepository.class);

    private final SessionFactory sessionFactory;

    public PostgresRefuelingRepository(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public void save(Refueling refueling) {
        log.debug("Refueling.save: {} (машина {}, {} км)", refueling.getId(), refueling.getCarId(), refueling.getMileage());
        sessionFactory.inTransaction(session -> {
            session.merge(refueling);
        });
    }

    @Override
    public Refueling findById(UUID id) {
        return sessionFactory.fromTransaction(session -> {
            return session.get(Refueling.class, id);
        });
    }

    @Override
    public List<Refueling> findAll() {
        return sessionFactory.fromTransaction(session -> {
            return session.createSelectionQuery("FROM Refueling", Refueling.class).getResultList();
        });
    }

    @Override
    public List<Refueling> findByCarID(UUID carId) {
        return sessionFactory.fromTransaction(session -> {
            String hql = "FROM Refueling r WHERE r.carId = :carId ORDER BY r.mileage ASC";

            return session.createSelectionQuery(hql, Refueling.class).setParameter("carId", carId).getResultList();
        });
    }
    @Override
    public void deleteByCarId(UUID carId) {
        sessionFactory.inTransaction(session -> {
            session.createMutationQuery("DELETE FROM Refueling r WHERE r.carId = :carId")
                    .setParameter("carId", carId)
                    .executeUpdate();
        });
    }
    @Override
    public void deleteByID(UUID id) {
        sessionFactory.inTransaction(session -> {
            Refueling refueling = session.get(Refueling.class, id);
            if (refueling != null) {
                session.remove(refueling);
            }
        });
    }

    @Override
    public void deleteAllByCarID(UUID carId) {
        sessionFactory.inTransaction(session -> {
            session.createMutationQuery("DELETE FROM Refueling r WHERE r.carId = :carId")
                    .setParameter("carId", carId)
                    .executeUpdate();
        });
    }
}