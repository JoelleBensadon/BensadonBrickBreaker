
# Bensadon Brick Breaker

## Project Overview

Bensadon Brick Breaker is a Java game that allows a human player or an AI player to control a paddle and destroy bricks by bouncing a ball.

The AI uses a neural network and a genetic algorithm to improve its performance over multiple generations.

## Technologies Used

- Java
- Java Swing
- Gradle
- Neuroph
- Neural Networks
- Genetic Algorithm

## Game Modes

- **Human:** Control the paddle using the left and right arrow keys.
- **Watch AI:** Watch the trained AI play the game.
- **Train AI:** Continue training the neural network using a genetic algorithm.

Press R to restart the game.

## Randomized Game Layout

Every game starts with a different layout.

- Random number of bricks between 20 and 50.
- Randomized brick positions.
- Bricks cannot overlap.
- Random starting ball position and direction.
- Random starting paddle position.

This prevents the AI from simply memorizing one game layout.

## AI Targeting

The AI attempts to aim the ball toward the closest remaining brick.

The green brick represents the current target, while the pink bricks represent the other remaining bricks.

The game tracks:

- Successful targets
- Failed targets
- Targeting accuracy
- Average aiming error
- Bricks destroyed
- Paddle hits
- Consecutive empty hits
- Win rate

The AI loses if it misses the ball or reaches five consecutive empty paddle hits without destroying a brick.

## Neural Network

The neural network was created using Neuroph's MultiLayerPerceptron with the TANH activation function.

### Architecture

- 8 input neurons
- 16 neurons in the first hidden layer
- 8 neurons in the second hidden layer
- 3 output neurons

### Inputs

1. Ball X position
2. Ball Y position
3. Paddle X position
4. Paddle Y position
5. Ball X velocity
6. Ball Y velocity
7. Closest brick X position
8. Closest brick Y position

### Outputs

1. Move left
2. Move right
3. Stay in place

## Genetic Algorithm

The AI learns through a genetic algorithm rather than backpropagation.

The strongest neural networks are selected based on their fitness scores. New networks are created through crossover and mutation.

### Training Configuration

| Setting | Value |
|---|---|
| Population size | 1,000 |
| Generations | 30 |
| Games per network | 5 |
| Elite networks | 50 |
| Mutation probability per weight | 15% |
| Maximum steps per game | 20,000 |
| Validation games | 20 |
| Final testing games | 100 |

## Fitness Function

The fitness function rewards the AI for winning, destroying bricks, accurately hitting targets, and completing games efficiently.

| Behavior | Fitness |
|---|---|
| Winning | +100,000 |
| Brick completion | Up to +50,000 |
| Targeting accuracy | Up to +60,000 |
| Productive paddle hit | +10 |
| Average aiming error | -1,000 per radian |
| Empty paddle hit | -300 |
| Each game step | -0.2 |
| Missing the ball | -50,000 |
| Five consecutive empty hits | -5,000 |
| Training timeout | -5,000 |

Targeting rewards are normalized by the number of completed targeting attempts. Brick completion is calculated as a percentage because each game contains a different number of bricks.

## Saving and Continuing Training

The best validated neural network weights are saved in `trained-ai.dat`.

When training is started again, the program loads the saved weights and continues improving the AI instead of starting from scratch.

## Project Structure

- `BrickBreaker.java` - Main application and game mode selection
- `Game.java` - Game logic, randomized layouts, collisions, and fitness function
- `GamePanel.java` - Graphical interface
- `Ball.java` - Ball movement
- `Paddle.java` - Paddle movement
- `Brick.java` - Brick properties
- `AIPlayer.java` - Neural network and AI decisions
- `AITrainer.java` - Genetic algorithm and training statistics
- `AIStorage.java` - Saving and loading trained network weights

## Screenshots

### Game Menu

![Game Menu](media/menu.png)

### Gameplay

![Gameplay](media/gameplay.png)

### Victory

![Victory](media/victory.png)

## AI Targeting Demonstration

The following video demonstrates the trained AI playing with randomized brick positions and aiming toward the green target bricks.

The targeting statistics at the bottom of the game window show how accurately the AI hits its intended targets.

[Watch the AI Targeting Demonstration](media/ai-targeting-demo.mov)

https://github.com/user-attachments/assets/8c655be0-13ea-44d6-aae9-508e56f1e617



## How to Run

1. Clone the repository.
2. Open the project in IntelliJ IDEA.
3. Load the Gradle dependencies.
4. Run `BrickBreaker.java`.
5. Select Human, Watch AI, or Train AI.

## Author

Joelle Bensadon
