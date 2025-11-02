package model;

import java.io.Serializable;

public abstract class Patient implements Serializable {
    private static int nextId = 1;
    private final int id;
    private String name;
    protected int health;
    private int age;

    public Patient(String name, int age) {
        this.id = nextId++;
        this.name = name;
        this.age = age;
        this.health = 70;
    }

    // Конструктор для загрузки из файла
    public Patient(int id, String name, int age, int health) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.health = health;
        if (id >= nextId) {
            nextId = id + 1;
        }
    }

    // Абстрактные методы
    public abstract String invoke(); // Метод осмотра
    public abstract String fallAsleep(); // Метод сна

    public void takeDrugs() {
        this.health += 15;
        if (this.health > 100) this.health = 100;
    }

    // Геттеры и Сеттеры
    public int getId() { return id; }
    public String getName() { return name; }
    public int getHealth() { return health; }
    public int getAge() { return age; }

    // Определяем тип для вывода в GUI
    public String getType() {
        if (this instanceof Shizo) return "Шизофреник";
        if (this instanceof Epileptic) return "Эпилептик";
        if (this instanceof Dementi) return "Дементный";
        return "Неизвестный";
    }

    @Override
    public String toString() {
        return String.format("ID: %d, Имя: %s, Возраст: %d, Здоровье: %d, Диагноз: %s",
                id, name, age, health, getType());
    }
}