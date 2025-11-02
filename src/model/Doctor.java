package model;
import java.io.Serializable;
import exception.CustomException;
public class Doctor implements Serializable {
    private static Doctor instance;
    private String name;
    private int health;

    private Doctor(String name) {
        this.name = name;
        this.health = 100;
    }

    public static Doctor getInstance() {
        if (instance == null) {
            instance = new Doctor("Доктор Хаус");
        }
        return instance;
    }

    // Для восстановления состояния после десериализации
    public static void setInstance(Doctor doctor) {
        instance = doctor;
    }

    public String giveDrugs(Patient patient) throws CustomException {
        if (patient.getHealth() <= 0) {
            throw new CustomException("Нельзя дать лекарства мёртвому пациенту " + patient.getName() + ".");
        }
        patient.takeDrugs();
        this.health -= 5; // Утомление от работы
        if (this.health <= 0) {
            return "Доктор " + name + " погиб от истощения! Игра окончена.";
        }
        return "Доктор " + name + " выдал лекарство пациенту " + patient.getName() + ". Здоровье доктора: " + health + ".";
    }

    public int getHealth() { return health; }
    public String getName() { return name; }
    public void setHealth(int health) { this.health = health; }
}
