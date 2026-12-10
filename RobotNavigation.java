import java.util.Scanner;

public class RobotNavigation {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        // 机器人初始位置
        int row = 0;
        int col = 0;

        // 目标位置
        int goalRow = 3;
        int goalCol = 3;

        System.out.println("机器人开始行动！");
        System.out.println("输入 w、a、s、d 控制机器人。");

        while (row != goalRow || col != goalCol) {
            // 显示 4×4 地图
            for (int r = 0; r < 4; r++) {
                for (int c = 0; c < 4; c++) {
                    if (r == row && c == col) {
                    System.out.print("R ");
                } else if (r == goalRow && c == goalCol) {
                    System.out.print("G ");
                } else {
                    System.out.print(". ");
                }
            }
            System.out.println();
        }
            System.out.println();
            System.out.println("当前位置：(" + row + ", " + col + ")");
            System.out.println("目标位置：(" + goalRow + ", " + goalCol + ")");
            System.out.print("请输入方向：");

            String direction = scanner.nextLine();

            if (direction.equals("w")) {
                row--;
            } else if (direction.equals("s")) {
                row++;
            } else if (direction.equals("a")) {
                col--;
            } else if (direction.equals("d")) {
                col++;
            } else {
                System.out.println("无效指令，请输入 w、a、s、d。");
                continue;
            }

            // 限制机器人不能走出地图
            if (row < 0) {
                row = 0;
            } else if (row > 3) {
                row = 3;
            }

            if (col < 0) {
                col = 0;
            } else if (col > 3) {
                col = 3;
            }
        }

        System.out.println();
        System.out.println("恭喜！机器人到达终点！");
        scanner.close();
    }
}