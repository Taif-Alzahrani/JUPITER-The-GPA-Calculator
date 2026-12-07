package jupiter;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;

/**
 *
 * @author Taif Alzahrani
 */
public class FeedbackDialog extends JDialog {
    private String userEmail;

    public FeedbackDialog(Frame parent, String email) {
        super(parent, "Feedback", true);
        this.userEmail = email;

        initComponents();
        setLocationRelativeTo(parent);
        applyUser();
    }

    private void initComponents() {
        JLabel label = new JLabel("Please provide your feedback:");
        JTextArea feedbackArea = new JTextArea(5, 20);
        JButton submitButton = new JButton("Submit");
        JButton cancelButton = new JButton("Cancel");

        submitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveFeedback(feedbackArea.getText());
            }
        });

        cancelButton.addActionListener(e -> dispose());

        setLayout(new BorderLayout());
        add(label, BorderLayout.NORTH);
        add(new JScrollPane(feedbackArea), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(submitButton);
        buttonPanel.add(cancelButton);
        add(buttonPanel, BorderLayout.SOUTH);

        pack();
    }

    private void saveFeedback(String feedback) {
        if (feedback.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Feedback cannot be empty!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try (Connection conn = Database.getConnection()) {
            String sql = "INSERT INTO Feedback (user_email, feedback_text) VALUES (?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, userEmail);
            pstmt.setString(2, feedback);
            pstmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "Feedback submitted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error submitting feedback: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void applyUser() {
        Database db = new Database();
        User user = db.getUser(userEmail);
        if (user != null && user.getTheme() != null) {
            Color color = Color.decode(user.getTheme());
            getContentPane().setBackground(color);
        }
    }
}
