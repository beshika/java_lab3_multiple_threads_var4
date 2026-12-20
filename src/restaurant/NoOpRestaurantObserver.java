package restaurant;

import entities.Dish;
import entities.Order;

public class NoOpRestaurantObserver implements RestaurantObserver{
    @Override
    public void onSimulationStarted() {
    }

    @Override
    public void onOrderCreated(Order order) {
    }

    @Override
    public void onDishCompleted(Order order, Dish dish, String cookName) {
    }

    @Override
    public void onOrderCompleted(Order order, String cookName) {
    }

    @Override
    public void onSimulationFinished() {
    }
}