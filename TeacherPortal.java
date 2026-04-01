import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;

public class TeacherPortal extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;

    private JTextField teacherIdField;
    private JPasswordField teacherPassField;

    private JComboBox<String> subjectDropdown;
    private JTextField questionField, option1Field, option2Field, option3Field, option4Field, correctAnswerField, timerField;
    private JButton addQuestionBtn, viewStudentsBtn, deleteQuestionBtn, viewQuestionsBtn;
    private JTextArea displayArea;

    private String loggedInTeacher;
    private String selectedSubject;

    public TeacherPortal() {
        setTitle("Teacher Portal");
        setSize(700, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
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
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        teacherIdField = new JTextField(15);
        teacherPassField = new JPasswordField(15);

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Teacher ID:"), gbc);
        gbc.gridx = 1;
        panel.add(teacherIdField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        panel.add(teacherPassField, gbc);

        JButton loginBtn = new JButton("Login");
        gbc.gridx = 1; gbc.gridy = 2;
        loginBtn.addActionListener(e -> checkLogin());
        panel.add(loginBtn, gbc);

        return panel;
    }

    private JPanel dashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        subjectDropdown = new JComboBox<>();
        questionField = new JTextField(20);
        option1Field = new JTextField(10);
        option2Field = new JTextField(10);
        option3Field = new JTextField(10);
        option4Field = new JTextField(10);
        correctAnswerField = new JTextField(10);
        timerField = new JTextField(5);

        addQuestionBtn = new JButton("Add Question");
        deleteQuestionBtn = new JButton("Delete Question");
        viewStudentsBtn = new JButton("View Students");
        viewQuestionsBtn = new JButton("View Questions");

        displayArea = new JTextArea(15, 60);
        displayArea.setEditable(false);

        JPanel inputPanel = new JPanel(new GridLayout(0, 2, 5, 5));
        inputPanel.add(new JLabel("Select Subject:")); inputPanel.add(subjectDropdown);
        inputPanel.add(new JLabel("Question:")); inputPanel.add(questionField);
        inputPanel.add(new JLabel("Option 1:")); inputPanel.add(option1Field);
        inputPanel.add(new JLabel("Option 2:")); inputPanel.add(option2Field);
        inputPanel.add(new JLabel("Option 3:")); inputPanel.add(option3Field);
        inputPanel.add(new JLabel("Option 4:")); inputPanel.add(option4Field);
        inputPanel.add(new JLabel("Correct Answer:")); inputPanel.add(correctAnswerField);
        inputPanel.add(new JLabel("Timer (sec):")); inputPanel.add(timerField);

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(addQuestionBtn);
        buttonPanel.add(deleteQuestionBtn);
        buttonPanel.add(viewStudentsBtn);
        buttonPanel.add(viewQuestionsBtn);

        panel.add(inputPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(displayArea), BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        addQuestionBtn.addActionListener(e -> addQuestion());
        deleteQuestionBtn.addActionListener(e -> deleteQuestion());
        viewStudentsBtn.addActionListener(e -> viewStudents());
        viewQuestionsBtn.addActionListener(e -> viewQuestions());

        return panel;
    }

    private void checkLogin() {
        String id = teacherIdField.getText().trim();
        String pass = new String(teacherPassField.getPassword()).trim();

        try (BufferedReader br = new BufferedReader(new FileReader("teachers.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 4 && parts[0].equals(id) && parts[1].equals(pass)) {
                    loggedInTeacher = parts[2];
                    String[] teacherSubjects = parts[3].split("\\|");

                    if (teacherSubjects.length == 1) {
                        selectedSubject = teacherSubjects[0].trim().toLowerCase();
                    } else {
                        selectedSubject = (String) JOptionPane.showInputDialog(
                                this,
                                "Select a subject:",
                                "Subject Selection",
                                JOptionPane.QUESTION_MESSAGE,
                                null,
                                teacherSubjects,
                                teacherSubjects[0]
                        );

                        if (selectedSubject == null) {
                            JOptionPane.showMessageDialog(this, "Login cancelled.");
                            return;
                        }
                        selectedSubject = selectedSubject.trim().toLowerCase();
                    }

                    subjectDropdown.removeAllItems();
                    subjectDropdown.addItem(selectedSubject);

                    JOptionPane.showMessageDialog(this, "Welcome " + loggedInTeacher);
                    cardLayout.show(mainPanel, "Dashboard");
                    return;
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error reading teachers file.");
        }

        JOptionPane.showMessageDialog(this, "Invalid credentials.");
    }

    private String getSelectedSubject() {
        Object selected = subjectDropdown.getSelectedItem();
        return selected != null ? selected.toString().trim().toLowerCase() : "";
    }

    private void addQuestion() {
        String subject = getSelectedSubject();
        String question = questionField.getText().trim();
        String op1 = option1Field.getText().trim();
        String op2 = option2Field.getText().trim();
        String op3 = option3Field.getText().trim();
        String op4 = option4Field.getText().trim();
        String correct = correctAnswerField.getText().trim();
        String time = timerField.getText().trim();

        if (!subject.isEmpty() && !question.isEmpty() && !op1.isEmpty() && !op2.isEmpty()
                && !op3.isEmpty() && !op4.isEmpty() && !correct.isEmpty() && !time.isEmpty()) {
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(subject + "_quiz.txt", true))) {
                bw.write(question + "~" + op1 + "~" + op2 + "~" + op3 + "~" + op4 + "~" + correct + "~" + time);
                bw.newLine();
                JOptionPane.showMessageDialog(this, "Question added.");
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Failed to write question.");
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please fill all fields.");
        }
    }

    private void deleteQuestion() {
        String subject = getSelectedSubject();
        String questionToDelete = questionField.getText().trim();

        if (subject.isEmpty() || questionToDelete.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select subject and enter question to delete.");
            return;
        }

        File file = new File(subject + "_quiz.txt");
        if (!file.exists()) {
            JOptionPane.showMessageDialog(this, "Quiz file does not exist.");
            return;
        }

        File temp = new File("temp.txt");
        boolean found = false;
        try (BufferedReader br = new BufferedReader(new FileReader(file));
             BufferedWriter bw = new BufferedWriter(new FileWriter(temp))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("~");
                if (parts.length > 0 && !parts[0].equalsIgnoreCase(questionToDelete)) {
                    bw.write(line);
                    bw.newLine();
                } else if (parts.length > 0 && parts[0].equalsIgnoreCase(questionToDelete)) {
                    found = true;
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error processing file.");
            return;
        }

        if (found) {
            if (file.delete() && temp.renameTo(file)) {
                JOptionPane.showMessageDialog(this, "Question deleted.");
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update file.");
            }
        } else {
            temp.delete();
            JOptionPane.showMessageDialog(this, "Question not found.");
        }
    }

    private void viewStudents() {
        String subject = getSelectedSubject();
        File file = new File("students.txt");

        if (file.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                displayArea.setText("Enrolled Students for " + subject + ":\n");
                String line;
                boolean found = false;
                while ((line = br.readLine()) != null) {
                    String[] parts = line.split(",");
                    if (parts.length >= 3 && parts[2].trim().equalsIgnoreCase(subject)) {
                        displayArea.append(parts[0] + "\n");
                        found = true;
                    }
                }
                if (!found) {
                    displayArea.append("No students enrolled yet.");
                }
            } catch (IOException e) {
                displayArea.setText("Error reading students file.");
            }
        } else {
            displayArea.setText("Student data file not found.");
        }
    }

    private void viewQuestions() {
        String subject = getSelectedSubject();
        File file = new File(subject + "_quiz.txt");

        if (file.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                displayArea.setText("Questions for " + subject + ":\n");
                int count = 1;
                String line;
                while ((line = br.readLine()) != null) {
                    String[] parts = line.split("~");
                    if (parts.length >= 7) {
                        displayArea.append(count++ + ". " + parts[0] + "\n");
                        displayArea.append("   A) " + parts[1] + "\n");
                        displayArea.append("   B) " + parts[2] + "\n");
                        displayArea.append("   C) " + parts[3] + "\n");
                        displayArea.append("   D) " + parts[4] + "\n");
                        displayArea.append("   Answer: " + parts[5] + "\n");
                        displayArea.append("   Timer: " + parts[6] + " sec\n\n");
                    }
                }
            } catch (IOException e) {
                displayArea.setText("Error reading quiz file.");
            }
        } else {
            displayArea.setText("No questions available for this subject.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(TeacherPortal::new);
    }
}
