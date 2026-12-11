import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class RobotWindow extends JFrame {

    // 地图大小
    private static final int SIZE = 10;

    // 每轮训练最多行动次数
    private static final int MAX_STEPS = 500;

    // 训练轮数
    private static final int EPISODES = 20000;

    // 四个方向：上、下、左、右
    private static final int[] ROW_CHANGE = {-1, 1, 0, 0};
    private static final int[] COL_CHANGE = {0, 0, -1, 1};

    private final boolean[][] walls = new boolean[SIZE][SIZE];
    private final double[][][] qTable = new double[SIZE][SIZE][4];

    // 保存每一轮训练中的位置
    private final List<List<Point>> trainingHistory = new ArrayList<>();

    private final Random random = new Random();

    private final JButton[][] cells = new JButton[SIZE][SIZE];

    private final JButton trainButton = new JButton("开始训练");
    private final JButton playButton = new JButton("播放训练过程");
    private final JButton bestButton = new JButton("播放学习后的路线");
    private final JButton clearButton = new JButton("清空障碍物");

    private final JSpinner episodeSpinner =
        new JSpinner(new SpinnerNumberModel(1, 1, EPISODES, 1));

    // 数字越大，播放越快
    private final JSlider speedSlider = new JSlider(1, 10, 5);

    private final JLabel statusLabel =
        new JLabel("点击格子设置障碍物，然后点击“开始训练”。");

    private Timer playbackTimer;

    private int robotRow = 0;
    private int robotCol = 0;

    public RobotWindow() {
        setTitle("机器人路径学习模拟器");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 950);
        setMinimumSize(new Dimension(650, 650));
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel("机器人路径学习模拟器", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        mainPanel.add(title, BorderLayout.NORTH);

        JPanel gridPanel = new JPanel(new GridLayout(SIZE, SIZE, 3, 3));

        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {

                final int selectedRow = row;
                final int selectedCol = col;

                JButton cell = new JButton();
                cell.setFont(new Font("SansSerif", Font.BOLD, 16));
                cell.setOpaque(true);

                cell.addActionListener(event -> {
                    toggleWall(selectedRow, selectedCol);
                });

                cells[row][col] = cell;
                gridPanel.add(cell);
            }
        }

        mainPanel.add(gridPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.add(trainButton);
        buttonPanel.add(playButton);
        buttonPanel.add(bestButton);
        buttonPanel.add(clearButton);

        JPanel optionsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        optionsPanel.add(new JLabel("查看第"));
        optionsPanel.add(episodeSpinner);
        optionsPanel.add(new JLabel("轮训练"));
        optionsPanel.add(Box.createHorizontalStrut(20));
        optionsPanel.add(new JLabel("播放速度："));
        optionsPanel.add(speedSlider);

        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusPanel.add(statusLabel);

        bottomPanel.add(buttonPanel);
        bottomPanel.add(optionsPanel);
        bottomPanel.add(statusPanel);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);

        trainButton.addActionListener(event -> startTraining());

        playButton.addActionListener(event -> {
            int episode = (Integer) episodeSpinner.getValue();
            playTrainingEpisode(episode);
        });

        bestButton.addActionListener(event -> playLearnedRoute());

        clearButton.addActionListener(event -> clearWalls());

        speedSlider.addChangeListener(event -> {
            if (playbackTimer != null) {
                playbackTimer.setDelay(getPlaybackDelay());
            }
        });

        playButton.setEnabled(false);
        bestButton.setEnabled(false);

        updateGrid();
    }

    // 点击格子，添加或删除障碍物
    private void toggleWall(int row, int col) {

        if (isStart(row, col) || isGoal(row, col)) {
            statusLabel.setText("起点和终点不能设置成障碍物。");
            return;
        }

        stopPlayback();

        walls[row][col] = !walls[row][col];

        // 地图改变后，旧的训练结果不再适用
        resetTraining();

        robotRow = 0;
        robotCol = 0;

        statusLabel.setText("地图已改变，请重新训练。");
        updateGrid();
    }

    private void clearWalls() {

        stopPlayback();

        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                walls[row][col] = false;
            }
        }

        resetTraining();

        robotRow = 0;
        robotCol = 0;

        statusLabel.setText("障碍物已清空，请重新训练。");
        updateGrid();
    }

    private void resetTraining() {

        trainingHistory.clear();

        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                for (int direction = 0; direction < 4; direction++) {
                    qTable[row][col][direction] = 0.0;
                }
            }
        }

        playButton.setEnabled(false);
        bestButton.setEnabled(false);
    }

    private boolean isStart(int row, int col) {
        return row == 0 && col == 0;
    }

    private boolean isGoal(int row, int col) {
        return row == SIZE - 1 && col == SIZE - 1;
    }

    // 检查起点和终点之间是否有路
    private boolean pathExists() {

        boolean[][] visited = new boolean[SIZE][SIZE];
        List<Point> queue = new ArrayList<>();

        queue.add(new Point(0, 0));
        visited[0][0] = true;

        for (int index = 0; index < queue.size(); index++) {

            Point current = queue.get(index);
            int row = current.x;
            int col = current.y;

            if (isGoal(row, col)) {
                return true;
            }

            for (int direction = 0; direction < 4; direction++) {

                int nextRow = row + ROW_CHANGE[direction];
                int nextCol = col + COL_CHANGE[direction];

                if (isValid(nextRow, nextCol) && !visited[nextRow][nextCol]) {
                    visited[nextRow][nextCol] = true;
                    queue.add(new Point(nextRow, nextCol));
                }
            }
        }

        return false;
    }

    private boolean isValid(int row, int col) {
        return row >= 0 && row < SIZE &&
               col >= 0 && col < SIZE &&
               !walls[row][col];
    }

    private void startTraining() {

        stopPlayback();

        if (!pathExists()) {
            statusLabel.setText("障碍物堵住了路线，请留一条到终点的路。");
            return;
        }

        resetTraining();

        setControlsEnabled(false);
        statusLabel.setText("正在训练，请稍等……");

        // 在后台训练，避免窗口卡住
        SwingWorker<Void, Void> worker = new SwingWorker<>() {

            @Override
            protected Void doInBackground() {
                trainRobot();
                return null;
            }

            @Override
            protected void done() {
                setControlsEnabled(true);

                try {
                    get();

                    playButton.setEnabled(true);
                    bestButton.setEnabled(true);

                    robotRow = 0;
                    robotCol = 0;

                    updateGrid();

                    statusLabel.setText(
                        "训练完成！选择训练轮数，或播放学习后的路线。"
                    );
                } catch (Exception ex) {
                    resetTraining();
                    statusLabel.setText("训练失败：" + ex.getMessage());
                }
            }
        };

        worker.execute();
    }

    private void setControlsEnabled(boolean enabled) {

        trainButton.setEnabled(enabled);
        clearButton.setEnabled(enabled);

        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                cells[row][col].setEnabled(enabled);
            }
        }
    }

    private void trainRobot() {

        double learningRate = 0.5;
        double discount = 0.9;
        double explorationRate = 0.2;

        for (int episode = 0; episode < EPISODES; episode++) {

            int row = 0;
            int col = 0;

            List<Point> history = new ArrayList<>();
            history.add(new Point(row, col));

            for (int step = 0; step < MAX_STEPS; step++) {

                int direction;

                // 20% 随机探索，80% 使用当前最高分方向
                if (random.nextDouble() < explorationRate) {
                    direction = random.nextInt(4);
                } else {
                    direction = bestDirection(row, col);
                }

                int nextRow = row + ROW_CHANGE[direction];
                int nextCol = col + COL_CHANGE[direction];

                double reward;

                if (!isValid(nextRow, nextCol)) {
                    reward = -2.0;

                    // 撞墙或碰到边界，留在原地
                    nextRow = row;
                    nextCol = col;

                } else if (isGoal(nextRow, nextCol)) {
                    reward = 10.0;
                } else {
                    reward = -0.1;
                }

                double oldQ = qTable[row][col][direction];

                // 到终点后这一轮结束，没有下一步奖励
                double bestNextQ = 0.0;

                if (!isGoal(nextRow, nextCol)) {
                    bestNextQ = qTable[nextRow][nextCol][
                        bestDirection(nextRow, nextCol)
                    ];
                }

                qTable[row][col][direction] =
                    oldQ + learningRate *
                    (reward + discount * bestNextQ - oldQ);

                row = nextRow;
                col = nextCol;

                history.add(new Point(row, col));

                if (isGoal(row, col)) {
                    break;
                }
            }

            trainingHistory.add(history);
        }
    }

    private int bestDirection(int row, int col) {

        int best = 0;

        for (int direction = 1; direction < 4; direction++) {
            if (qTable[row][col][direction] > qTable[row][col][best]) {
                best = direction;
            }
        }

        return best;
    }

    private void playTrainingEpisode(int episode) {

        if (trainingHistory.isEmpty()) {
            statusLabel.setText("请先训练机器人。");
            return;
        }

        List<Point> history = trainingHistory.get(episode - 1);

        playRoute(history, "第 " + episode + " 轮训练");
    }

    private void playLearnedRoute() {

        if (trainingHistory.isEmpty()) {
            statusLabel.setText("请先训练机器人。");
            return;
        }

        List<Point> route = new ArrayList<>();

        int row = 0;
        int col = 0;

        route.add(new Point(row, col));

        for (int step = 0; step < MAX_STEPS; step++) {

            int direction = bestDirection(row, col);

            int nextRow = row + ROW_CHANGE[direction];
            int nextCol = col + COL_CHANGE[direction];

            if (isValid(nextRow, nextCol)) {
                row = nextRow;
                col = nextCol;
            }

            route.add(new Point(row, col));

            if (isGoal(row, col)) {
                break;
            }
        }

        playRoute(route, "学习后的路线");
    }

    private void playRoute(List<Point> route, String label) {

        stopPlayback();

        Point start = route.get(0);
        robotRow = start.x;
        robotCol = start.y;

        updateGrid();

        final int[] index = {1};

        playbackTimer = new Timer(getPlaybackDelay(), event -> {

            if (index[0] >= route.size()) {
                stopPlayback();

                if (isGoal(robotRow, robotCol)) {
                    statusLabel.setText(
                        label + "：到达终点，共 " + (route.size() - 1) + " 步。"
                    );
                } else {
                    statusLabel.setText(
                        label + "：走了 " + (route.size() - 1) +
                        " 步，未到达终点。"
                    );
                }

                return;
            }

            Point position = route.get(index[0]);

            robotRow = position.x;
            robotCol = position.y;

            statusLabel.setText(label + "：第 " + index[0] + " 步");
            updateGrid();

            index[0]++;
        });

        playbackTimer.start();
    }

    private int getPlaybackDelay() {
        // 滑块越往右，间隔越短
        return 1100 - speedSlider.getValue() * 100;
    }

    private void stopPlayback() {

        if (playbackTimer != null) {
            playbackTimer.stop();
            playbackTimer = null;
        }
    }

    private void updateGrid() {

        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {

                JButton cell = cells[row][col];

                if (row == robotRow && col == robotCol) {
                    cell.setText("机器人");
                    cell.setBackground(new Color(100, 180, 255));
                } else if (walls[row][col]) {
                    cell.setText("障碍物");
                    cell.setBackground(new Color(110, 110, 110));
                } else if (isGoal(row, col)) {
                    cell.setText("终点");
                    cell.setBackground(new Color(130, 220, 150));
                } else if (isStart(row, col)) {
                    cell.setText("起点");
                    cell.setBackground(new Color(180, 220, 255));
                } else {
                    cell.setText("");
                    cell.setBackground(Color.WHITE);
                }
            }
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            RobotWindow window = new RobotWindow();
            window.setVisible(true);
        });
    }
}