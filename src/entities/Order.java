package entities;

import java.util.ArrayList;

public class Order {
    private final int id; // номер заказа
    private final ArrayList<Dish> dishes; // состав заказа
    private final long createdAtMs; // время создания заказа (когда его официант положил в очередь)

    public Order(int id, ArrayList<Dish> dishes, long createdAtMs) {
        this.id = id;
        if (dishes == null) {
            this.dishes = new ArrayList<>();
        } else {
            this.dishes = new ArrayList<>(dishes);
        }
        this.createdAtMs = createdAtMs;
    }
    public ArrayList<Dish> getDishes() {
        return new ArrayList<>(dishes);
    }
    public long getCreatedAtMs() {
        return createdAtMs;
    }
    @Override
    public String toString() {
        return "Заказ №" + id + " (" + dishes.size() + " блюд)";
    }
}