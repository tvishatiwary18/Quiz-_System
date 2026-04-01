import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;

public class QuizPortal extends JFrame {
    private JTextArea questionArea;
    private JTextField answerField;
    private JButton nextBtn;
    private String[] questions;
    private String[] correctAnswers;
    private String[] userAnswers;
    private int currentIndex = 0;
    private int score = 0;

    public QuizPortal(String subject) {
        setTitle("Quiz Portal - " + subject);
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        loadQuestions(subject);
        userAnswers = new String[questions.length];
        correctAnswers = new String[questions.length];
        initComponents();
        setVisible(true);
    }

    private void loadQuestions(String subject) {
        try (BufferedReader br = new BufferedReader(new FileReader(subject + "_questions.txt"))) {
            int count = 0;
            while (br.readLine() != null) count++;
            questions = new String[count];
            correctAnswers = new String[count];

            br.close();
            BufferedReader br2 = new BufferedReader(new FileReader(subject + "_questions.txt"));
            String line;
            int i = 0;
            while ((line = br2.readLine()) != null) {
                String[] parts = line.split("~");
                if (parts.length == 2) {
                    questions[i] = parts[0];
                    correctAnswers[i] = parts[1].trim();
                } else {
                    questions[i] = line;
                    correctAnswers[i] = "";
                }
                i++;
            }
            br2.close();
        } catch (IOException e) {
            e.printStackTrace();
            questions = new String[0];
            correctAnswers = new String[0];
        }
    }

    private void initComponents() {
        questionArea = new JTextArea(10, 40);
        questionArea.setEditable(false);
        questionArea.setLineWrap(true);
        questionArea.setWrapStyleWord(true);

        answerField = new JTextField(30);
        nextBtn = new JButton("Next");

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        panel.add(new JScrollPane(questionArea), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(new JLabel("Your Answer:"));
        bottomPanel.add(answerField);
        bottomPanel.add(nextBtn);

        panel.add(bottomPanel, BorderLayout.SOUTH);

        add(panel);
        showNextQuestion();

        nextBtn.addActionListener(e -> handleNext());
    }

    private void handleNext() {
        if (currentIndex < questions.length) {
            userAnswers[currentIndex] = answerField.getText().trim();
            if (userAnswers[currentIndex].equalsIgnoreCase(correctAnswers[currentIndex])) {
                score++;
            }
            answerField.setText("");
            currentIndex++;
            showNextQuestion();
        } else {
            JOptionPane.showMessageDialog(this, "Quiz completed! You scored: " + score + "/" + questions.length);
            saveAnswers();
            dispose();
        }
    }

    private void showNextQuestion() {
        if (currentIndex < questions.length) {
            questionArea.setText("Q" + (currentIndex + 1) + ": " + questions[currentIndex]);
        } else {
            questionArea.setText("Thank you for participating!");
        }
    }

    private void saveAnswers() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter("quiz_answers.txt", true))) {
            for (int i = 0; i < questions.length; i++) {
                bw.write("Q" + (i + 1) + ": " + questions[i]);
                bw.newLine();
                bw.write("Answer: " + userAnswers[i]);
                bw.newLine();
                bw.write("Correct: " + correctAnswers[i]);
                bw.newLine();
            }
            bw.write("Score: " + score + "/" + questions.length);
            bw.newLine();
            bw.newLine();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        String subject = JOptionPane.showInputDialog("Enter Subject (e.g., Math, Science):");
        if (subject != null && !subject.isEmpty()) {
            SwingUtilities.invokeLater(() -> new QuizPortal(subject));
        }
    }
}
