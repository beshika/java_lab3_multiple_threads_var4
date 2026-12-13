package restaurant;

import entities.EquipmentType;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Semaphore;

public class EquipmentManager {
    private final Map<EquipmentType, Semaphore> semaphores;

    public EquipmentManager(RestaurantParameters parameters) {
        this.semaphores = new HashMap<>();
        for (EquipmentType type : EquipmentType.values()) {
            int count = parameters.getEquipmentCount(type);
            semaphores.put(type, new Semaphore(count, true));
        }
    }
    public long acquire(EquipmentType type) throws InterruptedException {
        Semaphore semaphore = semaphores.get(type); // берем семафор для нужного типа оборудования type
        long waitStartMs = System.currentTimeMillis();
        semaphore.acquire();
        return System.currentTimeMillis() - waitStartMs;
    }
    public void release(EquipmentType type) {
        Semaphore semaphore = semaphores.get(type);
        semaphore.release();
    }
}
