import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.util.*;

class Prescription {
    String id, patientName, doctorName, drugName, dosage, instructions, status;
    int quantity;
    LocalDateTime createdAt, verifiedAt, dispensedAt;

    Prescription(String id, String patientName, String doctorName, String drugName,
                 String dosage, int quantity, String instructions) {
        this.id = id;
        this.patientName = patientName;
        this.doctorName = doctorName;
        this.drugName = drugName;
        this.dosage = dosage;
        this.quantity = quantity;
        this.instructions = instructions;
        this.status = "NEW";
        this.createdAt = LocalDateTime.now();
    }
}

public class PharmacyManagementSystem extends JFrame {

    static Map<String, Prescription> prescriptions = new LinkedHashMap<>();

    private JTabbedPane tabs = new JTabbedPane();
    private DefaultTableModel entryModel, verifyModel, dispenseModel, recordModel;

    public PharmacyManagementSystem() {
        super("Pharmacy Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        tabs.addTab("Prescription Entry", buildEntryPanel());
        tabs.addTab("Verification", buildVerificationPanel());
        tabs.addTab("Dispensing", buildDispensingPanel());
        tabs.addTab("Records", buildRecordsPanel());

        add(tabs);
        refreshTables();
    }

    private JPanel buildEntryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JPanel form = new JPanel(new GridLayout(6, 2, 5, 5));

        JTextField tfPatient = new JTextField();
        JTextField tfDoctor = new JTextField();
        JTextField tfDrug = new JTextField();
        JTextField tfDosage = new JTextField();
        JTextField tfQuantity = new JTextField();
        JTextArea taInstructions = new JTextArea(3, 20);

        form.add(new JLabel("Patient Name")); form.add(tfPatient);
        form.add(new JLabel("Doctor Name")); form.add(tfDoctor);
        form.add(new JLabel("Drug Name")); form.add(tfDrug);
        form.add(new JLabel("Dosage")); form.add(tfDosage);
        form.add(new JLabel("Quantity")); form.add(tfQuantity);
        form.add(new JLabel("Instructions")); form.add(new JScrollPane(taInstructions));

        JButton btnAdd = new JButton("Add Prescription");
        btnAdd.addActionListener(e -> {
            String id = "RX-" + (prescriptions.size() + 1);
            Prescription p = new Prescription(id, tfPatient.getText(), tfDoctor.getText(),
                    tfDrug.getText(), tfDosage.getText(),
                    Integer.parseInt(tfQuantity.getText()), taInstructions.getText());
            prescriptions.put(id, p);
            refreshTables();
            tfPatient.setText(""); tfDoctor.setText(""); tfDrug.setText("");
            tfDosage.setText(""); tfQuantity.setText(""); taInstructions.setText("");
        });

        panel.add(form, BorderLayout.NORTH);
        panel.add(btnAdd, BorderLayout.CENTER);

        entryModel = new DefaultTableModel(new Object[]{"ID","Patient","Doctor","Drug","Dosage","Qty","Status"},0);
        JTable table = new JTable(entryModel);
        panel.add(new JScrollPane(table), BorderLayout.SOUTH);

        return panel;
    }

    private JPanel buildVerificationPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        verifyModel = new DefaultTableModel(new Object[]{"ID","Patient","Doctor","Drug","Dosage","Qty","Status"},0);
        JTable table = new JTable(verifyModel);

        JButton btnVerify = new JButton("Verify");
        btnVerify.addActionListener(e -> {
            int row = table.getSelectedRow();
            if(row>=0){
                String id = verifyModel.getValueAt(row,0).toString();
                prescriptions.get(id).status = "VERIFIED";
                prescriptions.get(id).verifiedAt = LocalDateTime.now();
                refreshTables();
            }
        });

        JButton btnReject = new JButton("Reject");
        btnReject.addActionListener(e -> {
            int row = table.getSelectedRow();
            if(row>=0){
                String id = verifyModel.getValueAt(row,0).toString();
                prescriptions.get(id).status = "REJECTED";
                refreshTables();
            }
        });

        JPanel buttons = new JPanel();
        buttons.add(btnVerify); buttons.add(btnReject);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildDispensingPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        dispenseModel = new DefaultTableModel(new Object[]{"ID","Patient","Drug","Dosage","Qty","Status"},0);
        JTable table = new JTable(dispenseModel);

        JButton btnDispense = new JButton("Dispense");
        btnDispense.addActionListener(e -> {
            int row = table.getSelectedRow();
            if(row>=0){
                String id = dispenseModel.getValueAt(row,0).toString();
                prescriptions.get(id).status = "DISPENSED";
                prescriptions.get(id).dispensedAt = LocalDateTime.now();
                refreshTables();
            }
        });

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(btnDispense, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildRecordsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        recordModel = new DefaultTableModel(new Object[]{"ID","Patient","Doctor","Drug","Dosage","Qty","Status"},0);
        JTable table = new JTable(recordModel);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private void refreshTables() {
        entryModel.setRowCount(0);
        verifyModel.setRowCount(0);
        dispenseModel.setRowCount(0);
        recordModel.setRowCount(0);

        for(Prescription p: prescriptions.values()){
            Object[] row = {p.id,p.patientName,p.doctorName,p.drugName,p.dosage,p.quantity,p.status};
            entryModel.addRow(row);
            recordModel.addRow(row);
            if(p.status.equals("NEW")) verifyModel.addRow(row);
            if(p.status.equals("VERIFIED")) dispenseModel.addRow(row);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PharmacyManagementSystem().setVisible(true));
    }
}
