
package brickbreaker;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class GamePanel extends JPanel
        implements ActionListener {

    Game game;
    Timer timer;
    AIPlayer aiPlayer;

    boolean leftPressed;
    boolean rightPressed;

    int startingPosition;

    public GamePanel() {
        this(null);
    }

    public GamePanel(AIPlayer aiPlayer) {

        this.aiPlayer = aiPlayer;

        resetGame();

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
                    resetGame();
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

    public void resetGame() {

        game = new Game(aiPlayer != null);

        startingPosition = game.paddle.x;

        leftPressed = false;
        rightPressed = false;
    }

    @Override
    public void addNotify() {

        super.addNotify();
        requestFocusInWindow();
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (!game.gameOver && !game.won) {

            if (aiPlayer != null) {

                aiPlayer.play(game);

            } else {

                if (leftPressed) {
                    game.paddle.moveLeft();
                }

                if (rightPressed) {
                    game.paddle.moveRight();
                }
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

        Brick target = null;

        if (aiPlayer != null &&
                !game.gameOver && !game.won) {

            target = game.targetBrick;

            if (target == null) {
                target = game.findClosestBrick();
            }
        }

        for (Brick brick : game.bricks) {

            if (!brick.destroyed) {

                if (brick == target) {
                    g.setColor(Color.GREEN);
                } else {
                    g.setColor(Color.PINK);
                }

                g.fillRect(
                        brick.x,
                        brick.y,
                        brick.width,
                        brick.height
                );
            }
        }

        g.setColor(Color.WHITE);

        g.setFont(new Font("Arial", Font.BOLD, 15));

        g.drawString(
                "Bricks: " + game.bricksHit
                        + "/" + game.bricks.size(),
                20, 20
        );

        g.drawString(
                "Paddle hits: " + game.paddleHits,
                170, 20
        );

        g.drawString(
                "Fitness: " + (int) game.getFitness(),
                350, 20
        );

        g.drawString(
                aiPlayer == null ? "Human" : "AI",
                700, 20
        );

        g.drawString(
                "Starting paddle X: " + startingPosition,
                20, 42
        );

        g.drawString(
                "Steps: " + game.steps,
                350, 42
        );

        if (aiPlayer != null) {

            if (game.consecutiveEmptyHits >= 3) {
                g.setColor(Color.RED);
            } else {
                g.setColor(Color.WHITE);
            }

            g.drawString(
                    "Empty hits: "
                            + game.consecutiveEmptyHits + "/5",
                    550, 42
            );

            g.setColor(Color.GREEN);

            g.drawString(
                    "Target accuracy: "
                            + String.format(
                            "%.1f%%",
                            game.getTargetAccuracy()
                    ),
                    20, 590
            );

            g.drawString(
                    "Targets hit: " + game.successfulTargets
                            + "/" + (game.successfulTargets
                            + game.failedTargets),
                    300, 590
            );

            g.setColor(Color.WHITE);

            g.drawString(
                    "Completion: "
                            + String.format(
                            "%.1f%%",
                            game.getBrickCompletion()
                    ),
                    550, 590
            );
        }

        if (game.gameOver || game.won) {

            g.setColor(Color.WHITE);

            g.setFont(new Font("Arial", Font.BOLD, 40));

            if (game.won) {

                g.drawString("You Win!", 310, 300);

            } else {

                g.drawString("Game Over", 290, 300);
            }

            g.setFont(new Font("Arial", Font.PLAIN, 20));

            if (game.hitLimitReached) {

                g.drawString(
                        "Five consecutive empty hits",
                        265, 335
                );

            } else if (game.missedBall) {

                g.drawString(
                        "Ball missed the paddle",
                        290, 335
                );
            }

            g.drawString(
                    "Press R to restart",
                    320, 370
            );
        }
    }
}
