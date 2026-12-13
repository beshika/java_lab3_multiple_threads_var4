package ui;

import restaurant.Coordinator;
import restaurant.RestaurantParameters;
import statistics.ConsoleLog;

public class Main {
    public static void main(String[] args) {
        RestaurantParameters parameters = new RestaurantParameters();
        ConsoleLog logger = new ConsoleLog(true);

        Coordinator coordinator = new Coordinator(parameters, logger);
        coordinator.runSimulation(800L, 80, 180);
    }
}
