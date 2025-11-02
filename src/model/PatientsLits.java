package model;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class PatientsLits implements Serializable {
    private static PatientsLits instance;
    private List<Patient> list;

    private PatientsLits() {
        this.list = new ArrayList<>();
    }

    public static PatientsLits getInstance() {
        if (instance == null) {
            instance = new PatientsLits();
        }
        return instance;
    }

    public static void setInstance(PatientsLits patientsLits) {
        instance = patientsLits;
    }


    public void savePatients(String filename) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(this); // Сохраняем список пациентов
            oos.writeObject(Doctor.getInstance()); // Сохраняем состояние доктора
        }
    }

    public static void loadPatients(String filename) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
            PatientsLits loadedList = (PatientsLits) ois.readObject();
            PatientsLits.setInstance(loadedList);
            Doctor loadedDoctor = (Doctor) ois.readObject();
            Doctor.setInstance(loadedDoctor);
        }
    }

    public List<Patient> getList() {
        return list;
    }

    public String sleepAll() {
        StringBuilder result = new StringBuilder();
        for (Patient patient : list) {
            result.append(patient.fallAsleep()).append("\n");
        }
        return result.toString();
    }

    public void addPatient(Patient patient) {
        list.add(patient);
    }

    public void removePatient(Patient patient) {
        list.remove(patient);
    }
}