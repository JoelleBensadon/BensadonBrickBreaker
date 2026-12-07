package brickbreaker;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Game {

    Ball ball;
    Paddle paddle;

    List<Brick> bricks = new ArrayList<>();

    int score = 0;
    int bricksHit = 0;
    int paddleHits = 0;
    int maxPaddleHits = 5;
    int consecutiveEmptyHits = 0;
    int totalEmptyHits = 0;
    int steps = 0;

    boolean brickHitSincePaddle = false;
    boolean gameOver = false;
    boolean won = false;
    boolean missedBall = false;
    boolean hitLimitReached = false;
    boolean enforceHitLimit;

    public Game() {
        this(false);
    }

    public Game(boolean enforceHitLimit) {
        this(enforceHitLimit, new Random());
    }

    public Game(boolean enforceHitLimit, Random random) {

        this.enforceHitLimit = enforceHitLimit;

        ball = new Ball(random);
        paddle = new Paddle();

        paddle.x = random.nextInt(
                800 - paddle.width + 1
        );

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

        steps++;

        ball.move();

        if (ball.x <= 0 ||
                ball.x + ball.size >= 800) {

            ball.dx = -ball.dx;

            ball.x = Math.max(
                    0,
                    Math.min(ball.x, 800 - ball.size)
            );
        }

        if (ball.y <= 0) {

            ball.dy = Math.abs(ball.dy);
            ball.y = 0;
        }

        if (ball.dy > 0 &&
                ball.getBounds().intersects(
                        paddle.getBounds())) {

            paddleHits++;

            if (brickHitSincePaddle) {

                consecutiveEmptyHits = 0;

            } else {

                consecutiveEmptyHits++;
                totalEmptyHits++;
            }

            brickHitSincePaddle = false;

            if (enforceHitLimit &&
                    consecutiveEmptyHits >= maxPaddleHits) {

                hitLimitReached = true;
                gameOver = true;
                return;
            }

            double paddleCenter =
                    paddle.x + paddle.width / 2.0;

            double ballCenter =
                    ball.x + ball.size / 2.0;

            double hitPosition =
                    (ballCenter - paddleCenter)
                            / (paddle.width / 2.0);

            hitPosition = Math.max(
                    -1,
                    Math.min(1, hitPosition)
            );

            double angle =
                    Math.toRadians(hitPosition * 75);

            double speed =
                    Math.hypot(ball.dx, ball.dy);

            ball.dx = speed * Math.sin(angle);
            ball.dy = -speed * Math.cos(angle);

            ball.y = paddle.y - ball.size;
        }

        for (Brick brick : bricks) {

            if (!brick.destroyed &&
                    ball.getBounds().intersects(
                            brick.getBounds())) {

                brick.destroyed = true;

                ball.dy = -ball.dy;

                bricksHit++;
                score += 10;

                brickHitSincePaddle = true;
                consecutiveEmptyHits = 0;

                break;
            }
        }

        if (ball.y > 600) {

            missedBall = true;
            gameOver = true;
        }

        if (bricksHit == bricks.size()) {

            won = true;
        }
    }

    public double getFitness() {

        double fitness = 0;

        fitness += bricksHit * 1000;

        fitness += (paddleHits - totalEmptyHits) * 10;

        fitness -= totalEmptyHits * 300;

        fitness -= steps * 0.2;

        if (missedBall) {
            fitness -= 10000;
        }

        if (hitLimitReached) {
            fitness -= 5000;
        }

        if (won) {
            fitness += 100000;
        }

        return fitness;
    }
}