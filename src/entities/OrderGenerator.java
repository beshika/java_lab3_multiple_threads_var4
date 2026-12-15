package entities;

import java.util.ArrayList;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

public class OrderGenerator {
    private final Menu menu;
    private final Random random; // генератор случайных чисел
    private final AtomicInteger nextOrderId; // потокобезопасный счетчик номеров заказов (исключены повторы или пропуски)

    public OrderGenerator(Menu menu) {
        if (menu == null || menu.size() == 0) {
            throw new IllegalArgumentException("Меню не может быть пустым");
        }
        this.menu = menu;
        this.random = new Random();
        this.nextOrderId = new AtomicInteger(1);
    }
    public Order generateOrder() {
        int id = nextOrderId.getAndIncrement();
        int dishCount = 1 + random.nextInt(3); // от 1 до 3 блюд в заказе
        ArrayList<Dish> orderDishes = new ArrayList<>();
        for (int i = 0; i < dishCount; i++) {
            int index = random.nextInt(menu.size()); // рандомное блюдо из меню
            orderDishes.add(menu.getDish(index));
        }
        long createdAtMs = System.currentTimeMillis();
        return new Order(id, orderDishes, createdAtMs);
    }
    public void resetOrderCounter() {
        nextOrderId.set(1);
    }
}
