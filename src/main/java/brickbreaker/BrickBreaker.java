package brickbreaker;

import javax.swing.JFrame;

public class BrickBreaker {

    public void main() {
        JFrame frame = new JFrame("Bensadon Brick Breaker");

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        frame.add(new GamePanel());
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}