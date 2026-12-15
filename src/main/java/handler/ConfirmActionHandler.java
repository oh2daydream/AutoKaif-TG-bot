package handler;

import java.util.Locale;

public class ConfirmActionHandler implements DialogHandler{
    private final String promptText;
    private final Runnable onConfirm;
    private final String successMessage;
    private boolean active = true;

    public ConfirmActionHandler(String promptText, Runnable onConfirm, String successMessage) {
        this.promptText = promptText;
        this.onConfirm = onConfirm;
        this.successMessage = successMessage;
    }

    public String start() {
        return "⚠️ " + promptText + "\n\nВы уверены? Подтвердите действие:";
    }

    @Override
    public String handle(String input) {
        String msg = input.trim().toLowerCase();
        if ("/confirm_yes".equals(msg) || "да".equals(msg)) {
            onConfirm.run();
            reset();
            return successMessage;
        }
        if ("/confirm_no".equals(msg) || "/cancel".equals(msg) || "нет".equals(msg)) {
            reset();
            return "❌ Удаление отменено.";
        }
        return "⚠️ Нажмите «✅ Да, удалить» или «❌ Отмена».";
    }

    @Override
    public boolean isActive() {
        return active;
    }

    @Override
    public void reset() {
        this.active = false;
    }
}
