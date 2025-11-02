package model;

public class Epileptic extends Patient {
    public Epileptic(String name, int age) { super(name, age); }
    public Epileptic(int id, String name, int age, int health) { super(id, name, age, health); }

    @Override
    public String fallAsleep() {
        if (Math.random() < 0.3) {
            health -= 25;
            if (health <= 0) {
                return "Пациент " + getName() + " умер от приступа эпилепсии во сне.";
            }
            return "Пациент " + getName() + " (Эпилептик) пережил сильный припадок во сне. Здоровье критически упало!";
        } else {
            health += 10;
            if (health > 100) health = 100;
            return "Пациент " + getName() + " (Эпилептик) спал спокойно. Он немного оправился.";
        }
    }

    @Override
    public String invoke() {
        if (Math.random() < 0.1) {
            health -= 40;
            if (health <= 0) {
                return "Пациент " + getName() + " умер от приступа эпилепсии во время осмотра.";
            }
            return "Пациент " + getName() + " (Эпилептик) испытал сильный припадок во время осмотра!";
        } else {
            health -= 5;
            return "Пациент " + getName() + " (Эпилептик) осматривается. Все прошло без происшествий.";
        }
    }
}