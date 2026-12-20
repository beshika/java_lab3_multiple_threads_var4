package ui;

import restaurant.Coordinator;
import restaurant.RestaurantParameters;
import statistics.ConsoleLog;
import statistics.StatisticsCollectorImpl;
import statistics.StatisticsReport;

public class Main {
    public static void main(String[] args) {
        InputHandler input = new InputHandler();

        RestaurantParameters parameters = input.readParameters();
        int time = input.readTime();

        StatisticsCollectorImpl stats = new StatisticsCollectorImpl();
        ConsoleLog logger = new ConsoleLog(true);
        ConsoleRestaurantObserver observer = new ConsoleRestaurantObserver();

        Coordinator coordinator = new Coordinator(parameters, logger, stats, observer);
        ConsoleStatusMonitor monitor = new ConsoleStatusMonitor(coordinator, parameters);
        Thread monitorThread = new Thread(monitor);

        System.out.println("\nЗапуск симуляции...");
        long start = System.currentTimeMillis();

        monitorThread.start();
        coordinator.runSimulation(time * 1000L, 80, 180);

        long totalTime = System.currentTimeMillis() - start;
        monitor.stop();
        monitorThread.interrupt();

        try {
            monitorThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        StatisticsReport.print(stats, parameters, totalTime);
    }
}
