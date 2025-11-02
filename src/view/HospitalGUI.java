package view;

import controller.CreatePatientDialog;
import controller.PatientTableModel;
import model.Doctor;
import model.Patient;
import model.PatientsLits;
import exception.CustomException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.IOException;

public class HospitalGUI extends JFrame {
    private final PatientsLits patientsLits = PatientsLits.getInstance();
    private final Doctor doctor = Doctor.getInstance();
    private final PatientTableModel tableModel = new PatientTableModel(patientsLits);
    private final JTable patientTable = new JTable(tableModel);
    private final JTextArea outputArea = new JTextArea(8, 40);
    private final JLabel doctorStatusLabel = new JLabel();

    public HospitalGUI() {
        super("Лабораторная работа 5: Больница (GUI)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setupMenuBar();

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Статус доктора (NORTH)
        updateDoctorStatus();
        mainPanel.add(doctorStatusLabel, BorderLayout.NORTH);

        // Таблица пациентов (CENTER)
        patientTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane tableScrollPane = new JScrollPane(patientTable);
        mainPanel.add(tableScrollPane, BorderLayout.CENTER);

        // Панель действий (EAST)
        JPanel actionPanel = createActionPanel();
        mainPanel.add(actionPanel, BorderLayout.EAST);

        // Область вывода (SOUTH)
        outputArea.setEditable(false);
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);
        mainPanel.add(new JScrollPane(outputArea), BorderLayout.SOUTH);

        setContentPane(mainPanel);
        pack();
        setLocationRelativeTo(null);
    }

    // Настройка меню "Файл"
    private void setupMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("Файл");
        JMenuItem loadItem = new JMenuItem("Загрузить");
        JMenuItem saveItem = new JMenuItem("Сохранить");
        JMenuItem exitItem = new JMenuItem("Выход");

        loadItem.addActionListener(this::loadAction);
        saveItem.addActionListener(this::saveAction);
        exitItem.addActionListener(e -> System.exit(0));

        fileMenu.add(loadItem);
        fileMenu.add(saveItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        menuBar.add(fileMenu);
        setJMenuBar(menuBar);
    }

    private JPanel createActionPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(5, 1, 5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Действия"));

        JButton createButton = new JButton("1. Создать Пациента");
        JButton inspectButton = new JButton("2. Осмотреть");
        JButton drugButton = new JButton("3. Выдать Лекарство");
        JButton sleepButton = new JButton("4. Пациенты спят");

        createButton.addActionListener(e -> new CreatePatientDialog(this, tableModel).setVisible(true));
        inspectButton.addActionListener(this::inspectAction);
        drugButton.addActionListener(this::drugAction);
        sleepButton.addActionListener(this::sleepAction);

        panel.add(createButton);
        panel.add(inspectButton);
        panel.add(drugButton);
        panel.add(sleepButton);

        return panel;
    }

    private Patient getSelectedPatient() {
        int selectedRow = patientTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Выберите пациента в таблице.", "Ошибка", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return tableModel.getPatientAt(selectedRow);
    }

    // --- Контроллер: Обработка действий ---

    private void inspectAction(ActionEvent e) {
        Patient patient = getSelectedPatient();
        if (patient != null) {
            if (patient.getHealth() <= 0) {
                outputArea.setText("Пациент " + patient.getName() + " уже мёртв.");
                return;
            }
            String result = patient.invoke();
            outputArea.setText("Осмотр " + patient.getName() + ":\n" + result);
            tableModel.fireTableDataChanged();
            checkDoctorHealth(result);
            checkPatientsHealth();
        }
    }

    private void drugAction(ActionEvent e) {
        Patient patient = getSelectedPatient();
        if (patient != null) {
            try {
                String result = doctor.giveDrugs(patient);
                outputArea.setText("Лечение " + patient.getName() + ":\n" + result);
                tableModel.fireTableDataChanged();
                checkDoctorHealth(result);
                checkPatientsHealth();
            } catch (CustomException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void sleepAction(ActionEvent e) {
        String result = patientsLits.sleepAll();
        outputArea.setText("Ночь...\n" + result);
        tableModel.fireTableDataChanged();
        checkPatientsHealth(); // Проверяем, умер ли кто-то во сне
        updateDoctorStatus(); // Врач не утомляется, но это обновляет статус
    }

    private void loadAction(ActionEvent e) {
        JFileChooser fileChooser = new JFileChooser();
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                PatientsLits.loadPatients(fileChooser.getSelectedFile().getPath());
                tableModel.fireTableDataChanged();
                updateDoctorStatus();
                outputArea.setText("Данные успешно загружены из файла: " + fileChooser.getSelectedFile().getName());
            } catch (IOException | ClassNotFoundException ex) {
                JOptionPane.showMessageDialog(this, "Ошибка загрузки: " + ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void saveAction(ActionEvent e) {
        JFileChooser fileChooser = new JFileChooser();
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                patientsLits.savePatients(fileChooser.getSelectedFile().getPath());
                outputArea.setText("Данные успешно сохранены в файл: " + fileChooser.getSelectedFile().getName());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Ошибка сохранения: " + ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // --- Обновление статуса и проверка здоровья ---
    private void updateDoctorStatus() {
        doctorStatusLabel.setText(String.format("🏥 Доктор: %s | Здоровье: %d%%",
                doctor.getName(), doctor.getHealth()));
        // Проверяем, умер ли доктор
        if (doctor.getHealth() <= 0) {
            JOptionPane.showMessageDialog(this, "Доктор " + doctor.getName() + " погиб! Приложение закроется.", "Конец игры", JOptionPane.ERROR_MESSAGE);
            System.exit(0);
        }
    }

    private void checkDoctorHealth(String actionResult) {
        updateDoctorStatus();
        if (actionResult.contains("погиб")) {
            JOptionPane.showMessageDialog(this, actionResult, "Конец игры", JOptionPane.ERROR_MESSAGE);
            System.exit(0);
        }
    }

    private void checkPatientsHealth() {
        // Необходимо использовать цикл с обратным отсчетом или итератор,
        // так как мы модифицируем список во время итерации
        for (int i = patientsLits.getList().size() - 1; i >= 0; i--) {
            Patient p = patientsLits.getList().get(i);
            if (p.getHealth() <= 0) {
                outputArea.append("\n❗Пациент " + p.getName() + " умер и удален из списка.");
                patientsLits.removePatient(p);
                tableModel.fireTableDataChanged();
            }
        }
    }
}
