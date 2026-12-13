package entities;

public enum EquipmentType {
    STOVE("Плита"),
    FRYER("Фритюр"),
    MIXER("Миксер"),
    CUTTING_BOARD("Разделочная доска"),
    POT("Кастрюля");
    private final String title;
    EquipmentType(String title) {
        this.title = title;
    }
    public String getTitle() {
        return title;
    }
}
