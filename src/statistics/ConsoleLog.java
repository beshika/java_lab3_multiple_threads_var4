package statistics;

import entities.Dish;
import entities.EquipmentType;
import entities.Order;
// для консольной отладки, через enable = false в main можно выключить
public class ConsoleLog {
    private final boolean enabled;

    public ConsoleLog(boolean enabled) {
        this.enabled = enabled;
    }
    public void logOrderCreated(Order order) {
        if (enabled) {
            System.out.println("[Официант] Создан " + order);
        }
    }
    public void logOrderQueued(Order order, int queueSize) {
        if (enabled) {
            System.out.println("[Очередь] Добавлен " + order + ", сейчас в очереди: " + queueSize);
        }
    }
    public void logOrderPicked(String cookName, Order order, long waitTimeMs) {
        if (enabled) {
            System.out.println("[Повар " + cookName + "] Взял " + order + ", ждал в очереди: " + waitTimeMs + " мс");
        }
    }
    public void logEquipmentAcquired(String cookName, Order order, EquipmentType equipment, long waitTimeMs) {
        if (enabled) {
            System.out.println("[Оборудование] " + cookName + " получил '" + equipment.getTitle()
                    + "' для " + order + " (ждал: " + waitTimeMs + " мс)");
        }
    }
    public void logEquipmentReleased(String cookName, Order order, EquipmentType equipment) {
        if (enabled) {
            System.out.println("[Оборудование] " + cookName + " освободил '" + equipment.getTitle()
                    + "' после " + order);
        }
    }
    public void logDishFinished(String cookName, Order order, Dish dish, long cookingTimeMs) {
        if (enabled) {
            System.out.println("[Блюдо приготовлено] " + cookName + " приготовил '" + dish.getName()
                    + "' для " + order + " за " + cookingTimeMs + " мс");
        }
    }
    public void logOrderCompleted(String cookName, Order order) {
        if (enabled) {
            System.out.println("[Заказ выполнен] " + cookName + " завершил " + order);
        }
    }
    public void logInfo(String message) {
        if (enabled) {
            System.out.println("[ИНФ] " + message);
        }
    }
}