package bot;

import handler.BotCommandHandler;
import model.Car;
import model.Maintenance;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.methods.commands.SetMyCommands;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.commands.BotCommand;
import org.telegram.telegrambots.meta.api.objects.commands.scope.BotCommandScopeDefault;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.List;

public class TelegramBot extends TelegramLongPollingBot {
    private final String botUsername;
    private final BotCommandHandler botHandler;

    public TelegramBot(String botToken, String botUsername, BotCommandHandler botHandler) {
        super(botToken);
        this.botUsername = botUsername;
        this.botHandler = botHandler;
        registerBotCommands();
    }

    private void registerBotCommands() {
        BotCommand command = new BotCommand("/start", "Главное меню");
        BotCommand command1 = new BotCommand("/help", "Помощь. Список Доступных команд");
        try {
            execute(new SetMyCommands(List.of(command, command1), new BotCommandScopeDefault(), null));
        } catch (TelegramApiException e) {
            System.err.println("⚠️ Не удалось настроить меню команд: " + e.getMessage());
        }
    }

    @Override
    public String getBotUsername() {
        return botUsername;
    }

    @Override
    public void onUpdateReceived(Update update) {
        long chatId;
        long userId;
        String userInput;
        Integer callbackMessageId = null;

        if (update.hasCallbackQuery()) {
            chatId = update.getCallbackQuery().getMessage().getChatId();
            userId = update.getCallbackQuery().getFrom().getId();
            userInput = update.getCallbackQuery().getData();
            callbackMessageId = update.getCallbackQuery().getMessage().getMessageId();
            answerCallBack(update.getCallbackQuery().getId());
        } else if (update.hasMessage() && update.getMessage().hasText()) {
            chatId = update.getMessage().getChatId();
            userId = update.getMessage().getFrom().getId();
            userInput = update.getMessage().getText();
        } else {
            return;
        }

        String responseText = botHandler.handleMessage(userId, userInput);

        sendResponse(chatId, userId, userInput.trim(), responseText, callbackMessageId);
    }

    private void sendResponse(long chatId, long userId, String command, String text, Integer editMessageId) {
        InlineKeyboardMarkup markup = resolveInlineKeyboard(userId, command);
        try {
            if (editMessageId != null) {
                EditMessageText edit = new EditMessageText();
                edit.setChatId(String.valueOf(chatId));
                edit.setMessageId(editMessageId);
                edit.setText(text);
                edit.setReplyMarkup(markup);
                execute(edit);
            } else {
                SendMessage message = new SendMessage(String.valueOf(chatId), text);
                message.setReplyMarkup(markup);
                execute(message);
            }
        } catch (TelegramApiException e) {
            System.err.println("❌ Ошибка отправки/обновления сообщения: " + e.getMessage());
        }
    }

    private InlineKeyboardMarkup resolveInlineKeyboard(long userId, String command) {
        String cmd = command.split("\\s+")[0].toLowerCase();
        if (botHandler.isConfirmDialogActive(userId)) {
            return KeyboardFactory.getConfirmKeyboard();
        }
        if (botHandler.isDialogActive(userId)) {
            return KeyboardFactory.getCancelKeyboard();
            }
        if (botHandler.getActiveCar(userId) == null) {
            return KeyboardFactory.getEmptyGarageKeyboard();
            }
        if ("/garage".equals(cmd) || "/deletecar".equals(cmd)) {
            List<Car> cars = botHandler.getUserCars(userId);
            return cars.isEmpty()
                    ? KeyboardFactory.getEmptyGarageKeyboard()
                    : KeyboardFactory.getGarageInlineKeyboard(cars, botHandler.getActiveCar(userId));
        }
        if ("/refuel_history".equals(cmd) || "/deleterefuel".equals(cmd) || "/clearhistory".equals(cmd)) {
            return KeyboardFactory.getHistoryInlineKeyboard(botHandler.getActiveCarRefuelings(userId));
        }
        if ("/service_history".equals(cmd) || ".deletemaintenance".equals(cmd)) {
            return KeyboardFactory.getMaintenanceHistoryInlineKeyboard(botHandler.getActiveCarMaintenances(userId));
        }
        return KeyboardFactory.getMainMenuKeyboard();
    }

    private void answerCallBack(String callBackId) {
        AnswerCallbackQuery answer = new AnswerCallbackQuery();
        answer.setCallbackQueryId(callBackId);
        try {
            execute(answer);
        } catch (TelegramApiException ignored) {
        }
    }
}