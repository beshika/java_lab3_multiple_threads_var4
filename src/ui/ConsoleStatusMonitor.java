package ui;

import entities.EquipmentType;
import restaurant.Coordinator;
import restaurant.RestaurantParameters;

public class ConsoleStatusMonitor implements Runnable {
    private final Coordinator coordinator;
    private final RestaurantParameters parameters;
    private volatile boolean running = true;

    public ConsoleStatusMonitor(Coordinator coordinator, RestaurantParameters parameters) {
        this.coordinator = coordinator;
        this.parameters = parameters;
    }

    public void stop() {
        running = false;
    }

    @Override
    public void run() {
        while (running) {
            showStatus();

            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    private void showStatus() {
        System.out.println("\n--- Состояние ресторана ---");
        System.out.println("Заказов в очереди: " + coordinator.getQueueSize());

        int i = 1;
        for (String state : coordinator.getCookActivities()) {
            System.out.println("Повар-" + i + ": " + state);
            i++;
        }

        System.out.println("Оборудование:");
        for (EquipmentType type : EquipmentType.values()) {
            System.out.println(type.getTitle() + ": "
                    + coordinator.getEquipmentBusyCount(type) + "/"
                    + parameters.getEquipmentCount(type));
        }
    }
}
