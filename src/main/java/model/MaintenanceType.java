package model;

public enum MaintenanceType {

    OIL          ("🛢 Замена масла",      10_000, 12),
    AIR_FILTER   ("🌬 Воздушный фильтр",  15_000, 12),
    CABIN_FILTER ("🪟 Салонный фильтр",   15_000, 12),
    FUEL_FILTER  ("⛽ Топливный фильтр",  30_000, 24),
    BRAKE_PADS   ("🛑 Тормозные колодки", 30_000, null),
    TIMING_BELT  ("⚙️ Ремень/цепь ГРМ",   60_000, 60),
    COOLANT      ("💧 Антифриз",          60_000, 36),
    BRAKE_FLUID  ("🔴 Тормозная жидкость", null,  24),
    TIRES        ("🛞 Шины / сезонная смена", null, 6),
    BATTERY      ("🔋 Аккумулятор",       null,   48),
    INSPECTION   ("🔧 Плановый осмотр",   15_000, 12),
    OTHER        ("📝 Другое",            null,   null);

    private final String title;
    private final Integer defaultIntervalKm;
    private final Integer defaultIntervalMonths;

    MaintenanceType(String title, Integer km, Integer months) {
        this.title = title;
        this.defaultIntervalKm = km;
        this.defaultIntervalMonths = months;
    }

    public String getTitle() { return title; }
    public Integer getDefaultIntervalKm() { return defaultIntervalKm; }
    public Integer getDefaultIntervalMonths() { return defaultIntervalMonths; }

    public boolean isTrackable() {
        return defaultIntervalKm != null || defaultIntervalMonths != null;
    }
}
