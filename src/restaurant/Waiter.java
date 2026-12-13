package restaurant;

import entities.Order;
import entities.OrderGenerator;
import java.util.Random;
import java.util.concurrent.BlockingQueue;
import statistics.ConsoleLog;

public class Waiter implements Runnable {
    private final String name;
    private final OrderGenerator orderGenerator;
    private final BlockingQueue<Order> orderQueue;
    private final ConsoleLog logger;
    private final int minDelayMs;
    private final int maxDelayMs;
    private final Random random;
    private volatile boolean running;

    public Waiter(String name, OrderGenerator orderGenerator,
            BlockingQueue<Order> orderQueue, ConsoleLog logger,
            int minDelayMs, int maxDelayMs)
    {
        this.name = name;
        this.orderGenerator = orderGenerator;
        this.orderQueue = orderQueue;
        this.logger = logger;
        this.minDelayMs = minDelayMs;
        this.maxDelayMs = maxDelayMs;
        this.random = new Random();
        this.running = true;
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
