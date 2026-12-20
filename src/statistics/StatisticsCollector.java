package statistics;

import entities.Order;

public interface StatisticsCollector {
    void recordOrderStarted(Order order, String cookName);

    void recordOrderFinished(Order order, String cookName);

    void recordCookBusyTime(String cookName, long busyTimeMs);

    void recordEquipmentWaitTime(String cookName, Order order, long waitTimeMs);

    void recordEquipmentBusyTime(String equipmentName, long busyTimeMs);
}
