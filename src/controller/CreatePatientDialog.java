package controller;

import model.*;
import exception.CustomException;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class CreatePatientDialog extends JDialog {
    private JTextField nameField, ageField;
    private JComboBox<String> typeBox;
    private final PatientTableModel tableModel;

    public CreatePatientDialog(JFrame parent, PatientTableModel tableModel) {
        super(parent, "Создать нового пациента", true);
        this.tableModel = tableModel;
        setLayout(new BorderLayout(10, 10));

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Поле 1: Имя
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Имя:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0;
        nameField = new JTextField(15);
        formPanel.add(nameField, gbc);

        // Поле 2: Возраст
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Возраст:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1;
        ageField = new JTextField(15);
        formPanel.add(ageField, gbc);

        // Поле 3: Тип
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Диагноз:"), gbc);
        gbc.gridx = 1; gbc.gridy = 2;
        typeBox = new JComboBox<>(new String[]{"Шизофреник", "Эпилептик", "Дементный"});
        formPanel.add(typeBox, gbc);

        // Кнопка ОК
        JButton createButton = new JButton("Создать");
        createButton.addActionListener(this::createPatientAction);

        add(formPanel, BorderLayout.CENTER);
        add(createButton, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(parent);
    }

    private void createPatientAction(ActionEvent e) {
        try {
            String name = nameField.getText().trim();
            String ageText = ageField.getText().trim();

            if (!ageText.matches("\\d+")) {
                throw new CustomException("Возраст должен содержать только цифры.");
            }

            int age = Integer.parseInt(ageText);
            String type = (String) typeBox.getSelectedItem();

            if (name.isEmpty() || age <= 0 || age > 120) {
                throw new CustomException("Проверьте введенные данные: Имя не должно быть пустым, Возраст должен быть > 0 и < 120.");
            }

            Patient newPatient;
            if ("Шизофреник".equals(type)) {
                newPatient = new Shizo(name, age);
            } else if ("Эпилептик".equals(type)) {
                newPatient = new Epileptic(name, age);
            } else {
                newPatient = new Dementi(name, age);
            }

            PatientsLits.getInstance().addPatient(newPatient);
            tableModel.fireTableDataChanged();

            JOptionPane.showMessageDialog(this, "Пациент " + name + " успешно добавлен!", "Успех", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ошибка: Возраст не может быть преобразован в число (слишком большое).", "Ошибка ввода", JOptionPane.ERROR_MESSAGE);
        } catch (CustomException ex) {
            JOptionPane.showMessageDialog(this, "Ошибка: " + ex.getMessage(), "Ошибка ввода", JOptionPane.ERROR_MESSAGE);
        }
    }
}