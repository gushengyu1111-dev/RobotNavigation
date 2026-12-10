import java.util.Random;

public class RandomRobot {

    public static void main(String[] args) {

        Random random = new Random();

        // 机器人从左上角出发
        int row = 0;
        int col = 0;

        // 终点和障碍物的位置
        int goalRow = 3;
        int goalCol = 3;
        int wallRow = 1;
        int wallCol = 1;

        int steps = 0;
        int maxSteps = 100;

        System.out.println("机器人开始随机移动！");

        while ((row != goalRow || col != goalCol) && steps < maxSteps) {

            // 保存移动前的位置
            int oldRow = row;
            int oldCol = col;

            // 随机选择一个方向：0、1、2 或 3
            int direction = random.nextInt(4);

            if (direction == 0) {
                row--; // 上
            } else if (direction == 1) {
                row++; // 下
            } else if (direction == 2) {
                col--; // 左
            } else {
                col++; // 右
            }

            // 如果走出地图，就回到原来的位置
            if (row < 0 || row >= 4 || col < 0 || col >= 4) {
                row = oldRow;
                col = oldCol;
            }

            // 如果撞到障碍物，也回到原来的位置
            if (row == wallRow && col == wallCol) {
                row = oldRow;
                col = oldCol;
            }

            steps++;

            System.out.println(
                "第 " + steps + " 步，位置：(" + row + ", " + col + ")"
            );
        }

        if (row == goalRow && col == goalCol) {
            System.out.println("到达终点！总共用了 " + steps + " 步。");
        } else {
            System.out.println("走了 " + maxSteps + " 步，仍然没有到达终点。");
        }
    }
}