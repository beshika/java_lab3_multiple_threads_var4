package statistics;

import entities.Dish;
import entities.EquipmentType;
import entities.Order;
import java.util.ArrayList;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import restaurant.RestaurantParameters;

public class StatisticsCollectorTest {
    public static void main(String[] args) throws Exception {
        StatisticsCollectorImpl stats = new StatisticsCollectorImpl();

        ArrayList<EquipmentType> equipment = new ArrayList<>();
        equipment.add(EquipmentType.STOVE);

        ArrayList<Dish> dishes = new ArrayList<>();
        dishes.add(new Dish("Тестовое блюдо", 100, equipment));

        Order order = new Order(1, dishes, 1000);
        order.setStarted(1500);

        stats.recordOrderStarted(order, "Повар-1");
        stats.recordCookBusyTime("Повар-1", 100);
        stats.recordEquipmentWaitTime("Повар-1", order, 50);
        stats.recordEquipmentBusyTime("Плита", 100);
        stats.recordOrderFinished(order, "Повар-1");

        if (stats.getOrders() != 1) {
            throw new AssertionError("Неверное количество заказов");
        }
        if (stats.getAverageWait() != 500 || stats.getMaxWait() != 500) {
            throw new AssertionError("Неверное время ожидания");
        }
        if (stats.getCookOrders("Повар-1") != 1) {
            throw new AssertionError("Неверное количество заказов повара");
        }
        if (stats.getCookBusyTime("Повар-1") != 100) {
            throw new AssertionError("Неверное время работы повара");
        }
        if (stats.getEquipmentWaitTime("Повар-1") != 50) {
            throw new AssertionError("Неверное ожидание оборудования");
        }
        if (stats.getEquipmentBusyTime("Плита") != 100) {
            throw new AssertionError("Неверное время работы оборудования");
        }
        if (stats.getDishCount().get("Тестовое блюдо") != 1) {
            throw new AssertionError("Неверное количество блюд");
        }

        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes);
        StatisticsReport.print(stats, new RestaurantParameters(), 1000, out);
        out.flush();
        String report = bytes.toString();

        if (!report.contains("Загрузка: 10,00%") && !report.contains("Загрузка: 10.00%")) {
            throw new AssertionError("Неверно рассчитана загрузка повара");
        }
        if (!report.contains("Загрузка: 5,00%") && !report.contains("Загрузка: 5.00%")) {
            throw new AssertionError("Неверно рассчитана загрузка оборудования");
        }

        System.out.println("Все тесты статистики пройдены.");
    }
}
