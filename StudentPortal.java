import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

public class StudentPortal extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;

    private JTextField studentIdField;
    private JPasswordField studentPassField;
    private JComboBox<String> subjectComboBox;

    private JLabel questionLabel, timerLabel;
    private JRadioButton[] options;
    private ButtonGroup optionGroup;
    private JButton nextButton;
    private JPanel questionPanel, timerPanel;

    private int currentQuestionIndex = 0;
    private int score = 0;
    private int timeRemaining = 0;
    private Timer quizTimer;
    private Question[] questions = new Question[100];
    private int totalQuestions = 0;
    private int quizTime = 30;
    private String studentName = "";

    public StudentPortal() {
        setTitle("Student Portal");
        setSize(600, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.add(loginPanel(), "Login");
        mainPanel.add(quizPanel(), "Quiz");

        add(mainPanel);
        cardLayout.show(mainPanel, "Login");
    }

    private JPanel loginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        studentIdField = new JTextField(15);
        studentPassField = new JPasswordField(15);
        subjectComboBox = new JComboBox<>(getSubjects());

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Student ID:"), gbc);
        gbc.gridx = 1;
        panel.add(studentIdField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        panel.add(studentPassField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Select Subject:"), gbc);
        gbc.gridx = 1;
        panel.add(subjectComboBox, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton loginBtn = new JButton("Login");
        JButton historyBtn = new JButton("History");

        loginBtn.addActionListener(e -> checkLogin());
        historyBtn.addActionListener(e -> showHistory());

        buttonPanel.add(loginBtn);
        buttonPanel.add(historyBtn);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        panel.add(buttonPanel, gbc);

        return panel;
    }

    private JPanel quizPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        timerLabel = new JLabel("Time left: ");
        timerLabel.setFont(new Font("Arial", Font.BOLD, 18));
        timerPanel = new JPanel();
        timerPanel.add(timerLabel);
        panel.add(timerPanel, BorderLayout.NORTH);

        questionPanel = new JPanel();
        questionPanel.setLayout(new BoxLayout(questionPanel, BoxLayout.Y_AXIS));
        questionLabel = new JLabel();
        questionLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        questionPanel.add(questionLabel);

        options = new JRadioButton[4];
        optionGroup = new ButtonGroup();
        for (int i = 0; i < 4; i++) {
            options[i] = new JRadioButton();
            optionGroup.add(options[i]);
            questionPanel.add(options[i]);
        }

        panel.add(questionPanel, BorderLayout.CENTER);

        nextButton = new JButton("Next");
        nextButton.addActionListener(e -> nextQuestion());
        panel.add(nextButton, BorderLayout.SOUTH);

        return panel;
    }

    private String[] getSubjects() {
        File dir = new File(".");
        File[] files = dir.listFiles((d, name) -> name.endsWith("_quiz.txt"));
        ArrayList<String> subjects = new ArrayList<>();
        if (files != null) {
            for (File file : files) {
                String name = file.getName();
                subjects.add(name.replace("_quiz.txt", ""));
            }
        }
        return subjects.toArray(new String[0]);
    }

    private void checkLogin() {
        String id = studentIdField.getText().trim();
        String pass = new String(studentPassField.getPassword()).trim();
        String selectedSubject = (String) subjectComboBox.getSelectedItem();

        try (BufferedReader br = new BufferedReader(new FileReader("students.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 4 && parts[0].equals(id) && parts[3].equals(pass)) {
                    if (parts[2].equalsIgnoreCase(selectedSubject)) {
                        studentName = parts[1];
                        JOptionPane.showMessageDialog(this, "Welcome " + studentName);
                        startQuiz(selectedSubject);
                        return;
                    } else {
                        JOptionPane.showMessageDialog(this, "Subject does not match the registered subject.");
                        return;
                    }
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error reading students file.");
        }

        JOptionPane.showMessageDialog(this, "Invalid credentials.");
    }

    private void startQuiz(String subject) {
        loadQuestions(subject.toLowerCase());
        if (totalQuestions == 0) {
            JOptionPane.showMessageDialog(this, "No valid questions found for subject: " + subject);
            return;
        }
        currentQuestionIndex = 0;
        score = 0;
        loadQuestion(currentQuestionIndex);
        startTimer();
        cardLayout.show(mainPanel, "Quiz");
    }

    private void loadQuestions(String subjectName) {
        String filename = subjectName + "_quiz.txt";
        totalQuestions = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null && totalQuestions < 100) {
                String[] parts = line.split("~");
                if (parts.length < 7) continue;

                String questionText = parts[0];
                String opt1 = parts[1];
                String opt2 = parts[2];
                String opt3 = parts[3];
                String opt4 = parts[4];
                String correctAnswer = parts[5];
                int time = Integer.parseInt(parts[6]);

                questions[totalQuestions++] = new Question(questionText, opt1, opt2, opt3, opt4, correctAnswer);
                quizTime = time;
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error reading file: " + filename);
        }
    }

    private void loadQuestion(int index) {
        if (index < totalQuestions) {
            Question q = questions[index];
            questionLabel.setText((index + 1) + ". " + q.question);
            options[0].setText(q.option1);
            options[1].setText(q.option2);
            options[2].setText(q.option3);
            options[3].setText(q.option4);
            optionGroup.clearSelection();
            timeRemaining = quizTime;
            timerLabel.setText("Time left: " + timeRemaining + " sec");
        }
    }

    private void startTimer() {
        quizTimer = new Timer(1000, e -> {
            timeRemaining--;
            timerLabel.setText("Time left: " + timeRemaining + " sec");
            if (timeRemaining <= 0) {
                nextQuestion();
            }
        });
        quizTimer.start();
    }

    private void stopTimer() {
        if (quizTimer != null) {
            quizTimer.stop();
        }
    }

    private void nextQuestion() {
        String selectedAnswer = null;
        for (JRadioButton option : options) {
            if (option.isSelected()) {
                selectedAnswer = option.getText();
                break;
            }
        }

        if (selectedAnswer != null && selectedAnswer.equals(questions[currentQuestionIndex].answer)) {
            score++;
        }

        currentQuestionIndex++;

        if (currentQuestionIndex < totalQuestions) {
            loadQuestion(currentQuestionIndex);
        } else {
            stopTimer();
            saveScore((String) subjectComboBox.getSelectedItem());
            showResult();
        }
    }

    private void showResult() {
        JOptionPane.showMessageDialog(this, "Quiz Over! Your Score: " + score + "/" + totalQuestions);
        dispose();
    }

    private void saveScore(String subject) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter("student_scores.txt", true))) {
            String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
            String id = studentIdField.getText().trim();
            bw.write(id + "," + studentName + "," + subject + "," + score + "," + totalQuestions + "," + timestamp);
            bw.newLine();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving score.");
        }
    }

    private void showHistory() {
        String id = studentIdField.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter your Student ID first.");
            return;
        }

        String[] columns = {"Subject", "Score", "Total", "Date"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);

        try (BufferedReader br = new BufferedReader(new FileReader("student_scores.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 6 && parts[0].equals(id)) {
                    model.addRow(new Object[]{parts[2], parts[3], parts[4], parts[5]});
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error reading history.");
            return;
        }

        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        JOptionPane.showMessageDialog(this, scrollPane, "Quiz History", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StudentPortal().setVisible(true));
    }

    static class Question {
        String question, option1, option2, option3, option4, answer;

        public Question(String question, String option1, String option2, String option3, String option4, String answer) {
            this.question = question;
            this.option1 = option1;
            this.option2 = option2;
            this.option3 = option3;
            this.option4 = option4;
            this.answer = answer;
        }
    }
}
