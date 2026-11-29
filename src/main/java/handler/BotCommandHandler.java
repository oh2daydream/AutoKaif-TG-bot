package handler;

import model.Car;
import model.FuelStats;
import model.Refueling;
import service.CarService;
import service.RefuelingService;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import static org.apache.commons.lang3.StringUtils.isNumeric;

public class BotCommandHandler {
    private final RefuelingService refuelingService;
    private final CarService carService;

    private final Map<Long, DialogHandler> activeDialogs = new ConcurrentHashMap<>();

    public BotCommandHandler(RefuelingService refuelingService, CarService carService) {
        this.refuelingService = refuelingService;
        this.carService = carService;
    }

    public String handleMessage(long userId, String input) {
        if (input == null || input.trim().isEmpty()) {
            return "Пожалуйста, Введите команду или текст";
        }
        String message = input.trim();
        if ("/cancel".equalsIgnoreCase(message)) {
            DialogHandler dialog = activeDialogs.remove(userId);
            if (dialog != null) {
                dialog.reset();
                return "❌ Действие отменено.";
            }
            return "Нет активных действий для отмены.";
        }
        DialogHandler activeDialog = activeDialogs.get(userId);
        if (activeDialog != null) {
            String response = activeDialog.handle(message);
            if (!activeDialog.isActive()) {
                activeDialogs.remove(userId);
            }
            return response;
        }
        return processCommand(userId, message);
    }

    private String processCommand(long userId, String command) {
        String[] tokens = command.split("\\s+");
        String mainCommand = tokens[0].toLowerCase();
        switch (mainCommand) {
            case "/start":
                return handleStart(userId);
            case "/help":
                return "ℹ️ Справка по командам:\n" +
                        "/addcar - Добавить автомобиль в гараж\n" +
                        "/garage - Посмотреть все автомобили\n" +
                        "/select <id> - Выбрать активный автомобиль (например: /select 1)\n" +
                        "/car - Карточка текущего активного авто\n" +
                        "/refuel - Записать новую заправку\n" +
                        "/stats - Статистика расхода топлива\n" +
                        "/history - Журнал чеков заправок\n" +
                        "Для выхода напишите 'exit'.";
            case "/addcar":
                CarAddHandler carHandler = new CarAddHandler(carService, userId);
                activeDialogs.put(userId, carHandler);
                return carHandler.start();
            case "/deletecar":
                return handleDeleteCar(userId, tokens);
            case "/garage":
                return buildGarageMessage(userId);
            case "/select":
                return handleSelectCar(userId, tokens);
            case "/car":
                Car active = carService.getActiveCar(userId);
                return active != null ? "Текущий активный профиль:\n" + active : "Гараж пуст. Добавьте авто через /addcar.";
            case "/refuel":
                Car carForRefuel = carService.getActiveCar(userId);
                if (carForRefuel == null) {
                    return "⚠️ В вашем гараже нет машин! Сначала добавьте авто через /addcar.";
                }
                RefuelingAddHandler refuelHandler = new RefuelingAddHandler(refuelingService, carService);
                activeDialogs.put(userId, refuelHandler);
                return refuelHandler.start(carForRefuel);
            case "/deleterefuel":
                return handleDeleteRefueling(userId, tokens);
            case "/stats":
                return buildStatsMessage(userId);
            case "/history":
                return buildHistoryMessage(userId);
            default:
                return "❓ Неизвестная команда. Введите /help для просмотра списка доступных действий.";
        }
    }

    private String handleStart(long userId) {
        Car activeCar = carService.getActiveCar(userId);
        if (activeCar != null) {
            return "👋 С возвращением в AutoKaif!\n\n" +
                    "🚗 Активный автомобиль: " + activeCar.getBrand() + " " + activeCar.getModel() +
                    " (" + activeCar.getCurrentMileage() + " км)\n\n" +
                    "Доступные действия:\n" +
                    "/refuel - Записать заправку\n" +
                    "/stats - Посмотреть расход топлива\n" +
                    "/garage - Список всех машин\n" +
                    "/help - Справка";
        } else {
            return "👋 Привет! Я бот бортового журнала AutoKaif.\n\n" +
                    "Ваш гараж пока пуст. Добавьте свой первый автомобиль через кнопку ниже\n";
        }
    }

