package controller;

import javax.swing.table.AbstractTableModel;
import java.util.List;

import model.Patient;
import model.PatientsLits;
public class PatientTableModel extends AbstractTableModel {
    private final String[] columnNames = {"ID", "Имя", "Возраст", "Диагноз", "Здоровье (%)"};


    public PatientTableModel(PatientsLits patientsLits) {

    }

    public void fireTableDataChanged() {
        super.fireTableDataChanged();
    }

    private List<Patient> getCurrentPatientList() {
        return PatientsLits.getInstance().getList();
    }

    @Override
    public int getRowCount() {
        return getCurrentPatientList().size();
    }

    @Override
    public int getColumnCount() {
        return columnNames.length;
    }

    @Override
    public String getColumnName(int columnIndex) {
        return columnNames[columnIndex];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        List<Patient> list = getCurrentPatientList(); // Используем актуальный список
        if (rowIndex < 0 || rowIndex >= list.size()) return null;

        Patient patient = list.get(rowIndex);

        switch (columnIndex) {
            case 0: return patient.getId();
            case 1: return patient.getName();
            case 2: return patient.getAge();
            case 3: return patient.getType();
            case 4: return patient.getHealth();
            default: return null;
        }
    }

    public Patient getPatientAt(int rowIndex) {
        return getCurrentPatientList().get(rowIndex);
    }
}