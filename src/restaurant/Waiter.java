package restaurant;

import entities.Order;
import entities.OrderGenerator;
import java.util.Random;
import java.util.concurrent.BlockingQueue;
import statistics.ConsoleLog;

public class Waiter implements Runnable {
    private final String name; // имя официанта
    private final OrderGenerator orderGenerator; // генератор новых заказов
    private final BlockingQueue<Order> orderQueue; // общая очередь заказов ограниченной вместимости
    private final ConsoleLog logger; // вывод текстовых логов в консоль
    private final int minDelayMs; // минимальная пауза между созданием заказов, мс
    private final int maxDelayMs; // максимальная пауза между созданием заказов, мс
    private final Random random; // генератор случайных пауз
    private volatile boolean running; // флаг работы смены (volatile для мгновенной видимости между потоками)
    private final RestaurantObserver observer; // наблюдатель событий в ресторане

    public Waiter(String name, OrderGenerator orderGenerator,
                  BlockingQueue<Order> orderQueue, ConsoleLog logger,
                  int minDelayMs, int maxDelayMs) {
        this(name, orderGenerator, orderQueue, logger, minDelayMs, maxDelayMs, new NoOpRestaurantObserver());}

    public Waiter(String name, OrderGenerator orderGenerator,
                  BlockingQueue<Order> orderQueue, ConsoleLog logger,
                  int minDelayMs, int maxDelayMs, RestaurantObserver observer) {
        this.name = name;
        this.orderGenerator = orderGenerator;
        this.orderQueue = orderQueue;
        this.logger = logger;
        this.minDelayMs = minDelayMs;
        this.maxDelayMs = maxDelayMs;
        this.random = new Random();
        this.running = true;
        if (observer == null) {this.observer = new NoOpRestaurantObserver();}
        else {this.observer = observer;}
    }
    public void stop() {
        this.running = false;
    }
    @Override
    public void run() {
        logger.logInfo(name + " вышел на смену");
        while (running && !Thread.currentThread().isInterrupted()) {
            try {
                // случайная пауза в создании заказов
                int delay = minDelayMs + random.nextInt(maxDelayMs - minDelayMs + 1);
                Thread.sleep(delay);
                Order order = orderGenerator.generateOrder();
                logger.logOrderCreated(order);
                long putStartMs = System.currentTimeMillis();
                if (orderQueue.remainingCapacity() == 0) {
                    logger.logInfo(name + " ждёт свободного места в очереди для " + order
                            + " (очередь полна: " + orderQueue.size() + ")");
                }
                orderQueue.put(order);
                observer.onOrderCreated(order);
                long waitedMs = System.currentTimeMillis() - putStartMs;
                if (waitedMs > 5) {
                    logger.logInfo(name + " дождался места и положил " + order
                            + " (ждал " + waitedMs + " мс, в очереди: " + orderQueue.size() + ")");
                }
                else {
                    logger.logOrderQueued(order, orderQueue.size());
                }
            }
            catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        logger.logInfo(name + " закончил смену");
    }
}