    private String buildGarageMessage(long userId) {
        List<Car> cars = carService.getCarsByUserId(userId);
        if (cars.isEmpty()) {
            return "Гараж пуст. Добавьте автомобиль командой /addcar.";
        }
        Car activeCar = carService.getActiveCar(userId);
        StringBuilder sb = new StringBuilder("🚗 Ваш автопарк:\n");
        int index = 1;
        for (Car car : cars) {
            sb.append("• [ID ").append(index++).append(" UUID: ").append(car.getId()).append("] ")
                    .append(car.getBrand()).append(" ").append(car.getModel())
                    .append(" (").append(car.getCurrentMileage()).append(" км)");

            if (activeCar != null && activeCar.getId() != null && activeCar.getId().equals(car.getId())) {
                sb.append(" ⭐️ [АКТИВЕН]");
            }
            sb.append("\n");
        }
        sb.append("\nЧтобы переключить машину, напишите: /select <ID>");
        return sb.toString();
    }

    private String handleSelectCar(long userId, String[] tokens) {
        List<Car> cars = carService.getCarsByUserId(userId);
        if (cars.isEmpty()) {
            return "Гараж пуст. Сначала добавьте автомобиль через /addcar.";
        }
        if (tokens.length < 2) {
            return "⚠️ Укажите ID автомобиля. Например: /select 1\nСписок автомобилей: /garage";
        }
        String arg = tokens[1].trim();
        if (arg.matches("-?\\d+")) {
            int index = Integer.parseInt(arg);
            if (index < 1 || index > cars.size()) {
                return "❌ Автомобиля под номером " + index + " нет в гараже (всего машин: " + cars.size() + ").\nПроверьте список: /garage";
            }
            Car selected = cars.get(index - 1);
            carService.setActiveCar(userId, selected.getId());
            return "✅ Активным автомобилем выбран: " + selected.getBrand() + " " + selected.getModel() + "!";
        }
        try {
            UUID selectedId = UUID.fromString(arg);
            for (Car car : cars) {
                if (car.getId().equals(selectedId)) {
                    carService.setActiveCar(userId, car.getId());
                    return "✅ Активным автомобилем выбран: " + car.getBrand() + " " + car.getModel() + "!";
                }
            }
            return "❌ Автомобиль с таким ID не найден.";
        } catch (IllegalArgumentException e) {
            return "⚠️ Некорректный номер. Введите цифру из списка /garage. Пример: /select 1";
        }
    }

