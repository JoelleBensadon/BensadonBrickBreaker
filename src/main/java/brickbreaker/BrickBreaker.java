package brickbreaker;

import javax.swing.JFrame;
import javax.swing.JOptionPane;

public class BrickBreaker {

    public void main() {

        AIStorage storage = new AIStorage();

        String[] options = {
                "Human",
                "Watch AI",
                "Train AI"
        };

        int choice = JOptionPane.showOptionDialog(
                null,
                "Choose a game mode",
                "Bensadon Brick Breaker",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]
        );

        if (choice == -1) {
            return;
        }

        GamePanel panel;

        if (choice == 0) {

            panel = new GamePanel();

        } else if (choice == 1) {

            if (!storage.exists()) {

                JOptionPane.showMessageDialog(
                        null,
                        "No saved AI found. Train the AI first."
                );

                return;
            }

            AIPlayer player = storage.load();

            panel = new GamePanel(player);

        } else {

            System.out.println("Training AI...");

            AITrainer trainer = new AITrainer();

            AIPlayer player = trainer.train();

            System.out.println("Training complete!");

            panel = new GamePanel(player);
        }

        JFrame frame = new JFrame(
                "Bensadon Brick Breaker"
        );

        frame.setDefaultCloseOperation(
                JFrame.EXIT_ON_CLOSE
        );

        frame.setResizable(false);
        frame.add(panel);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}