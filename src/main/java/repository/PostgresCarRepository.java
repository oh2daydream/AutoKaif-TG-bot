package repository;

import model.Car;
import model.Maintenance;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.UUID;

public class PostgresCarRepository implements CarRepository {
    private static final Logger log = LoggerFactory.getLogger(PostgresCarRepository.class);

    private final SessionFactory sessionFactory;

    public PostgresCarRepository(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public Car save(Car car) {
        if (car.getId() == null) {
            car.setId(UUID.randomUUID());
        }
        log.debug("Car.save: {}", car.getId());
        return sessionFactory.fromTransaction(session -> {
            return session.merge(car);
        });
    }

    @Override
    public List<Car> findByUserId(long userId) {
        return sessionFactory.fromTransaction(session -> {
            String hql = "FROM Car c WHERE c.userId = :userId";
            return session.createSelectionQuery(hql, Car.class)
                    .setParameter("userId", userId)
                    .getResultList();
        });
    }

    @Override
    public Car findById(UUID id) {
        return sessionFactory.fromTransaction(session -> {
            return session.get(Car.class, id);
        });
    }

    @Override
    public List<Car> findAll() {
        return sessionFactory.fromTransaction(session -> {
            return session.createSelectionQuery("FROM Car", Car.class).getResultList();
        });
    }

    @Override
    public void deleteByID(UUID id) {
        log.debug("Car.deleteByID: {}", id);
        sessionFactory.inTransaction(session -> {
            Car car = session.get(Car.class, id);
            if (car != null) {
                session.remove(car);
            }
        });
    }
}