    private String buildStatsMessage(long userId) {
        Car activeCar = carService.getActiveCar(userId);
        if (activeCar == null) {
            return "Гараж пуст. Сначала зарегистрируйте автомобиль через /addcar";
        }
        FuelStats stats = refuelingService.calculateFuelStats(activeCar);
        if (stats == null) {
            return "📊 История заправок для [" + activeCar.getBrand() + " " + activeCar.getModel() + "] пока пуста.\n" +
                    "Добавьте первый чек через команду /refuel.";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("📊 СТАТИСТИКА: ").append(activeCar.getBrand()).append(" ").append(activeCar.getModel()).append("\n");
        sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        sb.append("⛽ ЗАПРАВКИ: ").append(stats.totalRefuelings)
                .append(" (полных: ").append(stats.fullTankCount)
                .append(", частичных: ").append(stats.partialTankCount).append(")\n");
        if (stats.avgDaysBetweenRefuels > 0) {
            sb.append(String.format("🗓 ПЕРИОДИЧНОСТЬ: в ср. раз в %.1f дн. (посл: %d дн.)\n", stats.avgDaysBetweenRefuels, stats.lastDaysBetweenRefuels));
        }
        if (stats.totalRefuelings >= 2) {
            sb.append(String.format("🛣 НА ОДНОМ БАКЕ: в ср. %.1f км (посл: %d км)\n\n", stats.avgDistance, stats.lastDistance));
        } else {
            sb.append("\n");
        }
        sb.append("🛢 ТОПЛИВО:\n");
        sb.append(String.format("• Всего залито:  %.2f л (в ср. %.2f л, посл: %.2f л)\n", stats.totalLiters, stats.avgLiters, stats.lastLiters));
        sb.append(String.format("• Цена за литр:  в ср. %.2f ₽ (посл: %.2f ₽)\n\n", stats.avgPricePerLiter, stats.lastPricePerLiter));
        sb.append("💰 РАСХОДЫ:\n");
        sb.append(String.format("• Всего трат:    %.2f ₽ (ср. чек: %.2f ₽, посл: %.2f ₽)\n", stats.totalCost, stats.avgCost, stats.lastCost));
        sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        if (stats.avgConsumption > 0) {
            sb.append(String.format("⭐️ Средний расход: %.2f л/100 км (%.2f км/л)\n", stats.avgConsumption, stats.avgKmPerLiter));
            sb.append(String.format("₽ Стоимость километра (последней заправки): %2f руб/км\n", stats.lastCostPerKm));
            sb.append(String.format("₽ Стоимость километра (за все время): %.2f руб/км\n", stats.avgCostPerKm));
        } else {
            sb.append("ℹ️ Средний расход: требуется от 2 заправок «до полного бака».\n");
        }
        if (stats.lastConsumption > 0) {
            sb.append(String.format("🏁 Последний бак:  %.2f л/100 км (%.2f км/л)\n", stats.lastConsumption, stats.lastKmPerLiter));
        }
        return sb.toString();
    }

    private String buildHistoryMessage(long userId) {
        Car activeCar = carService.getActiveCar(userId);
        if (activeCar == null) {
            return "Гараж пуст. Сначала зарегистрируйте автомобиль через /addcar";
        }
        List<Refueling> records = refuelingService.getAllRefuelingsByCarId(activeCar.getId());
        if (records.isEmpty()) {
            return "Журнал заправок автомобиля [" + activeCar.getBrand() + " " + activeCar.getModel() + " ] пуст.";
        }
        StringBuilder sb = new StringBuilder("📋 ЖУРНАЛ ЗАПРАВОК:\n");
        for (int i = 0; i < records.size(); i++) {
            sb.append(i + 1).append(". ").append(records.get(i).toString()).append("\n");
        }
        return sb.toString();
    }

    public boolean isDialogActive(long userId) {
        return activeDialogs.containsKey(userId);
    }

    public List<Refueling> getActiveCarRefuelings(long userId) {
        Car activeCar = carService.getActiveCar(userId);
        return activeCar != null ? refuelingService.getAllRefuelingsByCarId(activeCar.getId()) : List.of();
    }

    private String handleDeleteCar(long userId, String[] tokens) {
        List<Car> cars = carService.getCarsByUserId(userId);
        if (cars.isEmpty()) return "Гараж пуст.";
        if (tokens.length < 2) return "Укажите номер авто. Пример: /deletecar 1";
        String arg = tokens[1].trim();
        UUID targetId = null;
        if (arg.matches("\\d+")) {
            int idx = Integer.parseInt(arg);
            if (idx >= 1 && idx <= cars.size()) targetId = cars.get(idx - 1).getId();
        } else {
            try { targetId = UUID.fromString(arg); } catch (IllegalArgumentException ignored) {}
        }
        if (targetId != null && carService.deleteCar(userId, targetId)) {
            return "Автомобиль и его история заправок удалены";
        }
        return "❌ Автомобиль не найден.";
    }

    private String handleDeleteRefueling(long userId, String[] tokens) {
        Car activeCar = carService.getActiveCar(userId);
        if (activeCar == null) return "Гараж пуст.";
        List<Refueling> records = refuelingService.getAllRefuelingsByCarId(activeCar.getId());
        if (records.isEmpty()) return "Журнал справок пуст.";
        if (tokens.length < 2) return "Укажите номер чека. Пример: /deleterefuel 1";
        String arg = tokens[1].trim();
        UUID targetId = null;
        if (arg.matches("\\d+")) {
            int idx = Integer.parseInt(arg);
            if (idx >= 1 && idx <= records.size()) targetId = records.get(idx - 1).getId();
        } else {
            try { targetId = UUID.fromString(arg); } catch (IllegalArgumentException ignored) {}
        }
        if (targetId != null && refuelingService.deleteRefueling(activeCar.getId(), targetId)) {
            return "Запись о заправке удалена.";
        }
        return "❌ Чек не найден.";
    }

    public Car getActiveCar(long userId) {
        return carService.getActiveCar(userId);
    }

    public boolean hasCars(long userId) {
        return carService.hasCar(userId);
    }

    public List<Car> getUserCars(long userId) {
        return carService.getCarsByUserId(userId);
    }
}
