package restaurant;

import entities.Dish;
import entities.Order;

public interface RestaurantObserver {
    void onSimulationStarted();

    void onOrderCreated(Order order);

    void onDishCompleted(Order order, Dish dish, String cookName);

    void onOrderCompleted(Order order, String cookName);

    void onSimulationFinished();
}
