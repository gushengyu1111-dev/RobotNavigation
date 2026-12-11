import java.util.Random;

public class RandomTest {

    public static void main(String[] args) {

        Random random = new Random();

        int totalRuns = 100;
        int maxSteps = 100;

        int successCount = 0;
        int successfulSteps = 0;

        for (int run = 1; run <= totalRuns; run++) {

            // 每次都从起点出发
            int row = 0;
            int col = 0;

            for (int step = 1; step <= maxSteps; step++) {

                int oldRow = row;
                int oldCol = col;

                // 随机选择：0 上，1 下，2 左，3 右
                int direction = random.nextInt(4);

                if (direction == 0) {
                    row--;
                } else if (direction == 1) {
                    row++;
                } else if (direction == 2) {
                    col--;
                } else {
                    col++;
                }

                // 如果撞到边界或障碍物，回到原位置
                if (row < 0 || row >= 4 ||
                    col < 0 || col >= 4 ||
                    (row == 1 && col == 1)) {

                    row = oldRow;
                    col = oldCol;
                }

                // 到达终点
                if (row == 3 && col == 3) {
                    successCount++;
                    successfulSteps += step;
                    break;
                }
            }
        }

        System.out.println("随机机器人测试结果");
        System.out.println("测试次数：" + totalRuns);
        System.out.println("每次最多步数：" + maxSteps);
        System.out.println("成功次数：" + successCount);
        System.out.println("成功率：" + successCount + "%");

        if (successCount > 0) {
            double averageSteps = (double) successfulSteps / successCount;

            System.out.printf(
                "成功到达时的平均步数：%.2f%n",
                averageSteps
            );
        } else {
            System.out.println("没有成功到达，无法计算平均步数。");
        }
    }
}