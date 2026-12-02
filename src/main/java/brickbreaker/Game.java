package brickbreaker;

import java.util.ArrayList;
import java.util.List;

public class Game {

    Ball ball = new Ball();
    Paddle paddle = new Paddle();
    List<Brick> bricks = new ArrayList<>();

    int score = 0;
    boolean gameOver = false;
    boolean won = false;

    public Game() {
        for (int row = 0; row < 5; row++) {
            for (int col = 0; col < 10; col++) {
                bricks.add(new Brick(
                        30 + col * 75,
                        60 + row * 30,
                        70,
                        25
                ));
            }
        }
    }

    public void update() {
        if (gameOver || won) {
            return;
        }

        ball.move();

        if (ball.x <= 0 || ball.x + ball.size >= 800) {
            ball.dx = -ball.dx;
            ball.x = Math.max(0, Math.min(ball.x, 800 - ball.size));
        }

        if (ball.y <= 0) {
            ball.dy = Math.abs(ball.dy);
            ball.y = 0;
        }

        if (ball.dy > 0 &&
                ball.getBounds().intersects(paddle.getBounds())) {

            double paddleCenter = paddle.x + paddle.width / 2.0;
            double ballCenter = ball.x + ball.size / 2.0;

            double hitPosition = (ballCenter - paddleCenter)
                    / (paddle.width / 2.0);

            hitPosition = Math.max(-1, Math.min(1, hitPosition));

            double angle = Math.toRadians(hitPosition * 30);

            double speed = Math.hypot(ball.dx, ball.dy);

            ball.dx = speed * Math.sin(angle);
            ball.dy = -speed * Math.cos(angle);

            ball.y = paddle.y - ball.size;
        }

        for (Brick brick : bricks) {
            if (!brick.destroyed &&
                    ball.getBounds().intersects(brick.getBounds())) {

                brick.destroyed = true;
                ball.dy = -ball.dy;
                score += 10;
                break;
            }
        }

        if (ball.y > 600) {
            gameOver = true;
        }

        if (score == bricks.size() * 10) {
            won = true;
        }
    }
}