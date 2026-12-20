package entities;

import java.util.ArrayList;

public class Menu {
    private final ArrayList<Dish> dishes; // список всех блюд

    public Menu() {
        this.dishes = createDishes();
    }
    private ArrayList<Dish> createDishes() {
        ArrayList<Dish> list = new ArrayList<>();

        ArrayList<EquipmentType> teokbokkiEq = new ArrayList<>();
        teokbokkiEq.add(EquipmentType.STOVE);
        teokbokkiEq.add(EquipmentType.POT);
        teokbokkiEq.add(EquipmentType.CUTTING_BOARD);
        list.add(new Dish("Токпокки", 2000, teokbokkiEq));

        ArrayList<EquipmentType> cornDogEq = new ArrayList<>();
        cornDogEq.add(EquipmentType.FRYER);
        cornDogEq.add(EquipmentType.MIXER);
        list.add(new Dish("Корндог", 1800, cornDogEq));

        ArrayList<EquipmentType> onigiriEq = new ArrayList<>();
        onigiriEq.add(EquipmentType.CUTTING_BOARD);
        onigiriEq.add(EquipmentType.POT);
        list.add(new Dish("Онигири с тунцом", 1200, onigiriEq));

        ArrayList<EquipmentType> pokeEq = new ArrayList<>();
        pokeEq.add(EquipmentType.CUTTING_BOARD);
        list.add(new Dish("Поке боул", 1400, pokeEq));

        ArrayList<EquipmentType> catPuddingEq = new ArrayList<>();
        catPuddingEq.add(EquipmentType.MIXER);
        catPuddingEq.add(EquipmentType.POT);
        list.add(new Dish("Кэт пудинг", 1600, catPuddingEq));

        ArrayList<EquipmentType> udonEq = new ArrayList<>();
        udonEq.add(EquipmentType.STOVE);
        udonEq.add(EquipmentType.CUTTING_BOARD);
        list.add(new Dish("Удон с курицей", 2200, udonEq));

        ArrayList<EquipmentType> soupEq = new ArrayList<>();
        soupEq.add(EquipmentType.STOVE);
        soupEq.add(EquipmentType.POT);
        list.add(new Dish("Суп с лапшой", 1900, soupEq));

        ArrayList<EquipmentType> friedEq = new ArrayList<>();
        friedEq.add(EquipmentType.FRYER);
        list.add(new Dish("Картофель фри", 1500, friedEq));

        ArrayList<EquipmentType> saladEq = new ArrayList<>();
        saladEq.add(EquipmentType.CUTTING_BOARD);
        list.add(new Dish("Овощной салат", 900, saladEq));

        ArrayList<EquipmentType> sauceEq = new ArrayList<>();
        sauceEq.add(EquipmentType.MIXER);
        sauceEq.add(EquipmentType.POT);
        list.add(new Dish("Сливочный соус", 1100, sauceEq));

        return list;
    }
    public ArrayList<Dish> getDishes() {return dishes;}
    public int size() {
        return dishes.size();
    }
    public Dish getDish(int index) {
        return dishes.get(index);
    }
}
