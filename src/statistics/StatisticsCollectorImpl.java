package statistics;

import entities.Dish;
import entities.Order;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.LongAdder;
import java.util.concurrent.atomic.AtomicLong;

public class StatisticsCollectorImpl implements StatisticsCollector {
    private final LongAdder orders = new LongAdder();
    private final LongAdder waitTime = new LongAdder();
    private final AtomicLong maxWait = new AtomicLong();

    private final Map<String, LongAdder> cookOrders = new ConcurrentHashMap<>();
    private final Map<String, LongAdder> cookBusyTime = new ConcurrentHashMap<>();
    private final Map<String, LongAdder> equipmentWaitTime = new ConcurrentHashMap<>();
    private final Map<String, LongAdder> equipmentBusyTime = new ConcurrentHashMap<>();
    private final Map<String, LongAdder> dishCount = new ConcurrentHashMap<>();

    @Override
    public void recordOrderStarted(Order order, String cookName) {
        long wait = Math.max(0, order.getStartedAtMs() - order.getCreatedAtMs());

        waitTime.add(wait);
        maxWait.updateAndGet(old -> Math.max(old, wait));

        cookOrders.computeIfAbsent(cookName, key -> new LongAdder()).increment();
    }

    @Override
    public void recordOrderFinished(Order order, String cookName) {
        orders.increment();

        for (Dish dish : order.getDishes()) {
            dishCount.computeIfAbsent(dish.getName(), key -> new LongAdder()).increment();
        }
    }

    @Override
    public void recordCookBusyTime(String cookName, long busyTimeMs) {
        cookBusyTime.computeIfAbsent(cookName, key -> new LongAdder()).add(busyTimeMs);
    }

    @Override
    public void recordEquipmentWaitTime(String cookName, Order order, long waitTimeMs) {
        equipmentWaitTime.computeIfAbsent(cookName, key -> new LongAdder()).add(waitTimeMs);
    }

    @Override
    public void recordEquipmentBusyTime(String equipmentName, long busyTimeMs) {
        equipmentBusyTime.computeIfAbsent(equipmentName, key -> new LongAdder()).add(busyTimeMs);
    }

    public long getOrders() {
        return orders.sum();
    }

    public long getAverageWait() {
        long count = 0;
        for (LongAdder value : cookOrders.values()) {
            count += value.sum();
        }
        if (count == 0) {
            return 0;
        }
        return waitTime.sum() / count;
    }

    public long getMaxWait() {
        return maxWait.get();
    }

    public long getCookOrders(String name) {
        LongAdder value = cookOrders.get(name);
        return value == null ? 0 : value.sum();
    }

    public long getCookBusyTime(String name) {
        LongAdder value = cookBusyTime.get(name);
        return value == null ? 0 : value.sum();
    }

    public long getEquipmentWaitTime(String name) {
        LongAdder value = equipmentWaitTime.get(name);
        return value == null ? 0 : value.sum();
    }

    public long getEquipmentBusyTime(String name) {
        LongAdder value = equipmentBusyTime.get(name);
        return value == null ? 0 : value.sum();
    }

    public Map<String, Long> getCookNames() {
        Map<String, Long> result = new ConcurrentHashMap<>();
        for (String name : cookOrders.keySet()) {
            result.put(name, cookOrders.get(name).sum());
        }
        return result;
    }

    public Map<String, Long> getDishCount() {
        Map<String, Long> result = new ConcurrentHashMap<>();
        for (Map.Entry<String, LongAdder> entry : dishCount.entrySet()) {
            result.put(entry.getKey(), entry.getValue().sum());
        }
        return result;
    }
}
