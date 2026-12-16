package bot;

import handler.BotCommandHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;
import repository.MaintenanceReminderRepository;
import service.CarService;
import service.MaintenanceService;

public class TelegramBotRunner implements Bot {
    private static final Logger log = LoggerFactory.getLogger(TelegramBotRunner.class);

    private final BotCommandHandler botHandler;
    private final CarService carService;
    private final MaintenanceService maintenanceService;
    private final MaintenanceReminderRepository reminderRepository;
    public TelegramBotRunner(BotCommandHandler botHandler, CarService carService,
                             MaintenanceService maintenanceService,
                             MaintenanceReminderRepository reminderRepository) {
        this.botHandler = botHandler;
        this.carService = carService;
        this.maintenanceService = maintenanceService;
        this.reminderRepository = reminderRepository;
    }

    @Override
    public void run() {
        String botToken = System.getenv("BOT_TOKEN");
        String botUsername = System.getenv("BOT_USERNAME");

        if (botToken == null || botToken.isBlank()) {
            log.error("BOT_TOKEN не задан — бота не запустить");
            return;
        }
        try {
            TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
            TelegramBot bot = new TelegramBot(botToken, botUsername, botHandler);
            log.info("Регистрирую бота @{} в Telegram", botUsername);
            botsApi.registerBot(bot);

            MaintenanceReminderJob reminderJob =
                    new MaintenanceReminderJob(bot, carService, maintenanceService, reminderRepository);
            carService.setMileageListener(reminderJob::onMileageUpdated);
            reminderJob.start();
            Runtime.getRuntime().addShutdownHook(new Thread(reminderJob::stop));

            log.info("Бот @{} на связи, напоминания о ТО — раз в сутки в 10:00 по Екатеринбургу", botUsername);
        } catch (TelegramApiException e) {
            log.error("Telegram не принял бота: {}", e.getMessage(), e);
        }
    }
}
