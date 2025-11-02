package model;


public class Dementi extends Patient {
    public Dementi(String name, int age) { super(name, age); }
    public Dementi(int id, String name, int age, int health) { super(id, name, age, health); }

    @Override
    public String fallAsleep() {
        health += 5;
        if (health > 100) health = 100;
        return "Пациент " + getName() + " (Дементный) спал беспокойно, но немного восстановил силы.";
    }

    @Override
    public String invoke() {
        health -= 15;
        if (health <= 0) {
            return "Пациент " + getName() + " умер при осмотре. Это была трагическая случайность.";
        }
        return "Пациент " + getName() + " (Дементный) осматривается. Он путает вас с давно умершим родственником.";
    }
}