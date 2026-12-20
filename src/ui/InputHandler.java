package ui;

import entities.EquipmentType;
import java.util.HashMap;
import java.util.Scanner;
import restaurant.RestaurantParameters;

public class InputHandler {
    private final Scanner sc = new Scanner(System.in);

    private int readNumber(String title, int min, int max) {
        while (true) {
            System.out.print(title + ": ");

            if (sc.hasNextInt()) {
                int value = sc.nextInt();
                if (value >= min && value <= max) {
                    return value;
                }
            } else {
                sc.next();
            }

            System.out.println("Введите число от " + min + " до " + max + ".");
        }
    }

    public RestaurantParameters readParameters() {
        System.out.println("Настройка ресторана");

        int waiters = readNumber("Количество официантов", 1, 50);
        int cooks = readNumber("Количество поваров", 1, 50);
        int queue = readNumber("Размер очереди", 1, 1000);

        HashMap<EquipmentType, Integer> equipment = new HashMap<>();

        System.out.println("\nКоличество оборудования:");
        for (EquipmentType type : EquipmentType.values()) {
            int count = readNumber(type.getTitle(), 1, 100);
            equipment.put(type, count);
        }

        return new RestaurantParameters(waiters, cooks, queue, equipment);
    }

    public int readTime() {
        System.out.println("\nПродолжительность работы:");
        return readNumber("Время в секундах", 1, 3600);
    }
}
