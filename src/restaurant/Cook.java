package restaurant;

import entities.Dish;
import entities.EquipmentType;
import entities.Order;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;
import statistics.ConsoleLog;
import statistics.NoOpStatisticsCollector;
import statistics.StatisticsCollector;

public class Cook implements Runnable {
    private final String name; // имя повара
    private final BlockingQueue<Order> orderQueue; // общая очередь заказов
    private final EquipmentManager equipmentManager; // работа с оборудованием через семафоры
    private final ConsoleLog logger; // вывод текстовых логов в консоль
    // volatile, чтобы поток повара сразу увидел изменение флага из другого потока. Значение True - новых заказов не будет
    private volatile boolean ordersClosed;
    private volatile String currentActivity = "Свободен"; // текущее занятие повара для отображения состояния
    private final StatisticsCollector statisticsCollector; // сбор числовых метрик и статистики
    private final RestaurantObserver observer; // наблюдатель событий в ресторане (для гуишки)

    public Cook(String name, BlockingQueue<Order> orderQueue,
                EquipmentManager equipmentManager, ConsoleLog logger, StatisticsCollector statisticsCollector) {
        this(name, orderQueue, equipmentManager, logger, statisticsCollector, new NoOpRestaurantObserver());
    }

    public Cook(String name, BlockingQueue<Order> orderQueue,
                EquipmentManager equipmentManager, ConsoleLog logger,
                StatisticsCollector statisticsCollector, RestaurantObserver observer)
    {
        this.name = name;
        this.orderQueue = orderQueue;
        this.equipmentManager = equipmentManager;
        this.logger = logger;
        if (statisticsCollector == null) {this.statisticsCollector = new NoOpStatisticsCollector();}
        else {this.statisticsCollector = statisticsCollector;}
        if (observer == null) {this.observer = new NoOpRestaurantObserver();}
        else {this.observer = observer;}
        this.ordersClosed = false;
    }
    public void notifyOrdersClosed() {
        this.ordersClosed = true;
    }

    public String getCurrentActivity() {
        return currentActivity;
    }

    @Override
    public void run() {
        logger.logInfo(name + " вышел на смену");

        while (!Thread.currentThread().isInterrupted()) {
            try {
                // пытается взять заказ, если не взял - ждет 200мс
                Order order = orderQueue.poll(200, TimeUnit.MILLISECONDS);
                if (order == null) {
                    if (ordersClosed && orderQueue.isEmpty()) {
                        break;
                    }
                    continue;
                }
                long pickedAtMs = System.currentTimeMillis();
                order.setStarted(pickedAtMs);
                currentActivity = "Взял " + order;
                statisticsCollector.recordOrderStarted(order, name);

                long waitTimeMs = Math.max(0L, System.currentTimeMillis() - order.getCreatedAtMs());
                logger.logOrderPicked(name, order, waitTimeMs);
                for (Dish dish : order.getDishes()) { // для каждого блюда дожидается доступа к всему оборудованию
                    for (EquipmentType type : dish.getRequiredEquipment()) {
                        logger.logInfo(name + " запрашивает '" + type + "' для " + order);
                        long eqWaitMs = equipmentManager.acquire(type);
                        order.addEquipmentWaitTimeMs(eqWaitMs);
                        statisticsCollector.recordEquipmentWaitTime(name, order, eqWaitMs);
                        logger.logEquipmentAcquired(name, order, type, eqWaitMs);
                    }
                    try {
                        long cookingTimeMs = dish.getCookingTimeMs();
                        Thread.sleep(cookingTimeMs);
                        statisticsCollector.recordCookBusyTime(name, cookingTimeMs);
                        for (EquipmentType type : dish.getRequiredEquipment()) {
                            statisticsCollector.recordEquipmentBusyTime(
                                    type.getTitle(), cookingTimeMs);
                        }
                        logger.logDishFinished(name, order, dish, cookingTimeMs);
                        observer.onDishCompleted(order, dish, name);
                    }
                    finally {
                        for (EquipmentType type : dish.getRequiredEquipment()) {
                            equipmentManager.release(type); // после приготовления блюда - оборудование освобождается
                            logger.logEquipmentReleased(name, order, type);
                        }
                    }
                }
                order.setFinished(System.currentTimeMillis());
                statisticsCollector.recordOrderFinished(order, name);
                logger.logOrderCompleted(name, order);
                observer.onOrderCompleted(order, name);
                currentActivity = "Свободен";
            }
            catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        currentActivity = "Закончил смену";
        logger.logInfo(name + " закончил смену");
    }
}