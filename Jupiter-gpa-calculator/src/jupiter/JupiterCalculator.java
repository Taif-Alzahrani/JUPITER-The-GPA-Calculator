package jupiter;

import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Taif Alzahrani
 */
public class JupiterCalculator extends JFrame {
    // Column 3 holds the subject_id. It stays in the model but is hidden from the table view.
    private static final int ID_COLUMN = 3;

    private static String userEmail;
    private String username;
    private JComboBox<String> gradeComboBox;
    private JTextField courseNameField, creditHoursField;
    private JTable subjectsTable;
    private DefaultTableModel tableModel;
    private JLabel gpaLabel;
    private JComboBox<String> scaleComboBox;
    private double currentGPA = 0.0;
    private double currentScale = 4.0;
    private boolean loading = false;

    public JupiterCalculator(String email) {
        userEmail = email;
        username = new Database().getUsername(userEmail);
        initComponents();
        applyUser();
        loadScaleAndGPA();
        loadSubjects();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle(username + "'s Jupiter Calculator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BoxLayout(getContentPane(), BoxLayout.Y_AXIS));

        JPanel titlePanel = new JPanel();
        JLabel titleLabel = new JLabel(username + "'s Jupiter Calculator");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titlePanel.add(titleLabel);
        add(titlePanel);

        JPanel scalePanel = new JPanel();
        scalePanel.setLayout(new BoxLayout(scalePanel, BoxLayout.Y_AXIS));
        scaleComboBox = new JComboBox<>(new String[]{"4", "5"});
        scaleComboBox.addActionListener(e -> {
            if (loading) {
                return;
            }
            currentScale = Double.parseDouble((String) scaleComboBox.getSelectedItem());
            saveScaleToDatabase(currentScale);
            calculateGPA();
        });
        gpaLabel = new JLabel("Current GPA: 0.00");
        scalePanel.add(new JLabel("Select Scale:"));
        scalePanel.add(scaleComboBox);
        scalePanel.add(gpaLabel);
        add(scalePanel);

        JPanel entryPanel = new JPanel();
        entryPanel.setLayout(new GridLayout(4, 2));
        entryPanel.add(new JLabel("Course Name:"));
        courseNameField = new JTextField();
        entryPanel.add(courseNameField);
        entryPanel.add(new JLabel("Credit Hours:"));
        creditHoursField = new JTextField();
        entryPanel.add(creditHoursField);
        entryPanel.add(new JLabel("Grade:"));
        gradeComboBox = new JComboBox<>(new String[]{"A+", "A", "B+", "B", "C+", "C", "D+", "D", "F"});
        entryPanel.add(gradeComboBox);
        JButton addButton = new JButton("Add Subject");
        addButton.addActionListener(e -> addSubject());
        entryPanel.add(addButton);
        add(entryPanel);

        tableModel = new DefaultTableModel(new String[]{"Course Name", "Credit Hours", "Grade", "ID"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        subjectsTable = new JTable(tableModel);
        subjectsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        subjectsTable.removeColumn(subjectsTable.getColumnModel().getColumn(ID_COLUMN));
        // Clicking a row copies it into the fields, ready to edit and press Update
        subjectsTable.getSelectionModel().addListSelectionListener(e -> {
            int row = subjectsTable.getSelectedRow();
            if (!e.getValueIsAdjusting() && row != -1) {
                courseNameField.setText((String) tableModel.getValueAt(row, 0));
                creditHoursField.setText(tableModel.getValueAt(row, 1).toString());
                gradeComboBox.setSelectedItem(tableModel.getValueAt(row, 2));
            }
        });
        add(new JScrollPane(subjectsTable));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton exitButton = new JButton("Exit");
        updateButton.addActionListener(e -> updateSubject());
        deleteButton.addActionListener(e -> deleteSubject());
        exitButton.addActionListener(e -> exitToWelcome());
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(exitButton);
        add(buttonPanel);

        pack();
    }

    private void applyUser() {
        Database db = new Database();
        User user = db.getUser(userEmail);
        if (user != null && user.getTheme() != null) {
            try {
                Color color = Color.decode(user.getTheme());
                getContentPane().setBackground(color);
                for (Component comp : getContentPane().getComponents()) {
                    comp.setBackground(color);
                }
            } catch (NumberFormatException e) {
                e.printStackTrace();
            }
        }
    }

    private void loadScaleAndGPA() {
        String sql = "SELECT scale, gpa FROM Users WHERE email = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, userEmail);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                double savedScale = rs.getDouble("scale");
                currentScale = (savedScale > 0) ? savedScale : 4.0;
                currentGPA = rs.getDouble("gpa");
                loading = true;
                scaleComboBox.setSelectedItem(String.valueOf((int) currentScale));
                loading = false;
                gpaLabel.setText("Current GPA: " + String.format("%.2f", currentGPA));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading scale and GPA: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadSubjects() {
        String sql = "SELECT subject_id, subject_Name, credit_hours, grade FROM Subjects WHERE user_email = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, userEmail);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getString("subject_Name"), rs.getInt("credit_hours"), rs.getString("grade"), rs.getInt("subject_id")
                });
            }
            calculateGPA();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading subjects: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Returns the credit hours, or -1 after showing an error if the input is invalid
    private int readCreditHours() {
        String text = creditHoursField.getText().trim();
        try {
            int hours = Integer.parseInt(text);
            if (hours < 1 || hours > 10) {
                JOptionPane.showMessageDialog(this, "Credit hours must be between 1 and 10.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
                return -1;
            }
            return hours;
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Credit hours must be a whole number.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
            return -1;
        }
    }

    private void addSubject() {
        String courseName = courseNameField.getText().trim();
        String grade = (String) gradeComboBox.getSelectedItem();
        if (courseName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int creditHours = readCreditHours();
        if (creditHours == -1) {
            return;
        }

        String sql = "INSERT INTO Subjects (subject_Name, credit_hours, grade, user_email) VALUES (?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, courseName);
            pstmt.setInt(2, creditHours);
            pstmt.setString(3, grade);
            pstmt.setString(4, userEmail);
            pstmt.executeUpdate();

            ResultSet keys = pstmt.getGeneratedKeys();
            int subjectId = keys.next() ? keys.getInt(1) : -1;
            tableModel.addRow(new Object[]{courseName, creditHours, grade, subjectId});
            calculateGPA();
            clearFields();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error saving subject: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateSubject() {
        int row = subjectsTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a subject to update.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String courseName = courseNameField.getText().trim();
        String grade = (String) gradeComboBox.getSelectedItem();
        if (courseName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int creditHours = readCreditHours();
        if (creditHours == -1) {
            return;
        }

        int subjectId = (int) tableModel.getValueAt(row, ID_COLUMN);
        String sql = "UPDATE Subjects SET subject_Name = ?, credit_hours = ?, grade = ? WHERE subject_id = ? AND user_email = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, courseName);
            pstmt.setInt(2, creditHours);
            pstmt.setString(3, grade);
            pstmt.setInt(4, subjectId);
            pstmt.setString(5, userEmail);
            if (pstmt.executeUpdate() > 0) {
                tableModel.setValueAt(courseName, row, 0);
                tableModel.setValueAt(creditHours, row, 1);
                tableModel.setValueAt(grade, row, 2);
                calculateGPA();
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this, "Could not update this subject.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error updating subject: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSubject() {
        int row = subjectsTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a subject to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int subjectId = (int) tableModel.getValueAt(row, ID_COLUMN);
        String sql = "DELETE FROM Subjects WHERE subject_id = ? AND user_email = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, subjectId);
            pstmt.setString(2, userEmail);
            pstmt.executeUpdate();
            tableModel.removeRow(row);
            calculateGPA();
            clearFields();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error deleting subject: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearFields() {
        subjectsTable.clearSelection();
        courseNameField.setText("");
        creditHoursField.setText("");
        gradeComboBox.setSelectedIndex(0);
    }

    private void calculateGPA() {
        double totalPoints = 0.0;
        int totalCredits = 0;
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String grade = (String) tableModel.getValueAt(i, 2);
            int creditHours = (int) tableModel.getValueAt(i, 1);
            totalPoints += getGradePoints(grade) * creditHours;
            totalCredits += creditHours;
        }
        currentGPA = (totalCredits == 0) ? 0.0 : totalPoints / totalCredits;
        gpaLabel.setText("Current GPA: " + String.format("%.2f", currentGPA));
        saveGPAToDatabase(currentGPA);
    }

    private double getGradePoints(String grade) {
        double points;
        switch (grade) {
            case "A+":
            case "A":
                points = 4.0;
                break;
            case "B+":
                points = 3.5;
                break;
            case "B":
                points = 3.0;
                break;
            case "C+":
                points = 2.5;
                break;
            case "C":
                points = 2.0;
                break;
            case "D+":
                points = 1.5;
                break;
            case "D":
                points = 1.0;
                break;
            default:
                points = 0.0;
                break;
        }
        // TODO: use the real Saudi 5-point values instead of scaling the 4-point ones
        if (currentScale == 5.0) {
            points = (points / 4.0) * 5.0;
        }
        return points;
    }

    private void saveGPAToDatabase(double gpa) {
        String sql = "UPDATE Users SET gpa = ? WHERE email = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, gpa);
            pstmt.setString(2, userEmail);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error saving GPA: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveScaleToDatabase(double scale) {
        String sql = "UPDATE Users SET scale = ? WHERE email = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, scale);
            pstmt.setString(2, userEmail);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error saving scale: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exitToWelcome() {
        new Welcome(userEmail).setVisible(true);
        dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new JupiterCalculator(userEmail).setVisible(true));
    }
}
