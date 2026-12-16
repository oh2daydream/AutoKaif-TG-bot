package config;


import model.Car;
import model.Maintenance;
import model.MaintenanceReminder;
import model.Refueling;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HibernateUtil {
    private static final Logger log = LoggerFactory.getLogger(HibernateUtil.class);

    public static SessionFactory buildSessionFactory(String dbUrl, String dbUser, String dbPassword) {
        log.info("Поднимаю SessionFactory: {}", dbUrl);

        Configuration configuration = new Configuration();

        configuration.setProperty("hibernate.connection.driver_class", "org.postgresql.Driver");
        configuration.setProperty("hibernate.connection.url", dbUrl);
        configuration.setProperty("hibernate.connection.username", dbUser);
        configuration.setProperty("hibernate.connection.password", dbPassword);

        configuration.setProperty("hibernate.hbm2ddl.auto", "update");
        configuration.setProperty("hibernate.show_sql", "true");
        configuration.setProperty("hibernate.format_sql", "true");

        configuration.addAnnotatedClass(Car.class);
        configuration.addAnnotatedClass(Refueling.class);
        configuration.addAnnotatedClass(Maintenance.class);
        configuration.addAnnotatedClass(MaintenanceReminder.class);

        SessionFactory sessionFactory = configuration.buildSessionFactory();
        log.info("SessionFactory готова, схема БД обновлена");
        return sessionFactory;
    }
}
