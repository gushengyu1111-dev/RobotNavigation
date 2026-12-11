# Robot Navigation with Q-Learning

This is a Java project that explores how a robot can learn to reach a goal while avoiding obstacles.

The project started with a robot that could be controlled by the user. I then added random movement and used Q-learning to train the robot to find a path.

## Features

- Control a robot using keyboard commands.
- Watch a robot move in random directions.
- Train a robot using Q-learning.
- Test the trained robot from different starting positions.
- Use a graphical window to add or remove obstacles.
- Replay a training episode and adjust the playback speed.
- Watch the robot follow its learned route.

## How It Works

The robot moves on a grid. Each position has four possible actions: up, down, left, and right.

During training, the robot receives:

- A positive reward for reaching the goal.
- A penalty for hitting an obstacle or the edge of the map.
- A small penalty for each normal move.

The robot updates a Q-table after each action. Over many training episodes, it uses this table to choose directions that can lead it to the goal.

## Example Results

On a fixed 4×4 map with one obstacle, one training run produced these results:

- The robot reached the goal from all 14 available starting positions.
- The path from the original starting position to the goal took 6 steps.

Results can change between training runs and with different maps. If the map changes, the robot needs to be trained again.

## Files

- `RobotNavigation.java` — manually control the robot.
- `RandomRobot.java` — watch the robot move randomly.
- `RandomTest.java` — test random movement over multiple runs.
- `LearningRobot.java` — practice Q-learning updates.
- `TrainingRobot.java` — train and test the robot.
- `RobotWindow.java` — use the graphical map and replay training.

## How to Run

This project uses Java 21.

1. Download or clone this repository.
2. Open the project folder in VS Code.
3. Open `RobotWindow.java`.
4. Click **Run** above the `main` method.

You can also run it from a terminal inside the project folder:

```bash
javac RobotWindow.java
java RobotWindow
```

## How to Use the Window

1. Click a cell to add or remove an obstacle.
2. Click **开始训练** to train the robot.
3. Choose a training episode and click **播放训练过程** to replay it.
4. Adjust **播放速度** to change the playback speed.
5. Click **播放学习后的路线** to watch the trained robot move.

The start and goal are fixed at opposite corners. If you change the obstacles, train the robot again.

## What I Learned

Through this project, I practiced Java programming and learned the basics of Q-learning, including states, actions, rewards, and exploration.
