package brickbreaker;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class GamePanel extends JPanel implements ActionListener {

    Game game = new Game();
    Timer timer;

    boolean leftPressed;
    boolean rightPressed;

    public GamePanel() {

        setPreferredSize(new Dimension(800, 600));
        setBackground(Color.BLACK);
        setFocusable(true);

        addKeyListener(new KeyAdapter() {

            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_LEFT) {
                    leftPressed = true;
                }

                if (e.getKeyCode() == KeyEvent.VK_RIGHT) {
                    rightPressed = true;
                }

                if (e.getKeyCode() == KeyEvent.VK_R) {
                    game = new Game();
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_LEFT) {
                    leftPressed = false;
                }

                if (e.getKeyCode() == KeyEvent.VK_RIGHT) {
                    rightPressed = false;
                }
            }
        });

        timer = new Timer(10, this);
        timer.start();
    }

    @Override
    public void addNotify() {
        super.addNotify();
        requestFocusInWindow();
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (!game.gameOver && !game.won) {

            if (leftPressed) {
                game.paddle.moveLeft();
            }

            if (rightPressed) {
                game.paddle.moveRight();
            }

            game.update();
        }

        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        g.setColor(Color.WHITE);
        g.fillOval(
                (int) game.ball.x,
                (int) game.ball.y,
                game.ball.size,
                game.ball.size
        );

        g.setColor(Color.CYAN);
        g.fillRect(
                game.paddle.x,
                game.paddle.y,
                game.paddle.width,
                game.paddle.height
        );

        for (Brick brick : game.bricks) {
            if (!brick.destroyed) {

                g.setColor(Color.PINK);
                g.fillRect(
                        brick.x,
                        brick.y,
                        brick.width,
                        brick.height
                );
            }
        }

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 18));
        g.drawString("Score: " + game.score, 20, 30);

        if (game.gameOver || game.won) {

            g.setFont(new Font("Arial", Font.BOLD, 40));

            if (game.won) {
                g.drawString("You Win!", 310, 300);
            } else {
                g.drawString("Game Over", 290, 300);
            }

            g.setFont(new Font("Arial", Font.PLAIN, 20));
            g.drawString("Press R to restart", 320, 340);
        }
    }
}