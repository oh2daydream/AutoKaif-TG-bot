package handler;

public interface DialogHandler {
    String handle(String input);
    boolean isActive();
    void reset();
}
