package model;

public class Shizo extends Patient {
    public Shizo(String name, int age) { super(name, age); }
    public Shizo(int id, String name, int age, int health) { super(id, name, age, health); }

    @Override
    public String fallAsleep() {
        health += 2;
        if (health > 100) health = 100;
        return "Пациент " + getName() + " (Шизофреник) не спал, а медитировал в своих мирах. Без изменений.";
    }

    @Override
    public String invoke() {
        if (Math.random() < 0.2) {
            health -= 50;
            if (health <= 0) {
                return "Пациент " + getName() + " умер от истощения после агрессивного срыва.";
            }
            return "Пациент " + getName() + " (Шизофреник) совершил агрессивный срыв! Нужно успокоить.";
        } else {
            health -= 10;
            return "Пациент " + getName() + " (Шизофреник) осматривается. Ведет себя тихо и безучастно.";
        }
    }
}