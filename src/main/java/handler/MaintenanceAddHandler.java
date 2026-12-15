package handler;

import model.Car;
import model.MaintenanceDue;
import model.MaintenanceType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import service.CarService;
import service.MaintenanceService;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class MaintenanceAddHandler implements DialogHandler {
    private static final Logger log = LoggerFactory.getLogger(MaintenanceAddHandler.class);

    private final CarService carService;
    private final MaintenanceService maintenanceService;
    private boolean active = false;
    private int step = 0;
    private Car targetCar;
    private MaintenanceType type;
    private int mileage;
    private double cost;

    public MaintenanceAddHandler(MaintenanceService maintenanceService, CarService carService) {
        this.maintenanceService = maintenanceService;
        this.carService = carService;
    }

    public boolean isActive() {
        return active;
    }

    public String start(Car activeCar) {
        if (activeCar == null) {
            return "⚠️ Сначала выберите автомобиль из гаража с помощью команды /select <ID>!";
        }
        this.targetCar = activeCar;
        this.active = true;
        this.step = 0;
        log.info("Внесение ТО для машины {} ({} км)", targetCar.getId(), targetCar.getCurrentMileage());
        return "🔧 Внесение ТО для: " + targetCar.getBrand() + " " + targetCar.getModel() + "\n" +
                "Шаг 1 из 4: Выберите тип работ (отправьте номер):\n" +
                typeMenu() +
                "(Для отмены введите /cancel)";
    }

    public void reset() {
        this.active = false;
        this.step = 0;
        this.targetCar = null;
        this.type = null;
        this.mileage = 0;
        this.cost = 0.0;
    }
    public String handle(String input) {
        String message = input.trim();
        log.debug("MaintenanceAddHandler: шаг {}, ввод: {}", step, message);
        if ("/cancel".equalsIgnoreCase(message)) {
            reset();
            return "❌ Внесение ТО отменено.";
        }

        switch (step) {
            case 0:
                try {
                    MaintenanceType[] types = MaintenanceType.values();
                    int number = Integer.parseInt(message);
                    if (number < 1 || number > types.length) {
                        return "⚠️ Введите номер от 1 до " + types.length + ":";
                    }
                    this.type = types[number - 1];
                    this.step++;
                    return "Шаг 2 из 4: Введите пробег на одометре (км).\n" +
                            "Отправьте «-», чтобы взять текущий (" + targetCar.getCurrentMileage() + " км):";
                } catch (NumberFormatException e) {
                    return "⚠️ Нужно отправить номер из списка. Попробуйте снова:";
                }

            case 1:
                if ("-".equals(message)) {
                    this.mileage = targetCar.getCurrentMileage();
                    this.step++;
                    return "Шаг 3 из 4: Введите стоимость в рублях (или «-», чтобы пропустить):";
                }
                try {
                    int inputMileage = Integer.parseInt(message);
                    if (inputMileage < targetCar.getCurrentMileage()) {
                        return "⚠️ Ошибка: пробег не может быть меньше текущего (" +
                                targetCar.getCurrentMileage() + " км). Попробуйте снова:";
                    }
                    this.mileage = inputMileage;
                    this.step++;
                    return "Шаг 3 из 4: Введите стоимость в рублях (или «-», чтобы пропустить):";
                } catch (NumberFormatException e) {
                    return "⚠️ Пробег должен быть целым числом. Попробуйте снова:";
                }

            case 2:
                if ("-".equals(message)) {
                    this.cost = 0;
                    this.step++;
                    return "Шаг 4 из 4: Добавьте заметку, например «Mobil 5W-30, сервис на Ленина» (или «-», чтобы пропустить):";
                }
                try {
                    double inputCost = Double.parseDouble(message.replace(',', '.'));
                    if (inputCost < 0) {
                        return "⚠️ Стоимость не может быть отрицательной. Попробуйте снова:";
                    }
                    this.cost = inputCost;
                    this.step++;
                    return "Шаг 4 из 4: Введите заметку:";
                } catch (NumberFormatException e) {
                    return "⚠️ Стоимость должна быть числом. Попробуйте снова:";
                }

            case 3:
                String note = "-".equals(message) ? null : message;
                try {
                    maintenanceService.add(
                            targetCar.getId(), this.type, LocalDate.now(),
                            this.mileage, this.cost, note);

                    if (this.mileage > targetCar.getCurrentMileage()) {
                        carService.updateMileage(targetCar.getId(), this.mileage);
                    }

                    MaintenanceDue due = maintenanceService.calcDue(
                            targetCar.getId(), this.type, this.mileage);

                    String savedTitle = this.type.getTitle();
                    int savedMileage = this.mileage;
                    double savedCost = this.cost;

                    log.info("ТО сохранено: машина {}, {} км, {} ₽, тип {}", targetCar.getId(), savedMileage, savedCost, savedTitle);

                    reset();

                    return String.format("✅ ТО сохранено!\n" +
                                    "• Работа: %s\n" +
                                    "• Пробег: %d км\n" +
                                    "• Стоимость: %.2f ₽%s\n",
                            savedTitle, savedMileage, savedCost, formatNext(due)) + "• Заметка: " + note;
                } catch (IllegalArgumentException e) {
                    log.error("ТО не сохранилось: тип {}, {} км — {}", type, mileage, e.getMessage(), e);
                    reset();
                    return "⚠️ Не удалось сохранить: " + e.getMessage();
                }

            default:
                log.warn("Сценарий ТО ушёл в неизвестный шаг {}", step);
                reset();
                return "⚠️ Неизвестный шаг. Сценарий сброшен.";
        }
    }


    private String typeMenu() {
        StringBuilder sb = new StringBuilder();
        MaintenanceType[] types = MaintenanceType.values();
        for (int i = 0; i < types.length; i++) {
            sb.append(i + 1).append(". ").append(types[i].getTitle()).append("\n");
        }
        return sb.toString();
    }

    private String formatNext(MaintenanceDue due) {
        if (due == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder("\n• Следующее ТО:");
        if (due.getDueMileage() != null) {
            sb.append(" при пробеге ").append(due.getDueMileage()).append(" км");
        }
        if (due.getDueDate() != null) {
            sb.append(due.getDueMileage() != null ? " или до " : " до ")
                    .append(due.getDueDate().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")));
        }
        return sb.toString();
    }
}

