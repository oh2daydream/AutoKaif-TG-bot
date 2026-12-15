package bot;

import model.Car;
import model.Refueling;
import model.Maintenance;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardRemove;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;

import java.util.ArrayList;
import java.util.List;

public class KeyboardFactory {
    public static InlineKeyboardMarkup getGarageInlineKeyboard(List<Car> cars, Car activeCar) {
        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();
        InlineKeyboardButton buttonAddCar = new InlineKeyboardButton("➕ Добавить машину");
        buttonAddCar.setCallbackData("/addcar");
        rows.add(List.of(buttonAddCar));

        for (int i = 0; i < cars.size(); i++) {
            Car car = cars.get(i);
            boolean isCurrent = activeCar != null && activeCar.getId().equals(car.getId());
            String prefix = isCurrent ? "⭐️ " : "🚗 ";

            InlineKeyboardButton selectBtn = new InlineKeyboardButton(prefix + (i + 1) + ". " + car.getBrand() + " " + car.getModel());
            selectBtn.setCallbackData("/select " + (i + 1));

            InlineKeyboardButton deleteBtn = new InlineKeyboardButton("🗑");
            deleteBtn.setCallbackData("/deletecar " + (i + 1));

            rows.add(List.of(selectBtn, deleteBtn));
        }
        rows.add(createMenuRow());
        markup.setKeyboard(rows);
        return markup;
    }

    public static InlineKeyboardMarkup getHistoryInlineKeyboard(List<Refueling> records) {
        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();
        for (int i = 0; i < records.size(); i++) {
            InlineKeyboardButton delBtn = new InlineKeyboardButton("🗑 Удалить чек №" + (i + 1));
            delBtn.setCallbackData("/deleterefuel " + (i + 1));
            rows.add(List.of(delBtn));
        }
        if (!records.isEmpty()) {
            InlineKeyboardButton delHistoryBtn = new InlineKeyboardButton("🗑 Удалить всю историю заправок");
            delHistoryBtn.setCallbackData("/clearhistory");
            rows.add(List.of(delHistoryBtn));
        }
        rows.add(createMenuRow());
        markup.setKeyboard(rows);
        return markup;
    }

    public static InlineKeyboardMarkup getEmptyGarageKeyboard() {
        InlineKeyboardButton addBtn = new InlineKeyboardButton("➕ Добавить автомобиль");
        addBtn.setCallbackData("/addcar");
        InlineKeyboardButton helpBtn = new InlineKeyboardButton("ℹ️ Помощь");
        helpBtn.setCallbackData("/help");
        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        markup.setKeyboard(List.of(List.of(addBtn), List.of(helpBtn)));
        return markup;
    }


    public static ReplyKeyboardMarkup getStartMenuKeyboard() {
        ReplyKeyboardMarkup keyboardMarkup = new ReplyKeyboardMarkup();
        keyboardMarkup.setResizeKeyboard(true);
        keyboardMarkup.setOneTimeKeyboard(false);

        List<KeyboardRow> keyboard = new ArrayList<>();

        KeyboardRow row = new KeyboardRow();
        row.add(new KeyboardButton("/addcar"));
        row.add(new KeyboardButton("/help"));
        keyboard.add(row);

        keyboardMarkup.setKeyboard(keyboard);
        return keyboardMarkup;
    }

    public static InlineKeyboardMarkup getMainMenuKeyboard() {
        InlineKeyboardMarkup keyboardMarkup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> keyboard = new ArrayList<>();

        List<InlineKeyboardButton> row1 = new ArrayList<>();
        InlineKeyboardButton refuelBtn = new InlineKeyboardButton();
        refuelBtn.setText("⛽ Добавить заправку");
        refuelBtn.setCallbackData("/refuel");
        row1.add(refuelBtn);

        List<InlineKeyboardButton> row2 = new ArrayList<>();
        InlineKeyboardButton carBtn = new InlineKeyboardButton();
        carBtn.setText("Машина");
        carBtn.setCallbackData("/car");
        row2.add(carBtn);

        List<InlineKeyboardButton> row3 = new ArrayList<>();
        InlineKeyboardButton garageBtn = new InlineKeyboardButton();
        garageBtn.setText("Гараж");
        garageBtn.setCallbackData("/garage");
        row3.add(garageBtn);

        List<InlineKeyboardButton> row4 = new ArrayList<>();
        InlineKeyboardButton statsBtn = new InlineKeyboardButton();
        statsBtn.setText("Статистика заправок");
        statsBtn.setCallbackData("/stats");

        InlineKeyboardButton refuelHistoryBtn = new InlineKeyboardButton();
        refuelHistoryBtn.setText("История заправок");
        refuelHistoryBtn.setCallbackData("/refuel_history");

        row4.add(statsBtn);
        row4.add(refuelHistoryBtn);

        InlineKeyboardButton serviceAddBtn = new InlineKeyboardButton("🔧 Записать ТО");
        serviceAddBtn.setCallbackData("/to_add");

        InlineKeyboardButton serviceNextBtn = new InlineKeyboardButton("⏳ Ближайшее ТО");
        serviceNextBtn.setCallbackData("/to_next");

        InlineKeyboardButton serviceHistoryBtn = new InlineKeyboardButton("📋 Журнал ТО");
        serviceHistoryBtn.setCallbackData("/service_history");

        keyboard.add(row1);
        keyboard.add(row2);
        keyboard.add(row3);
        keyboard.add(row4);
        keyboard.add(List.of(serviceAddBtn, serviceNextBtn));
        keyboard.add(List.of(serviceHistoryBtn));

        keyboardMarkup.setKeyboard(keyboard);
        return keyboardMarkup;
    }

    public static InlineKeyboardMarkup getMaintenanceHistoryInlineKeyboard(List<Maintenance> records) {
        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();
        for (int i = 0; i < records.size(); i++) {
            InlineKeyboardButton delBtn = new InlineKeyboardButton("🗑 Удалить ТО №" + (i + 1));
            delBtn.setCallbackData("/deletemaintenance " + (i + 1));
            rows.add(List.of(delBtn));
        }
        rows.add(createMenuRow());
        markup.setKeyboard(rows);
        return markup;
    }

    public static InlineKeyboardMarkup getCancelKeyboard() {
        InlineKeyboardButton cancelBtn = new InlineKeyboardButton("❌ Отмена");
        cancelBtn.setCallbackData("/cancel");
        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        markup.setKeyboard(List.of(List.of(cancelBtn)));
        return markup;
    }

    public static ReplyKeyboardRemove removeKeyboard() {
        ReplyKeyboardRemove removeMarkup = new ReplyKeyboardRemove();
        removeMarkup.setRemoveKeyboard(true);
        return removeMarkup;
    }

    private static List<InlineKeyboardButton> createMenuRow() {
        InlineKeyboardButton menuBtn = new InlineKeyboardButton("🏠 В меню");
        menuBtn.setCallbackData("/start");
        return List.of(menuBtn);
    }

    public static InlineKeyboardMarkup getConfirmKeyboard() {
        InlineKeyboardButton yesBtn = new InlineKeyboardButton("✅ Да, удалить");
        yesBtn.setCallbackData("/confirm_yes");
        InlineKeyboardButton noBtn = new InlineKeyboardButton("❌ Отмена");
        noBtn.setCallbackData("/confirm_no");
        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        markup.setKeyboard(List.of(List.of(yesBtn, noBtn)));
        return markup;
    }
}
