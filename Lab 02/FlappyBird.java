import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;
import javax.imageio.ImageIO;

public class FlappyBird extends JPanel implements ActionListener, KeyListener {

    static final int WIDTH = 360;
    static final int HEIGHT = 640;

    private BufferedImage bgImage;
    private BufferedImage birdImage;
    private BufferedImage topPipeImage;
    private BufferedImage bottomPipeImage;

    // Bird
    private int birdX = 80;
    private double birdY = HEIGHT / 2;
    private int birdWidth = 34;
    private int birdHeight = 24;
    private double velocityY = 0;
    private final double gravity = 0.6;
    private final double jumpStrength = -8;

    // Pipe
    private ArrayList<int[]> pipes;
    private int pipeWidth = 52;
    private int pipeGap = 160;
    private int pipeVelocityX = -2;

    private Timer gameTimer;
    private Timer pipeSpawnTimer;
    private Random random;

    private int score = 0;
    private boolean gameOver = false;
    private boolean gameStarted = false;

    public FlappyBird() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setFocusable(true);
        addKeyListener(this);

        loadImages();

        pipes = new ArrayList<>();
        random = new Random();

        gameTimer = new Timer(20, this);
        pipeSpawnTimer = new Timer(2500, e -> spawnPipe());
    }

    private void loadImages() {
        try {
            String basePath = System.getProperty("user.dir") + File.separator;

            bgImage = ImageIO.read(new File(basePath + "flappybirdbg.png"));
            birdImage = ImageIO.read(new File(basePath + "flappybird.png"));
            topPipeImage = ImageIO.read(new File(basePath + "toppipe.png"));
            bottomPipeImage = ImageIO.read(new File(basePath + "bottompipe.png"));
        } catch (IOException e) {
            e.printStackTrace();
            System.exit(1);
        }
    }

    private void spawnPipe() {
        int minTopHeight = 80;
        int maxTopHeight = HEIGHT - pipeGap - 80;
        int topPipeHeight = random.nextInt(maxTopHeight - minTopHeight + 1) + minTopHeight;

        pipes.add(new int[]{WIDTH, topPipeHeight, 0});
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        // Background
        g2d.drawImage(bgImage, 0, 0, WIDTH, HEIGHT, null);

        for (int[] pipe : pipes) {
            int pipeX = pipe[0];
            int topPipeHeight = pipe[1];

            // Pipe trên (fill từ trên xuống)
            g2d.drawImage(topPipeImage,
                    pipeX,
                    0,
                    pipeWidth,
                    topPipeHeight,
                    null);

            // Pipe dưới (fill từ dưới lên)
            int bottomPipeY = topPipeHeight + pipeGap;
            g2d.drawImage(bottomPipeImage,
                    pipeX,
                    bottomPipeY,
                    pipeWidth,
                    HEIGHT - bottomPipeY,
                    null);
        }

        // Bird
        g2d.drawImage(birdImage, birdX, (int) birdY, birdWidth, birdHeight, null);

        // Score
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 36));
        g2d.drawString(String.valueOf(score), WIDTH / 2 - 10, 50);

        // Start
        if (!gameStarted && !gameOver) {
            g2d.drawString("Press SPACE", 90, HEIGHT / 2);
        }

        // Game Over
        if (gameOver) {
            g2d.setColor(Color.RED);
            g2d.drawString("GAME OVER", 70, HEIGHT / 2);

            g2d.setColor(Color.WHITE);
            g2d.drawString("Score: " + score, 90, HEIGHT / 2 + 40);
            g2d.drawString("Press SPACE", 80, HEIGHT / 2 + 80);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!gameOver && gameStarted) {

            velocityY += gravity;
            birdY += velocityY;

            if (birdY < 0) {
                birdY = 0;
                velocityY = 0;
            }

            for (int i = pipes.size() - 1; i >= 0; i--) {
                int[] pipe = pipes.get(i);
                pipe[0] += pipeVelocityX;

                if (pipe[0] + pipeWidth < 0) {
                    pipes.remove(i);
                    continue;
                }

                if (pipe[2] == 0 && pipe[0] + pipeWidth < birdX) {
                    pipe[2] = 1;
                    score++;
                }

                if (checkCollision(pipe)) {
                    gameOver = true;
                    gameTimer.stop();
                    pipeSpawnTimer.stop();
                }
            }

            if ((int) birdY + birdHeight >= HEIGHT) {
                birdY = HEIGHT - birdHeight;
                gameOver = true;
                gameTimer.stop();
                pipeSpawnTimer.stop();
            }
        }

        repaint();
    }

    private boolean checkCollision(int[] pipe) {
        int pipeX = pipe[0];
        int topPipeHeight = pipe[1];
        int bottomPipeY = topPipeHeight + pipeGap;

        Rectangle birdRect = new Rectangle(birdX, (int) birdY, birdWidth, birdHeight);
        Rectangle topPipeRect = new Rectangle(pipeX, 0, pipeWidth, topPipeHeight);
        Rectangle bottomPipeRect = new Rectangle(pipeX, bottomPipeY, pipeWidth, HEIGHT - bottomPipeY);

        return birdRect.intersects(topPipeRect) || birdRect.intersects(bottomPipeRect);
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_SPACE) {

            if (gameOver) {
                restartGame();
            } else if (!gameStarted) {
                gameStarted = true;
                gameTimer.start();
                pipeSpawnTimer.start();
                spawnPipe();
                velocityY = jumpStrength;
            } else {
                velocityY = jumpStrength;
            }
        }
    }

    private void restartGame() {
        birdY = HEIGHT / 2;
        velocityY = 0;
        pipes.clear();
        score = 0;
        gameOver = false;
        gameStarted = true;

        spawnPipe();
        gameTimer.start();
        pipeSpawnTimer.start();
    }

    @Override public void keyReleased(KeyEvent e) {}
    @Override public void keyTyped(KeyEvent e) {}

    public static void main(String[] args) {
        JFrame frame = new JFrame("Flappy Bird");
        FlappyBird game = new FlappyBird();

        frame.add(game);
        frame.pack();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}