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
        }
    }
    public String getName() {
        return name;
    }
    public long getCookingTimeMs() {
        return cookingTimeMs;
    }
    public ArrayList<EquipmentType> getRequiredEquipment() {
        return new ArrayList<>(requiredEquipment);
    }
}