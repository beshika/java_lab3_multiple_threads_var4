package entities;

import java.util.ArrayList;

public class Dish {
    private final String name; // название блюда
    private final long cookingTimeMs; // время приготовления в миллисекундах
    private final ArrayList<EquipmentType> requiredEquipment; // список оборудования, нужного для приготовления

    public Dish(String name, long cookingTimeMs, ArrayList<EquipmentType> requiredEquipment) {
        this.name = name;
        this.cookingTimeMs = cookingTimeMs;
        if (requiredEquipment == null) {
            this.requiredEquipment = new ArrayList<>();
        } else {
            this.requiredEquipment = new ArrayList<>(requiredEquipment);
            // сортировка несколько избыточна, т.к меню пользователь не задает,
            // но с ней у deadlock-а нет возможности случиться
            for (int i = 0; i < this.requiredEquipment.size(); i++) {
                for (int j = i + 1; j < this.requiredEquipment.size(); j++) {
                    if (this.requiredEquipment.get(i).ordinal() > this.requiredEquipment.get(j).ordinal()) {
                        EquipmentType tmp = this.requiredEquipment.get(i);
                        this.requiredEquipment.set(i, this.requiredEquipment.get(j));
                        this.requiredEquipment.set(j, tmp);
                    }
                }
            }
        }
    }
    public String getName() {
        return name;
    }
    public long getCookingTimeMs() {
        return cookingTimeMs;
    }
    public ArrayList<EquipmentType> getRequiredEquipment() {
        return requiredEquipment;
    }
}