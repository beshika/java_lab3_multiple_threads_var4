package statistics;

import entities.EquipmentType;
import restaurant.RestaurantParameters;
import java.util.Map;
import java.io.PrintStream;

public class StatisticsReport {

    public static void print(StatisticsCollectorImpl stats,
                             RestaurantParameters params, long timeMs) {
        print(stats, params, timeMs, System.out);
    }

    public static void print(StatisticsCollectorImpl stats,
                             RestaurantParameters params, long timeMs, PrintStream out) {
        out.println("\n========== ИТОГОВЫЙ ОТЧЁТ ==========");

        out.println("Выполнено заказов: " + stats.getOrders());
        out.println("Среднее ожидание заказа: " + stats.getAverageWait() + " мс");
        out.println("Максимальное ожидание заказа: " + stats.getMaxWait() + " мс");

        out.println("\nПовара:");
        for (int i = 1; i <= params.getCooksCount(); i++) {
            String name = "Повар-" + i;
            long busy = stats.getCookBusyTime(name);
            long idle = Math.max(0, timeMs - busy);
            double rawLoad = timeMs == 0 ? 0 : busy * 100.0 / timeMs;
            double load = Math.min(100.0, Math.max(0.0, rawLoad));

            out.println(name);
            out.println("Заказов: " + stats.getCookOrders(name));
            out.println("Время работы: " + busy + " мс");
            out.println("Время простоя: " + idle + " мс");
            out.printf("Загрузка: %.2f%%%n", load);
        }

        out.println("\nОжидание оборудования:");
        for (int i = 1; i <= params.getCooksCount(); i++) {
            String name = "Повар-" + i;
            out.println(name + ": " + stats.getEquipmentWaitTime(name) + " мс");
        }

        out.println("\nБлюда:");
        for (Map.Entry<String, Long> entry : stats.getDishCount().entrySet()) {
            out.println(entry.getKey() + ": " + entry.getValue());
        }

        out.println("\nОборудование:");
        for (EquipmentType type : EquipmentType.values()) {
            int count = params.getEquipmentCount(type);
            long busy = stats.getEquipmentBusyTime(type.getTitle());
            long allTime = timeMs * count;
            double rawLoad = allTime == 0 ? 0 : busy * 100.0 / allTime;
            double load = Math.min(100.0, Math.max(0.0, rawLoad));

            out.println(type.getTitle());
            out.println("Количество: " + count);
            out.println("Время использования: " + busy + " мс");
            out.printf("Загрузка: %.2f%%%n", load);
        }

        out.println("====================================");
    }
}
