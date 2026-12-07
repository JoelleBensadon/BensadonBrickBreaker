package brickbreaker;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Comparator;

class AITrainer {

    int populationSize = 1000;
    int generations = 30;
    int eliteCount = 50;

    int gamesPerPlayer = 5;
    int maxSteps = 20000;

    Random random = new Random();

    AIStorage storage = new AIStorage();

    public AIPlayer train() {

        List<AIPlayer> population =
                new ArrayList<>();

        long[] validationSeeds = createSeeds(20);

        AIPlayer bestOverall = null;

        double bestOverallFitness =
                -Double.MAX_VALUE;

        if (storage.exists()) {

            System.out.println(
                    "Continuing previous AI training..."
            );

            AIPlayer savedPlayer = storage.load();

            evaluate(savedPlayer, validationSeeds);

            bestOverall = savedPlayer.copy();
            bestOverallFitness = savedPlayer.fitness;

            population.add(savedPlayer);

            while (population.size() < 950) {

                AIPlayer child = savedPlayer.copy();

                child.mutate(0.2);

                population.add(child);
            }

        } else {

            System.out.println(
                    "Creating a new AI population..."
            );
        }

        while (population.size() < populationSize) {

            population.add(new AIPlayer());
        }

        for (int generation = 0;
             generation < generations;
             generation++) {

            long[] trainingSeeds =
                    createSeeds(gamesPerPlayer);

            double totalFitness = 0;

            for (AIPlayer player : population) {

                evaluate(player, trainingSeeds);

                totalFitness += player.fitness;
            }

            population.sort(
                    Comparator.comparingDouble(
                            (AIPlayer player) ->
                                    player.fitness
                    ).reversed()
            );

            AIPlayer bestPlayer =
                    population.getFirst();

            System.out.println(
                    "Generation " + (generation + 1)
                            + "/" + generations
            );

            System.out.printf(
                    "Best fitness: %.2f%n",
                    bestPlayer.fitness
            );

            System.out.printf(
                    "Average fitness: %.2f%n",
                    totalFitness / populationSize
            );

            printResults(bestPlayer, gamesPerPlayer);

            for (int i = 0; i < 5; i++) {

                AIPlayer candidate =
                        population.get(i).copy();

                evaluate(candidate, validationSeeds);

                if (candidate.fitness >
                        bestOverallFitness) {

                    bestOverallFitness =
                            candidate.fitness;

                    bestOverall = candidate;
                }
            }

            storage.save(bestOverall);

            System.out.printf(
                    "Best validation fitness: %.2f%n",
                    bestOverallFitness
            );

            System.out.println(
                    "------------------------------"
            );

            if (generation == generations - 1) {
                break;
            }

            List<AIPlayer> nextGeneration =
                    new ArrayList<>();

            for (int i = 0; i < eliteCount; i++) {

                nextGeneration.add(population.get(i));
            }

            double mutationStrength =
                    0.6 - 0.5 *
                            generation / (generations - 1.0);

            while (nextGeneration.size()
                    < populationSize - 50) {

                AIPlayer parentOne =
                        selectParent(population);

                AIPlayer child;

                if (random.nextDouble() < 0.5) {

                    child = parentOne.copy();

                } else {

                    AIPlayer parentTwo =
                            selectParent(population);

                    child = parentOne.crossover(
                            parentTwo
                    );
                }

                child.mutate(mutationStrength);

                nextGeneration.add(child);
            }

            while (nextGeneration.size()
                    < populationSize) {

                nextGeneration.add(new AIPlayer());
            }

            population = nextGeneration;
        }

        System.out.println("Final testing:");

        long[] testSeeds = createSeeds(100);

        evaluate(bestOverall, testSeeds);

        printResults(bestOverall, testSeeds.length);

        storage.save(bestOverall);

        return bestOverall;
    }

    public long[] createSeeds(int count) {

        long[] seeds = new long[count];

        for (int i = 0; i < count; i++) {

            seeds[i] = random.nextLong();
        }

        return seeds;
    }

    public AIPlayer selectParent(
            List<AIPlayer> population) {

        AIPlayer best = null;

        for (int i = 0; i < 5; i++) {

            AIPlayer candidate = population.get(
                    random.nextInt(population.size())
            );

            if (best == null ||
                    candidate.fitness > best.fitness) {

                best = candidate;
            }
        }

        return best;
    }

    public void evaluate(
            AIPlayer player,
            long[] seeds) {

        double totalFitness = 0;

        int totalBricks = 0;
        int totalPaddleHits = 0;
        int totalEmptyHits = 0;

        long winningSteps = 0;

        int wins = 0;
        int misses = 0;
        int emptyHitLosses = 0;
        int timeouts = 0;

        for (long seed : seeds) {

            Game game = new Game(
                    true,
                    new Random(seed)
            );

            while (!game.gameOver &&
                    !game.won &&
                    game.steps < maxSteps) {

                player.play(game);
                game.update();
            }

            totalFitness += game.getFitness();

            totalBricks += game.bricksHit;

            totalPaddleHits += game.paddleHits;

            totalEmptyHits += game.totalEmptyHits;

            if (game.won) {

                wins++;
                winningSteps += game.steps;

            } else if (game.missedBall) {

                misses++;

            } else if (game.hitLimitReached) {

                emptyHitLosses++;

            } else {

                timeouts++;
                totalFitness -= 5000;
            }
        }

        player.fitness =
                totalFitness / seeds.length;

        player.averageBricks =
                (double) totalBricks / seeds.length;

        player.averagePaddleHits =
                (double) totalPaddleHits / seeds.length;

        player.averageEmptyHits =
                (double) totalEmptyHits / seeds.length;

        player.averageWinningSteps =
                wins == 0
                        ? 0
                        : (double) winningSteps / wins;

        player.wins = wins;
        player.misses = misses;
        player.emptyHitLosses = emptyHitLosses;
        player.timeouts = timeouts;
    }

    public void printResults(
            AIPlayer player,
            int games) {

        System.out.printf(
                "Average bricks: %.2f/50%n",
                player.averageBricks
        );

        System.out.printf(
                "Average paddle hits: %.2f%n",
                player.averagePaddleHits
        );

        System.out.printf(
                "Average empty hits: %.2f%n",
                player.averageEmptyHits
        );

        System.out.println(
                "Missed balls: "
                        + player.misses + "/" + games
        );

        System.out.println(
                "Empty hit losses: "
                        + player.emptyHitLosses
                        + "/" + games
        );

        System.out.println(
                "Timeouts: "
                        + player.timeouts + "/" + games
        );

        System.out.println(
                "Wins: "
                        + player.wins + "/" + games
        );

        System.out.printf(
                "Win rate: %.2f%%%n",
                player.wins * 100.0 / games
        );

        if (player.wins > 0) {

            System.out.printf(
                    "Average winning steps: %.2f%n",
                    player.averageWinningSteps
            );

            System.out.printf(
                    "Average winning game time: %.2f seconds%n",
                    player.averageWinningSteps * 0.01
            );
        }
    }
}