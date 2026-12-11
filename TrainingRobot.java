
import java.util.Random;

public class TrainingRobot {

    public static void main(String[] args) {

        Random random = new Random();

        // 每个位置的四个方向：上、下、左、右
        double[][][] qTable = new double[4][4][4];

        double learningRate = 0.5;
        double discount = 0.9;

        // 探索概率：20% 的时候随机选择方向
        double explorationRate = 0.2;

        int episodes = 2000;

        for (int episode = 1; episode <= episodes; episode++) {

            // 每一轮都从起点重新出发
            int row = 0;
            int col = 0;

            // 每轮最多走 100 步，防止一直走不出去
            for (int step = 1; step <= 100; step++) {

                int oldRow = row;
                int oldCol = col;

                int direction;

                if (random.nextDouble() < explorationRate) {
                    // 探索：随机选方向
                    direction = random.nextInt(4);
                } else {
                    // 利用：选择目前分数最高的方向
                    direction = 0;

                    for (int i = 1; i < 4; i++) {
                        if (qTable[row][col][i] > qTable[row][col][direction]) {
                            direction = i;
                        }
                    }
                }

                int nextRow = row;
                int nextCol = col;

                if (direction == 0) {
                    nextRow--; // 上
                } else if (direction == 1) {
                    nextRow++; // 下
                } else if (direction == 2) {
                    nextCol--; // 左
                } else {
                    nextCol++; // 右
                }

                double reward;

                // 检查边界和障碍物
                if (nextRow < 0 || nextRow >= 4
                        || nextCol < 0 || nextCol >= 4
                        || (nextRow == 1 && nextCol == 1)) {

                    reward = -2.0;

                    // 不能移动，保持原位置
                    nextRow = row;
                    nextCol = col;

                } else if (nextRow == 3 && nextCol == 3) {
                    // 到达终点
                    reward = 10.0;
                } else {
                    // 普通移动
                    reward = -0.1;
                }

                // 计算下一个位置最高的 Q 值
                double bestNextQ = qTable[nextRow][nextCol][0];

                for (int i = 1; i < 4; i++) {
                    if (qTable[nextRow][nextCol][i] > bestNextQ) {
                        bestNextQ = qTable[nextRow][nextCol][i];
                    }
                }

                double oldQ = qTable[oldRow][oldCol][direction];

                qTable[oldRow][oldCol][direction]
                        = oldQ + learningRate * (reward + discount * bestNextQ - oldQ);

                row = nextRow;
                col = nextCol;

                if (row == 3 && col == 3) {
                    break;
                }
            }

            // 每训练 500 轮报告一次
            if (episode % 500 == 0) {
                System.out.println("已完成训练：" + episode + " 轮");
            }
        }

        System.out.println();
        System.out.println();
System.out.println("训练完成！开始测试所有起点：");

int successCount = 0;
int totalStarts = 0;

for (int startRow = 0; startRow < 4; startRow++) {
    for (int startCol = 0; startCol < 4; startCol++) {

        // 跳过障碍物和终点
        if ((startRow == 1 && startCol == 1) ||
            (startRow == 3 && startCol == 3)) {
            continue;
        }

        totalStarts++;

        int row = startRow;
        int col = startCol;
        boolean reachedGoal = false;
        int stepsTaken = 0;

        // 每个起点最多尝试 100 步
        for (int step = 1; step <= 100; step++) {

            int direction = 0;

            // 选择 Q 值最高的方向
            for (int i = 1; i < 4; i++) {
                if (qTable[row][col][i] > qTable[row][col][direction]) {
                    direction = i;
                }
            }

            int nextRow = row;
            int nextCol = col;

            if (direction == 0) {
                nextRow--;
            } else if (direction == 1) {
                nextRow++;
            } else if (direction == 2) {
                nextCol--;
            } else {
                nextCol++;
            }

            // 遇到边界或障碍物时，保持原位
            if (nextRow >= 0 && nextRow < 4 &&
                nextCol >= 0 && nextCol < 4 &&
                !(nextRow == 1 && nextCol == 1)) {

                row = nextRow;
                col = nextCol;
            }

            stepsTaken = step;

            if (row == 3 && col == 3) {
                reachedGoal = true;
                break;
            }
        }

        if (reachedGoal) {
            successCount++;
            System.out.println(
                "起点 (" + startRow + ", " + startCol +
                ")：成功，用了 " + stepsTaken + " 步"
            );
        } else {
            System.out.println(
                "起点 (" + startRow + ", " + startCol +
                ")：失败，100 步内未到达"
            );
        }
    }
}

System.out.println();
System.out.println("成功的起点：" + successCount + " / " + totalStarts);

    }
}