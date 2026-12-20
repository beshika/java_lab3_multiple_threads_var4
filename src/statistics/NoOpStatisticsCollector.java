package statistics;

import entities.Order;

public class NoOpStatisticsCollector implements StatisticsCollector {
    @Override
    public void recordOrderStarted(Order order, String cookName) {
    }

    @Override
    public void recordOrderFinished(Order order, String cookName) {
    }

    @Override
    public void recordCookBusyTime(String cookName, long busyTimeMs) {
    }

    @Override
    public void recordEquipmentWaitTime(String cookName, Order order, long waitTimeMs) {
    }

    @Override
    public void recordEquipmentBusyTime(String equipmentName, long busyTimeMs) {
    }
}
