import bot.Bot;
import bot.TelegramBotRunner;
import config.HibernateUtil;
import handler.BotCommandHandler;
import model.Maintenance;
import org.hibernate.SessionFactory;
import repository.*;
import service.CarService;
import service.MaintenanceService;
import service.RefuelingService;

public class Main {
    public static void main(String[] args) {
        String dbUrl = System.getenv().getOrDefault("DB_URL", "jdbc:postgresql://localhost:5433/car_logbook?sslmode=disable");
        String dbUser = System.getenv().getOrDefault("DB_USER", "car_user");
        String dbPassword = System.getenv().getOrDefault("DB_PASSWORD", "ваш_пароль");

        SessionFactory sessionFactory = HibernateUtil.buildSessionFactory(dbUrl, dbUser, dbPassword);


        CarRepository carRepository = new PostgresCarRepository(sessionFactory);
        RefuelingRepository refuelingRepository = new PostgresRefuelingRepository(sessionFactory);
        MaintenanceRepository maintenanceRepository = new PostgresMaintenanceRepository(sessionFactory);

//        CarRepository carRepository = new InMemoryCarRepository();
//        RefuelingRepository refuelingRepository = new InMemoryRefuelingRepository();
//        MaintenanceRepository maintenanceRepository = new InMemoryMaintenanceRepository();

        RefuelingService refuelingService = new RefuelingService(refuelingRepository);
        MaintenanceService maintenanceService = new MaintenanceService(maintenanceRepository);
        CarService carService = new CarService(carRepository, refuelingService, maintenanceService);
        BotCommandHandler botHandler = new BotCommandHandler(
                refuelingService,
                carService,
                maintenanceService
        );

        Bot bot = new TelegramBotRunner(botHandler);
        bot.run();
    }
}