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
                if (nextRow < 0 || nextRow >= 4 ||
                    nextCol < 0 || nextCol >= 4 ||
                    (nextRow == 1 && nextCol == 1)) {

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

                qTable[oldRow][oldCol][direction] =
                    oldQ + learningRate * (reward + discount * bestNextQ - oldQ);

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
        System.out.println("训练完成！现在看看机器人会怎么走：");

        int row = 0;
        int col = 0;

        for (int step = 1; step <= 20; step++) {

            // 测试时不随机探索，只选分数最高的方向
            int direction = 0;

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

            if (nextRow >= 0 && nextRow < 4 &&
                nextCol >= 0 && nextCol < 4 &&
                !(nextRow == 1 && nextCol == 1)) {

                row = nextRow;
                col = nextCol;
            }

            System.out.println(
                "第 " + step + " 步，位置：(" + row + ", " + col + ")"
            );

            if (row == 3 && col == 3) {
                System.out.println("到达终点！");
                break;
            }
        }
    }
}