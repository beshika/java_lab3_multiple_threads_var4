package restaurant;

import entities.Menu;
import entities.Order;
import entities.OrderGenerator;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import statistics.ConsoleLog;
import statistics.NoOpStatisticsCollector;
import statistics.StatisticsCollector;

public class Coordinator {
    private final RestaurantParameters parameters;
    private final BlockingQueue<Order> orderQueue;
    private final EquipmentManager equipmentManager;
    private final OrderGenerator orderGenerator;
    private final ConsoleLog logger;
    private final StatisticsCollector statisticsCollector;

    private final List<Waiter> waiters;
    private final List<Thread> waiterThreads;
    private final List<Cook> cooks;
    private final List<Thread> cookThreads;

    public Coordinator(RestaurantParameters parameters, ConsoleLog logger) {
        this.parameters = parameters;
        this.logger = logger;
        this.orderQueue = new ArrayBlockingQueue<>(parameters.getQueueCapacity());
        this.equipmentManager = new EquipmentManager(parameters);
        this.orderGenerator = new OrderGenerator(new Menu());
        this.statisticsCollector = new NoOpStatisticsCollector();
        this.waiters = new ArrayList<>();
        this.waiterThreads = new ArrayList<>();
        this.cooks = new ArrayList<>();
        this.cookThreads = new ArrayList<>();
    }

    public void runSimulation(long simulationDurationMs, int minWaiterDelayMs, int maxWaiterDelayMs) {
        logger.logInfo("Ресторан открывается");
        startCooks();
        startWaiters(minWaiterDelayMs, maxWaiterDelayMs);
        try {
            Thread.sleep(simulationDurationMs);
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.logInfo("Симуляция прервана досрочно");
        }
        logger.logInfo("Ресторан закрывается, прекращаем приём новых заказов");
        stopWaiters();
        notifyCooksOrdersClosed();
        waitForCooksToFinish();
        logger.logInfo("Все заказы выполнены, ресторан закрыт");
    }
    private void startWaiters(int minDelayMs, int maxDelayMs) {
        for (int i = 1; i <= parameters.getWaitersCount(); i++) {
            String name = "Официант-" + i;
            Waiter waiter = new Waiter(name, orderGenerator, orderQueue, logger, minDelayMs, maxDelayMs);
            Thread thread = new Thread(waiter, name);
            waiters.add(waiter);
            waiterThreads.add(thread);
            thread.start();
        }
    }
    private void startCooks() {
        for (int i = 1; i <= parameters.getCooksCount(); i++) {
            String name = "Повар-" + i;
            Cook cook = new Cook(name, orderQueue, equipmentManager, logger, statisticsCollector);
            Thread thread = new Thread(cook, name);
            cooks.add(cook);
            cookThreads.add(thread);
            thread.start();
        }
    }
    private void stopWaiters() {
        for (Waiter waiter : waiters) {
            waiter.stop();
        }
        for (Thread thread : waiterThreads) {
            thread.interrupt();
        }
        for (Thread thread : waiterThreads) {
            try {
                thread.join();
            }
            catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
    private void notifyCooksOrdersClosed() {
        for (Cook cook : cooks) {
            cook.notifyOrdersClosed();
        }
    }
    private void waitForCooksToFinish() {
        for (Thread thread : cookThreads) {
            try {
                thread.join();
            }
            catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}
