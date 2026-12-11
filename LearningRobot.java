
public class LearningRobot {

    public static void main(String[] args) {

        // 地图有 4 行、4 列；每个位置有 4 个可选方向
        double[][][] qTable = new double[4][4][4];

        int row = 0;
        int col = 0;

        System.out.println("机器人的起点：(" + row + ", " + col + ")");
        System.out.println("起点各个方向的分数：");

        System.out.println("上：" + qTable[row][col][0]);
        System.out.println("下：" + qTable[row][col][1]);
        System.out.println("左：" + qTable[row][col][2]);
        System.out.println("右：" + qTable[row][col][3]);
        // 机器人尝试向上走，撞到了边界
        for (int step = 1; step <= 2; step++) {
            System.out.println();
            System.out.println("第 " + step + " 次行动：");
            // 记住这次移动前的位置
            int oldRow = row;
            int oldCol = col;
            // 选择方向：1 表示向下
            int direction;

            if (step == 1) {
                direction = 1; // 第一步向下
            } else {
                direction = 3; // 第二步向右
            }
// 计算机器人想去的位置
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

// 判断新位置是否超出地图
            double reward;

            if (nextRow < 0 || nextRow >= 4 || nextCol < 0 || nextCol >= 4) {
                reward = -2.0;
                System.out.println("撞到地图边界！");
            } else if (nextRow == 1 && nextCol == 1) {
                reward = -2.0;
                System.out.println("撞到障碍物！");
            } else {
                reward = -0.1;
                row = nextRow;
                col = nextCol;
                System.out.println("成功移动到新位置！");
            }

// 更新行动分数
// 学习率：每次用多少新信息更新旧分数
            double learningRate = 0.5;

// 折扣率：未来奖励有多重要
            double discount = 0.9;

// 找到当前位置四个方向中最高的分数
            double bestNextQ = qTable[row][col][0];

            for (int i = 1; i < 4; i++) {
                if (qTable[row][col][i] > bestNextQ) {
                    bestNextQ = qTable[row][col][i];
                }
            }

// 更新出发位置对应的行动分数
            double oldQ = qTable[oldRow][oldCol][direction];

            qTable[oldRow][oldCol][direction]
                    = oldQ + learningRate * (reward + discount * bestNextQ - oldQ);
            System.out.println("这次行动的奖励：" + reward);
            System.out.println("更新后的行动分数：" + qTable[oldRow][oldCol][direction]);
            System.out.println("机器人的当前位置：(" + row + ", " + col + ")");
        }
    }
}
