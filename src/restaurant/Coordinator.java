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
    private final RestaurantParameters parameters; // конфигурация ресторана (кол-во поваров/официантов, ёмкость очереди, оборудование)
    private final BlockingQueue<Order> orderQueue; // общая потокобезопасная очередь заказов ограниченной вместимости
    private final EquipmentManager equipmentManager; // управление кухонным оборудованием через семафоры
    private final OrderGenerator orderGenerator; // генератор случайных заказов с потокобезопасной нумерацией
    private final ConsoleLog logger; // вывод текстовых логов в консоль
    private final StatisticsCollector statisticsCollector; // сборщик числовых метрик (ожидание, загрузка поваров, выполнение)
    private final RestaurantObserver observer; // наблюдатель событий ресторана (для гуишки)

    private final List<Waiter> waiters; // активные официанты на текущий прогон (исполняются внутри отдельных потоков)
    private final List<Thread> waiterThreads; // потоки официантов (создаются заново при каждом запуске)
    private final List<Cook> cooks; // активные повара на текущий прогон (аналогично, исполняются внутри отдельных потоков)
    private final List<Thread> cookThreads; // потоки поваров (создаются заново при каждом запуске)

    public Coordinator(RestaurantParameters parameters, ConsoleLog logger,
                       StatisticsCollector statisticsCollector, RestaurantObserver observer) {
        this.parameters = parameters;
        this.logger = logger;
        if (statisticsCollector == null) {this.statisticsCollector = new NoOpStatisticsCollector();}
        else {this.statisticsCollector = statisticsCollector;}
        if (observer == null) {this.observer = new NoOpRestaurantObserver();}
        else {this.observer = observer;}
        this.orderQueue = new ArrayBlockingQueue<>(parameters.getQueueCapacity());
        this.equipmentManager = new EquipmentManager(parameters);
        this.orderGenerator = new OrderGenerator(new Menu());

        this.waiters = new ArrayList<>();
        this.waiterThreads = new ArrayList<>();
        this.cooks = new ArrayList<>();
        this.cookThreads = new ArrayList<>();
    }
    public int getQueueSize() {
        return orderQueue.size();
    }

    public List<Thread.State> getCookThreadStates() {
        List<Thread.State> states = new ArrayList<>();
        for (Thread thread : cookThreads) {
            states.add(thread.getState());
        }
        return states;
    }

    public List<String> getCookActivities() {
        List<String> states = new ArrayList<>();
        for (Cook cook : cooks) {
            states.add(cook.getCurrentActivity());
        }
        return states;
    }

    public int getEquipmentBusyCount(entities.EquipmentType type) {
        return equipmentManager.getBusyCount(type);
    }

    public void runSimulation(long simulationDurationMs, int minWaiterDelayMs, int maxWaiterDelayMs) {
        resetRunState();
        logger.logInfo("Ресторан открывается");
        observer.onSimulationStarted();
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
        observer.onSimulationFinished();
    }
    private void resetRunState() {
        waiters.clear();
        waiterThreads.clear();
        cooks.clear();
        cookThreads.clear();
        orderQueue.clear();
        orderGenerator.resetOrderCounter();
    }
    private void startWaiters(int minDelayMs, int maxDelayMs) {
        for (int i = 1; i <= parameters.getWaitersCount(); i++) {
            String name = "Официант-" + i;
            Waiter waiter = new Waiter(name, orderGenerator, orderQueue, logger, minDelayMs, maxDelayMs, observer);
            Thread thread = new Thread(waiter, name);
            waiters.add(waiter);
            waiterThreads.add(thread);
            thread.start();
        }
    }
    private void startCooks() {
        for (int i = 1; i <= parameters.getCooksCount(); i++) {
            String name = "Повар-" + i;
            Cook cook = new Cook(name, orderQueue, equipmentManager, logger, statisticsCollector, observer);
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
