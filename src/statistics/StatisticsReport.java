package statistics;

import entities.EquipmentType;
import restaurant.RestaurantParameters;
import java.util.Map;

public class StatisticsReport {

    public static void print(StatisticsCollectorImpl stats,
                             RestaurantParameters params, long timeMs) {
        System.out.println("\n========== ИТОГОВЫЙ ОТЧЁТ ==========");

        System.out.println("Выполнено заказов: " + stats.getOrders());
        System.out.println("Среднее ожидание заказа: " + stats.getAverageWait() + " мс");
        System.out.println("Максимальное ожидание заказа: " + stats.getMaxWait() + " мс");

        System.out.println("\nПовара:");
        for (int i = 1; i <= params.getCooksCount(); i++) {
            String name = "Повар-" + i;
            long busy = stats.getCookBusyTime(name);
            long idle = Math.max(0, timeMs - busy);
            double load = timeMs == 0 ? 0 : busy * 100.0 / timeMs;

            System.out.println(name);
            System.out.println("Заказов: " + stats.getCookOrders(name));
            System.out.println("Время работы: " + busy + " мс");
            System.out.println("Время простоя: " + idle + " мс");
            System.out.printf("Загрузка: %.2f%%%n", load);
        }

        System.out.println("\nОжидание оборудования:");
        for (int i = 1; i <= params.getCooksCount(); i++) {
            String name = "Повар-" + i;
            System.out.println(name + ": " + stats.getEquipmentWaitTime(name) + " мс");
        }

        System.out.println("\nБлюда:");
        for (Map.Entry<String, Long> entry : stats.getDishCount().entrySet()) {
            System.out.println(entry.getKey() + ": " + entry.getValue());
        }

        System.out.println("\nОборудование:");
        for (EquipmentType type : EquipmentType.values()) {
            int count = params.getEquipmentCount(type);
            long busy = stats.getEquipmentBusyTime(type.getTitle());
            long allTime = timeMs * count;
            double load = allTime == 0 ? 0 : busy * 100.0 / allTime;

            System.out.println(type.getTitle());
            System.out.println("Количество: " + count);
            System.out.println("Время использования: " + busy + " мс");
            System.out.printf("Загрузка: %.2f%%%n", load);
        }

        System.out.println("====================================");
    }
}
