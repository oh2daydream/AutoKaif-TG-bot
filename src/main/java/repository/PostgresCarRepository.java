package repository;

import model.Car;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.List;
import java.util.UUID;

public class PostgresCarRepository implements CarRepository {
    private final SessionFactory sessionFactory;

    public PostgresCarRepository(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public Car save(Car car) {
        if (car.getId() == null) {
            car.setId(UUID.randomUUID());
        }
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
    public boolean deleteByID(UUID id) {
        try (Session session = sessionFactory.openSession()) {
            Transaction tx = session.beginTransaction();
            Car car = session.get(Car.class, id);
            if (car == null) {
                tx.rollback();
                return false;
            }
            session.remove(car);
            tx.commit();
            return true;
        }
    }
}