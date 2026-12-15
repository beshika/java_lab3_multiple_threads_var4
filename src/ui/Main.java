package ui;

import restaurant.Coordinator;
import restaurant.RestaurantParameters;
import statistics.ConsoleLog;
import statistics.NoOpStatisticsCollector;
import statistics.StatisticsCollector;
import restaurant.RestaurantObserver;
import restaurant.NoOpRestaurantObserver;

public class Main {
    public static void main(String[] args) {
        RestaurantParameters parameters = new RestaurantParameters();
        ConsoleLog logger = new ConsoleLog(true);
        StatisticsCollector mockStatCollector = new NoOpStatisticsCollector();
        RestaurantObserver mockObserver = new NoOpRestaurantObserver();

        Coordinator coordinator = new Coordinator(parameters, logger, mockStatCollector, mockObserver);
        coordinator.runSimulation(300L, 80, 180);
    }
}
