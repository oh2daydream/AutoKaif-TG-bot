package bot;

import model.Car;
import model.DueStatus;
import model.Maintenance;
import model.MaintenanceDue;
import model.MaintenanceReminder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import repository.MaintenanceReminderRepository;
import service.CarService;
import service.MaintenanceService;

import java.time.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class MaintenanceReminderJob {
    private static final Logger log = LoggerFactory.getLogger(MaintenanceReminderJob.class);

    private static final ZoneId ZONE = ZoneId.of("Asia/Yekaterinburg"); //часовой пояс
    private static final LocalTime SEND_TIME = LocalTime.of(10, 0); //ежедненая проверка в 10 часов утра по Екатеринбурждскому времени
    private static final int OVERDUE_REPEAT_DAYS = 7; //как часто повторять напоминие о просроченном ТО
    private static final int AFTER_UPDATE_DELAY_SEC = 3; //пауза после обновления пробега

    private record Pending(MaintenanceDue due, UUID maintenanceId, MaintenanceReminder existing) {}//создаем так называемую "коробочку с

    private final TelegramBot bot;
    private final CarService carService;
    private final MaintenanceService maintenanceService;
    private final MaintenanceReminderRepository reminderRepository;
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(); //поток(исполнитель) который вызывает код после каждого обновления пробега или каждые сутки

    public MaintenanceReminderJob(TelegramBot bot, CarService carService,
                                  MaintenanceService maintenanceService,
                                  MaintenanceReminderRepository reminderRepository) {
        this.bot = bot;
        this.carService = carService;
        this.maintenanceService = maintenanceService;
        this.reminderRepository = reminderRepository;
    }

    public void start() {
        ZonedDateTime now = ZonedDateTime.now(ZONE);
        ZonedDateTime next = now.with(SEND_TIME);
        if (!next.isAfter(now)) {
            next = next.plusDays(1);
        }
        long delaySeconds = Duration.between(now, next).toSeconds();
        log.info("Планировщик напоминаний: следующий запуск {}, дальше каждые 24 часа", next);
        scheduler.scheduleAtFixedRate(this::runOnce, delaySeconds, TimeUnit.DAYS.toSeconds(1), TimeUnit.SECONDS);
    }

    public void stop() {
        log.info("Останавливаю планировщик напоминаний");
        scheduler.shutdown();
    }

    public void onMileageUpdated(Car car) {
        log.debug("Машина {} обновила пробег — проверю ТО через {} с", car.getId(), AFTER_UPDATE_DELAY_SEC);
        scheduler.schedule(() -> checkCar(car), AFTER_UPDATE_DELAY_SEC, TimeUnit.SECONDS);
    }


    public void runOnce() {
        try {
            for (Car car : carService.getAllCars()) {
                checkCar(car);
            }
            log.info("Суточная проверка ТО закончена");
        } catch (Exception e) {
            log.error("Сбой суточной проверки ТО", e);
        }
    }


    private void checkCar(Car car) {
        LocalDate today = LocalDate.now(ZONE);
        log.debug("Проверяю ТО по машине {} ({} км)", car.getId(), car.getCurrentMileage());
        List<Pending> pending = new ArrayList<>();

        for (MaintenanceDue due : maintenanceService.getUpcoming(car.getId(), car.getCurrentMileage())) { //проходит по всем типам ТО которые скоро будут с айди машины и пробегом
            if (due.getStatus() == DueStatus.OK) { //если статус OK, то пропускаем
                continue;
            }
            Maintenance last = maintenanceService.getLastByType(car.getId(), due.getType()); //берем записать ТО этого типа
            MaintenanceReminder existing = reminderRepository.find(car.getId(), due.getType(), last.getId()); //что уже отправляли, есть ли БД уже это напомниниае
            if (shouldNotify(existing, due.getStatus(), today)) { //сравниевает состояние с прошлое состоячние с текущим статусо
                pending.add(new Pending(due, last.getId(), existing)); //и доабвлем это в список на отправку
            }
        }
        if (pending.isEmpty()) {
            return;
        } //если ничего не надо отправлять оставлянем так

        try {
            bot.sendText(car.getUserId(), buildText(car, pending));
            log.info("Напоминание о ТО ушло пользователю {}: машина {} ({} км), позиций {}", car.getUserId(), car.getId(), car.getCurrentMileage(), pending.size());
        } catch (TelegramApiException e) {
            log.error("Напоминание для пользователя {} не ушло: {}", car.getUserId(), e.getMessage(), e);
            return;
        }


        for (Pending p : pending) { //если отправилась сообщение – то добавляем в бд
            MaintenanceReminder reminder = p.existing(); //берем напоминание
            if (reminder == null) { //если оно нулевое, то ест его нет в бд – то создаем
                reminder = new MaintenanceReminder(car.getId(), p.due().getType(),
                        p.maintenanceId(), p.due().getStatus(), today);
            } else {//если оно уже есть – то мы меняем статус
                reminder.markSent(p.due().getStatus(), today);
            }
            reminderRepository.save(reminder); //сохраняем в бд
        }
    }

    private boolean shouldNotify(MaintenanceReminder existing, DueStatus status, LocalDate today) {
        if (existing == null) { //если его нет в бд, то должны увдеомить пользвателя
            return true;
        }
        if (status == DueStatus.OVERDUE && existing.getStatus() == DueStatus.SOON) {//если статус по актуальным данным(дата и пробег) OverDue и в бд написано, что SOON – то мы должны уведоить польвзаоетля
            return true;
        }
        if (status == DueStatus.OVERDUE) { //если просрочено уже – то напинаем 7 дней после дедлайна
            return !existing.getSentDate().plusDays(OVERDUE_REPEAT_DAYS).isAfter(today);
        }
        return false;
    }

    private String buildText(Car car, List<Pending> pending) {
        StringBuilder sb = new StringBuilder("🔔 Напоминание о ТО: ")
                .append(car.getBrand()).append(" ").append(car.getModel())
                .append(" (").append(car.getCurrentMileage()).append(" км)\n");
        for (Pending p : pending) {
            sb.append(p.due()).append("\n");     // MaintenanceDue.toString(): иконка, название, остаток, срок
        }
        sb.append("\nОтметить выполненное: /to_add");
        return sb.toString();
    }
}