package ui;

import entities.Dish;
import entities.Order;
import restaurant.RestaurantObserver;

import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

public class SwingRestaurantObserver implements RestaurantObserver {
    private final JTextArea log;

    public SwingRestaurantObserver(JTextArea log) {
        this.log = log;
    }

    private void add(String text) {
        SwingUtilities.invokeLater(() -> {
            log.append(text + "\n");
            log.setCaretPosition(log.getDocument().getLength());
        });
    }

    public void onSimulationStarted() { add("Ресторан открыт"); }
    public void onOrderCreated(Order order) { add("Создан " + order); }
    public void onDishCompleted(Order order, Dish dish, String cookName) {
        add(cookName + " приготовил: " + dish.getName() + " (" + order + ")");
    }
    public void onOrderCompleted(Order order, String cookName) {
        add(cookName + " завершил " + order);
    }
    public void onSimulationFinished() { add("Все принятые заказы выполнены. Ресторан закрыт."); }
}
