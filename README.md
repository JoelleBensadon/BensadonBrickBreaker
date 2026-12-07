
# Bensadon Brick Breaker

## Project Overview

Bensadon Brick Breaker is a Java-based game that allows a human player or an artificial intelligence player to play Brick Breaker.

The main goal of this project was to develop an AI that learns how to play the game using a neural network and a genetic algorithm. Instead of hardcoding the paddle's movements, the AI learns through repeated simulations, selection, crossover, and mutation.

## Technologies Used

- Java 25
- Java Swing
- Gradle
- Neuroph 2.98
- Neural Networks
- Genetic Algorithms
- Git and GitHub

## Game Rules

- The game begins with 50 bricks.
- The player controls a paddle to keep the ball from falling.
- The ball and paddle start at randomized positions.
- The ball launches at a randomized angle.
- The goal is to destroy all 50 bricks.
- The AI loses if it misses the ball.
- The AI also loses if it hits the paddle five consecutive times without destroying a brick.
- Destroying a brick resets the consecutive empty-hit counter.
- There is no limit on total paddle hits.

## Game Modes

The application provides three different game modes:

### Human

Allows the user to control the paddle using the left and right arrow keys.

### Watch AI

Loads the previously trained neural network and allows the user to watch the AI play without retraining.

### Train AI

Trains a new neural network or continues training from a previously saved network.

## Neural Network

I used Neuroph, a Java neural network library, to create a MultiLayerPerceptron with a TANH activation function.

The neural network has the following architecture:

- Input layer: 8 neurons
- First hidden layer: 16 neurons
- Second hidden layer: 8 neurons
- Output layer: 3 neurons

### Inputs

| Input | Description |
|---|---|
| Ball X | Horizontal position of the ball |
| Ball Y | Vertical position of the ball |
| Paddle X | Horizontal position of the paddle |
| Paddle Y | Vertical position of the paddle |
| Ball VX | Horizontal velocity of the ball |
| Ball VY | Vertical velocity of the ball |
| Target Brick X | Horizontal center of the closest remaining brick |
| Target Brick Y | Vertical center of the closest remaining brick |

### Outputs

The neural network produces three outputs:

- Move Left
- Move Right
- Stay

The output with the highest value determines the paddle's next movement.

## Genetic Algorithm

I implemented a genetic algorithm to evolve the neural networks instead of using traditional backpropagation.

The training process consists of:

- 1,000 neural networks per generation
- 30 generations per training session
- 5 randomized games per network per generation
- 50 elite networks preserved per generation
- Tournament selection
- Crossover
- Random mutation
- Adaptive mutation strength

### Training Process

1. Create an initial population of neural networks.
2. Allow each network to play multiple simulated games.
3. Calculate a fitness score for each network.
4. Rank the networks according to their fitness.
5. Preserve the strongest networks.
6. Select parents to produce new networks.
7. Combine and mutate their weights.
8. Repeat the process for the next generation.

Every network within a generation plays the same randomized scenarios to ensure a fair comparison. New scenarios are generated for each generation to help prevent the AI from memorizing a specific game.

## Fitness Function

The fitness function measures how successfully and efficiently each AI plays.

| Action | Fitness Points |
|---|---:|
| Destroy a brick | +1,000 |
| Productive paddle hit | +10 |
| Empty paddle hit | -300 |
| Each elapsed game step | -0.2 |
| Miss the ball | -10,000 |
| Five consecutive empty hits | -5,000 |
| Win the game | +100,000 |

This encourages the AI to destroy bricks, avoid missing the ball, reduce unnecessary paddle hits, and complete the game efficiently.

## Intelligent Brick Targeting

The AI identifies the closest remaining brick by calculating the distance between the ball and each undestroyed brick.

The coordinates of the closest brick are provided to the neural network as additional inputs.

The goal is to allow the AI to learn how to position the paddle strategically and direct the ball toward remaining bricks rather than simply keeping the ball in play.

## Saving and Loading the AI

The best neural network is automatically saved after each completed generation in a file called `trained-ai.dat`.

This file stores the learned neural network weights.

Saving the network allows me to stop training, close the program, and continue evolving the AI during another training session without starting from scratch.

## Project Structure

| Class | Purpose |
|---|---|
| BrickBreaker.java | Main application and game mode selection |
| Game.java | Game logic, collisions, rules, and fitness calculation |
| GamePanel.java | Graphical user interface |
| Ball.java | Ball position, velocity, and movement |
| Paddle.java | Paddle position and movement |
| Brick.java | Individual brick properties |
| AIPlayer.java | Neuroph neural network and AI decisions |
| AITrainer.java | Genetic algorithm and training process |
| AIStorage.java | Saving and loading neural network weights |

The graphical user interface is separated from the game logic. This allows thousands of AI games to be simulated without rendering a graphical interface during training.

## Screenshots

### Main Menu

![Main Menu](media/menu.png)

### AI Gameplay

![AI Gameplay](media/gameplay.png)

### AI Victory

![AI Victory](media/victory.png)

## Video Demonstration

[Watch the AI play Brick Breaker](media/ai-demo.mov)

## How to Run

1. Clone the repository.
2. Open the project in IntelliJ IDEA.
3. Allow Gradle to install the required dependencies.
4. Run `BrickBreaker.java`.
5. Select Human, Watch AI, or Train AI.

### Controls

- Left Arrow: Move paddle left
- Right Arrow: Move paddle right
- R: Restart the game

## Conclusion

This project demonstrates how neural networks and genetic algorithms can be used to develop an AI capable of learning how to play a game.

Throughout development, I experimented with different neural network architectures, fitness functions, mutation strengths, and randomized starting positions to improve the AI's performance.

This project helped me better understand neural networks, genetic algorithms, artificial intelligence, and the importance of separating game logic from the user interface.

## Author

Joelle Bensadon
