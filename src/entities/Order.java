package entities;

import java.util.ArrayList;

public class Order {
    private final int id; // номер заказа
    private final ArrayList<Dish> dishes; // состав заказа
    private final long createdAtMs; // время генерации заказа
    private Long startedAtMs; // время, когда повар взял заказ в работу
    private Long finishedAtMs; // время, когда заказ полностью приготовлен
    private long equipmentWaitTimeMs; // суммарное время ожидания оборудования для одного заказа

    public Order(int id, ArrayList<Dish> dishes, long createdAtMs) {
        this.id = id;
        if (dishes == null) {
            this.dishes = new ArrayList<>();
        } else {
            this.dishes = new ArrayList<>(dishes);
        }
        this.createdAtMs = createdAtMs;
    }
    public ArrayList<Dish> getDishes() {return dishes;}
    public long getCreatedAtMs() {return createdAtMs;}
    public Long getStartedAtMs() {
        return startedAtMs;
    }
    public void setStarted(long startedAtMs) {
        if (this.startedAtMs == null) {
            this.startedAtMs = startedAtMs;
        }
    }
    public Long getFinishedAtMs() {return finishedAtMs;}
    public void setFinished(long finishedAtMs) {this.finishedAtMs = finishedAtMs;}
    public long getEquipmentWaitTimeMs() {return equipmentWaitTimeMs;}
    public void addEquipmentWaitTimeMs(long waitMs) {
        if (waitMs > 0L) {
            this.equipmentWaitTimeMs += waitMs;
        }
    }
    @Override
    public String toString() {
        return "Заказ №" + id + " (" + dishes.size() + " блюд)";
    }
}