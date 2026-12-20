package ui;

import entities.Dish;
import entities.Order;
import restaurant.RestaurantObserver;

public class ConsoleRestaurantObserver implements RestaurantObserver {

    @Override
    public void onSimulationStarted() {
        System.out.println("\nРесторан открыт.");
    }

    @Override
    public void onOrderCreated(Order order) {
        System.out.println("[Очередь] Принят " + order);
    }

    @Override
    public void onDishCompleted(Order order, Dish dish, String cookName) {
        System.out.println("[" + cookName + "] Приготовлено блюдо: "
                + dish.getName() + " для " + order);
    }

    @Override
    public void onOrderCompleted(Order order, String cookName) {
        System.out.println("[" + cookName + "] Выполнен " + order);
    }

    @Override
    public void onSimulationFinished() {
        System.out.println("\nРесторан закрыт. Все принятые заказы выполнены.");
    }
}
