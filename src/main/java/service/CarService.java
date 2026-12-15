package service;

import model.Car;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import repository.CarRepository;
import repository.MaintenanceReminderRepository;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;


public class CarService {
    private static final Logger log = LoggerFactory.getLogger(CarService.class);

    private final CarRepository carRepository;
    private final RefuelingService refuelingService;
    private final MaintenanceService maintenanceService;
    private final MaintenanceReminderRepository reminderRepository;
    private final Map<Long, UUID> userActiveCars = new ConcurrentHashMap<>();

    public CarService(
            CarRepository carRepository,
            RefuelingService refuelingService,
            MaintenanceService maintenanceService,
            MaintenanceReminderRepository reminderRepository
    ) {
        this.carRepository = carRepository;
        this.refuelingService = refuelingService;
        this.maintenanceService = maintenanceService;
        this.reminderRepository = reminderRepository;
    }

    //методы-------------------
    public Car registerCar(String brand, long userId, String model, int year, double tankCapacity, int currentMileage) {
        Car car = new Car(userId, brand, model, year, tankCapacity, currentMileage);
        Car savedCar = carRepository.save(car);
        log.info("Машина сохранена: {} {} ({} г.), владелец {}, UUID {}", brand, model, year, userId, savedCar.getId());
        return savedCar;
    }

    public List<Car> getCarsByUserId(long userId) {
        return carRepository.findByUserId(userId);
    }
    //геттер-------------------

    public List<Car> getAllCars() {
        return carRepository.findAll();
    }

    //проверки-------------------
    public boolean hasCar(long userId) {
        return !carRepository.findByUserId(userId).isEmpty();
    }

    public Car getActiveCar(long userId) {
        UUID activeCarId = userActiveCars.get(userId);
        if (activeCarId != null) {
            Car car = carRepository.findById(activeCarId);
            if (car != null) return car;
            log.warn("У пользователя {} активная машина {} пропала из базы — беру первую", userId, activeCarId);
        }
        List<Car> userCars = getCarsByUserId(userId);
        if (!userCars.isEmpty()) {
            Car defaultCar = userCars.get(0);
            userActiveCars.put(userId, defaultCar.getId());
            return defaultCar;
        }
        return null;
    }

    public boolean updateMileage(UUID carId, int newMileage) {
        Car car = carRepository.findById(carId);
        if (car == null) return false;
        boolean updated = car.updateMileage(newMileage);
        if (updated) {
            carRepository.save(car);
            log.info("Пробег машины {} теперь {} км", carId, newMileage);
            if (mileageListener!=null){
                mileageListener.accept(car);
            }
        }
        return updated;
    }

    public void setActiveCar(long userId, UUID carId) {
        if (carId != null && carRepository.findById(carId) != null) {
            userActiveCars.put(userId, carId);
        }
    }

    public Car getCarById(UUID id) {
        return carRepository.findById(id);
    }

    public void deleteCar(long userId, UUID carId) {
        Car car = carRepository.findById(carId);
        if (car == null || car.getUserId() != userId) {
            return;
        }
        refuelingService.deleteAllByCarID(carId);
        maintenanceService.deleteAllByCarId(carId);
        carRepository.deleteByID(carId);
        reminderRepository.deleteByCarId(carId);
        userActiveCars.remove(userId, carId);
        log.info("Машина {} удалена вместе с заправками и ТО", carId);
    }
    private Consumer<Car> mileageListener;

    public void setMileageListener(Consumer<Car> listener){
        this.mileageListener = listener;
    }
}
