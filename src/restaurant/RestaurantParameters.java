package restaurant;

import entities.EquipmentType;
import java.util.HashMap;

public class RestaurantParameters {
    private final int waitersCount;
    private final int cooksCount;
    private final int queueCapacity;
    private final HashMap<EquipmentType, Integer> equipmentCounts;

    public RestaurantParameters() {
        this.waitersCount = 3;
        this.cooksCount = 1;
        this.queueCapacity = 6;
        this.equipmentCounts = createDefaultEquipment();
    }
    public RestaurantParameters(
            int waitersCount,
            int cooksCount,
            int queueCapacity,
            HashMap<EquipmentType, Integer> equipmentCounts)
    {
        this.waitersCount = waitersCount;
        this.cooksCount = cooksCount;
        this.queueCapacity = queueCapacity;
        if (equipmentCounts == null) {
            this.equipmentCounts = createDefaultEquipment();
        }
        else {
            this.equipmentCounts = new HashMap<>(equipmentCounts);
        }
    }
    private HashMap<EquipmentType, Integer> createDefaultEquipment() {
        HashMap<EquipmentType, Integer> counts = new HashMap<>();
        counts.put(EquipmentType.STOVE, 2);
        counts.put(EquipmentType.FRYER, 1);
        counts.put(EquipmentType.MIXER, 2);
        counts.put(EquipmentType.CUTTING_BOARD, 3);
        counts.put(EquipmentType.POT, 2);
        return counts;
    }
    public int getWaitersCount() {
        return waitersCount;
    }
    public int getCooksCount() {
        return cooksCount;
    }
    public int getQueueCapacity() {
        return queueCapacity;
    }
    public int getEquipmentCount(EquipmentType type) {
        Integer count = equipmentCounts.get(type);
        if (count == null) {
            return 0;
        }
        return count;
    }
}
