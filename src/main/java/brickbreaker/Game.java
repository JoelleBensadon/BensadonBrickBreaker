
package brickbreaker;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class Game {

    Ball ball;
    Paddle paddle;
    List<Brick> bricks = new ArrayList<>();

    int minBricks = 20;
    int maxBricks = 50;
    int brickGap = 5;

    int score = 0;
    int bricksHit = 0;
    int paddleHits = 0;
    int maxPaddleHits = 5;
    int consecutiveEmptyHits = 0;
    int totalEmptyHits = 0;
    int steps = 0;

    int targetAttempts = 0;
    int successfulTargets = 0;
    int failedTargets = 0;

    double totalAimError = 0;

    Brick targetBrick;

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

        paddle.x = random.nextInt(800 - paddle.width + 1);

        generateBricks(random);
    }

    public void generateBricks(Random random) {

        int numberOfBricks = minBricks
                + random.nextInt(maxBricks - minBricks + 1);

        int brickWidth = 70;
        int brickHeight = 25;

        bricks.clear();

        int attempts = 0;

        while (bricks.size() < numberOfBricks
                && attempts < 2000) {

            attempts++;

            int x = 10 + random.nextInt(711);
            int y = 60 + random.nextInt(196);

            Brick newBrick = new Brick(
                    x, y, brickWidth, brickHeight
            );

            if (!overlapsExistingBrick(newBrick)) {
                bricks.add(newBrick);
            }
        }

        if (bricks.size() < numberOfBricks) {

            bricks.clear();

            List<Brick> availablePositions = new ArrayList<>();

            for (int row = 0; row < 6; row++) {
                for (int col = 0; col < 10; col++) {

                    int x = 10 + col * 78
                            + random.nextInt(4);

                    int y = 60 + row * 35
                            + random.nextInt(6);

                    availablePositions.add(
                            new Brick(x, y, brickWidth, brickHeight)
                    );
                }
            }

            Collections.shuffle(availablePositions, random);

            for (int i = 0; i < numberOfBricks; i++) {
                bricks.add(availablePositions.get(i));
            }
        }
    }

    public boolean overlapsExistingBrick(Brick newBrick) {

        Rectangle newBounds = new Rectangle(
                newBrick.x - brickGap,
                newBrick.y - brickGap,
                newBrick.width + brickGap * 2,
                newBrick.height + brickGap * 2
        );

        for (Brick brick : bricks) {

            if (newBounds.intersects(brick.getBounds())) {
                return true;
            }
        }

        return false;
    }

    public Brick findClosestBrick() {

        Brick closest = null;
        double shortestDistance = Double.MAX_VALUE;

        double ballX = ball.x + ball.size / 2.0;
        double ballY = ball.y + ball.size / 2.0;

        for (Brick brick : bricks) {

            if (!brick.destroyed) {

                double brickX = brick.x + brick.width / 2.0;
                double brickY = brick.y + brick.height / 2.0;

                double distance = Math.hypot(
                        brickX - ballX,
                        brickY - ballY
                );

                if (distance < shortestDistance) {
                    shortestDistance = distance;
                    closest = brick;
                }
            }
        }

        return closest;
    }

    public double calculateTargetAngle(Brick brick) {

        double ballX = ball.x + ball.size / 2.0;
        double ballY = ball.y + ball.size / 2.0;

        double brickX = brick.x + brick.width / 2.0;
        double brickY = brick.y + brick.height / 2.0;

        return Math.atan2(
                brickX - ballX,
                ballY - brickY
        );
    }

    public double getTargetAccuracy() {

        int completedAttempts =
                successfulTargets + failedTargets;

        if (completedAttempts == 0) {
            return 0;
        }

        return successfulTargets * 100.0
                / completedAttempts;
    }

    public double getBrickCompletion() {

        return bricksHit * 100.0 / bricks.size();
    }

    public void update() {

        if (gameOver || won) {
            return;
        }

        steps++;
        ball.move();

        if (ball.x <= 0 || ball.x + ball.size >= 800) {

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
                ball.getBounds().intersects(paddle.getBounds())) {

            paddleHits++;

            if (targetBrick != null) {
                failedTargets++;
                targetBrick = null;
            }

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

            double angle = Math.toRadians(hitPosition * 75);

            double speed = Math.hypot(ball.dx, ball.dy);

            ball.y = paddle.y - ball.size;

            targetBrick = findClosestBrick();

            if (targetBrick != null) {

                targetAttempts++;

                double idealAngle =
                        calculateTargetAngle(targetBrick);

                totalAimError += Math.abs(angle - idealAngle);
            }

            ball.dx = speed * Math.sin(angle);
            ball.dy = -speed * Math.cos(angle);
        }

        for (Brick brick : bricks) {

            if (!brick.destroyed &&
                    ball.getBounds().intersects(brick.getBounds())) {

                brick.destroyed = true;
                ball.dy = -ball.dy;

                bricksHit++;
                score += 10;

                brickHitSincePaddle = true;
                consecutiveEmptyHits = 0;

                if (targetBrick != null) {

                    if (brick == targetBrick) {
                        successfulTargets++;
                    } else {
                        failedTargets++;
                    }

                    targetBrick = null;
                }

                break;
            }
        }

        if (ball.y > 600) {

            if (targetBrick != null) {
                failedTargets++;
                targetBrick = null;
            }

            missedBall = true;
            gameOver = true;
        }

        if (bricksHit == bricks.size()) {
            won = true;
        }
    }

    public double getFitness() {

        double fitness = 0;

        fitness += getBrickCompletion() * 500;

        fitness += (paddleHits - totalEmptyHits) * 10;

        int completedTargets =
                successfulTargets + failedTargets;

        if (completedTargets > 0) {

            double targetReward =
                    (successfulTargets * 3000.0
                            - failedTargets * 1500.0)
                            / completedTargets;

            fitness += targetReward * 20;
        }

        if (targetAttempts > 0) {

            double averageAimError =
                    totalAimError / targetAttempts;

            fitness -= averageAimError * 1000;
        }

        fitness -= totalEmptyHits * 300;
        fitness -= steps * 0.2;

        if (missedBall) {
            fitness -= 50000;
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
