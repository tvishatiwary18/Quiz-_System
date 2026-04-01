import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.*;

public class AdminPortal extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;

    private JTextField adminIdField;
    private JPasswordField adminPassField;

    private JTextField teacherIdField, teacherPassField, teacherNameField, teacherSubjectField;
    private JTextField studentIdField, studentNameField, studentSubjectField;

    public AdminPortal() {
        setTitle("Admin Portal");
        setSize(500, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        mainPanel.add(loginPanel(), "Login");
        mainPanel.add(dashboardPanel(), "Dashboard");

        add(mainPanel);
        cardLayout.show(mainPanel, "Login");
        setVisible(true);
    }

    private JPanel loginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = createGBC();

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Enter Admin ID:"), gbc);
        gbc.gridx = 1;
        adminIdField = new JTextField(15);
        panel.add(adminIdField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Enter Admin Password:"), gbc);
        gbc.gridx = 1;
        adminPassField = new JPasswordField(15);
        panel.add(adminPassField, gbc);

        gbc.gridx = 1; gbc.gridy = 2;
        JButton loginButton = new JButton("Login");
        loginButton.addActionListener(e -> checkAdminCredentials());
        panel.add(loginButton, gbc);

        return panel;
    }

    private JPanel dashboardPanel() {
        JPanel panel = new JPanel(new GridLayout(6, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JButton addTeacherBtn = new JButton("Add Teacher");
        JButton addStudentBtn = new JButton("Add Student");
        JButton delTeacherBtn = new JButton("Delete Teacher");
        JButton delStudentBtn = new JButton("Delete Student");
        JButton viewTeachersBtn = new JButton("View All Teachers");
        JButton viewStudentsBtn = new JButton("View All Students");

        addTeacherBtn.addActionListener(e -> showAddTeacherDialog());
        addStudentBtn.addActionListener(e -> showAddStudentDialog());
        delTeacherBtn.addActionListener(e -> showDeleteTeacherDialog());
        delStudentBtn.addActionListener(e -> showDeleteStudentDialog());
        viewTeachersBtn.addActionListener(e -> showAllEntries("teachers.txt", "Teachers"));
        viewStudentsBtn.addActionListener(e -> showAllEntries("students.txt", "Students"));

        panel.add(addTeacherBtn);
        panel.add(addStudentBtn);
        panel.add(delTeacherBtn);
        panel.add(delStudentBtn);
        panel.add(viewTeachersBtn);
        panel.add(viewStudentsBtn);

        return panel;
    }

    private void checkAdminCredentials() {
        String id = adminIdField.getText();
        String pass = new String(adminPassField.getPassword());
        if (id.equals("admin") && pass.equals("admin123")) {
            JOptionPane.showMessageDialog(this, "Login successful.");
            cardLayout.show(mainPanel, "Dashboard");
        } else {
            JOptionPane.showMessageDialog(this, "Invalid credentials.");
        }
    }

    private void showAddTeacherDialog() {
        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        teacherIdField = new JTextField();
        teacherPassField = new JTextField();
        teacherNameField = new JTextField();
        teacherSubjectField = new JTextField();

        panel.add(new JLabel("Teacher ID:"));
        panel.add(teacherIdField);
        panel.add(new JLabel("Password:"));
        panel.add(teacherPassField);
        panel.add(new JLabel("Name:"));
        panel.add(teacherNameField);
        panel.add(new JLabel("Subjects (use | to separate):"));
        panel.add(teacherSubjectField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Add Teacher", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            registerTeacher();
        }
    }

    private void showAddStudentDialog() {
        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        studentIdField = new JTextField();
        studentNameField = new JTextField();
        studentSubjectField = new JTextField();
        JTextField studentPassField = new JTextField();

        panel.add(new JLabel("Student ID:"));
        panel.add(studentIdField);
        panel.add(new JLabel("Name:"));
        panel.add(studentNameField);
        panel.add(new JLabel("Subject:"));
        panel.add(studentSubjectField);
        panel.add(new JLabel("Password:"));
        panel.add(studentPassField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Add Student", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            registerStudent(studentPassField.getText());
        }
    }

    private void showDeleteTeacherDialog() {
        String id = JOptionPane.showInputDialog(this, "Enter Teacher ID to delete:");
        if (id != null && !id.trim().isEmpty()) {
            deleteEntryFromFile("teachers.txt", id);
        }
    }

    private void showDeleteStudentDialog() {
        String id = JOptionPane.showInputDialog(this, "Enter Student ID to delete:");
        if (id != null && !id.trim().isEmpty()) {
            deleteEntryFromFile("students.txt", id);
        }
    }

    private void registerTeacher() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter("teachers.txt", true))) {
            bw.write(teacherIdField.getText() + "," + teacherPassField.getText() + "," + teacherNameField.getText() + "," + teacherSubjectField.getText());
            bw.newLine();
            JOptionPane.showMessageDialog(this, "Teacher registered successfully.");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error writing to file.");
        }
    }

    private void registerStudent(String password) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter("students.txt", true))) {
            bw.write(studentIdField.getText() + "," + studentNameField.getText() + "," + studentSubjectField.getText() + "," + password);
            bw.newLine();
            JOptionPane.showMessageDialog(this, "Student registered successfully.");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error writing to file.");
        }
    }

    private void deleteEntryFromFile(String filename, String id) {
        File inputFile = new File(filename);
        File tempFile = new File("temp.txt");

        boolean found = false;

        try (BufferedReader reader = new BufferedReader(new FileReader(inputFile));
             BufferedWriter writer = new BufferedWriter(new FileWriter(tempFile))) {

            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.startsWith(id + ",")) {
                    writer.write(line);
                    writer.newLine();
                } else {
                    found = true;
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error accessing file.");
            return;
        }

        if (inputFile.delete() && tempFile.renameTo(inputFile)) {
            if (found) {
                JOptionPane.showMessageDialog(this, "Entry deleted successfully.");
            } else {
                JOptionPane.showMessageDialog(this, "Entry not found.");
            }
        } else {
            JOptionPane.showMessageDialog(this, "Error updating file.");
        }
    }

    private void showAllEntries(String filename, String title) {
        File file = new File(filename);
        if (!file.exists()) {
            JOptionPane.showMessageDialog(this, "No " + title + " file found.");
            return;
        }

        String[] columnNames;
        DefaultTableModel tableModel;

        if (filename.equals("teachers.txt")) {
            columnNames = new String[]{"ID", "Password", "Name", "Subjects"};
        } else {
            columnNames = new String[]{"ID", "Name", "Subject", "Password"};
        }

        tableModel = new DefaultTableModel(columnNames, 0);

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                if (filename.equals("teachers.txt") && data.length >= 4) {
                    // Format subjects: replace '|' with ', '
                    data[3] = data[3].replace("|", ", ");
                }
                tableModel.addRow(data);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error reading file.");
            return;
        }

        JTable table = new JTable(tableModel);
        table.setEnabled(false);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(400, 300));

        JOptionPane.showMessageDialog(this, scrollPane, "All " + title, JOptionPane.INFORMATION_MESSAGE);
    }

    private GridBagConstraints createGBC() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        return gbc;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(AdminPortal::new);
    }
}
