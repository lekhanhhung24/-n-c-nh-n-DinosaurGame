import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

public class DinosaurGame extends JPanel implements ActionListener, KeyListener {
    private static final int WIDTH = 800;
    private static final int HEIGHT = 300;
    private static final int GROUND = 250;
    private static final int DINO_SIZE = 30;
    private static final int CACTUS_WIDTH = 20;
    private static final int CACTUS_HEIGHT = 40;
    
    private Timer timer;
    private int dinoX = 50;
    private int dinoY = GROUND;
    private int dinoVelocity = 0;
    private boolean isJumping = false;
    private boolean isGameOver = false;
    private int score = 0;
    private int gameSpeed = 10;
    
    private ArrayList<Rectangle> obstacles;
    private Random random;
    
    public DinosaurGame() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(Color.WHITE);
        setFocusable(true);
        addKeyListener(this);
        
        obstacles = new ArrayList<>();
        random = new Random();
        
        timer = new Timer(20, this);
        timer.start();
        
        // Tạo chướng ngại vật đầu tiên
        spawnObstacle();
    }
    
    private void spawnObstacle() {
        int x = WIDTH;
        int height = CACTUS_HEIGHT + random.nextInt(20);
        obstacles.add(new Rectangle(x, GROUND - height + 1, CACTUS_WIDTH, height));
    }
    
    private void jump() {
        if (!isJumping) {
            dinoVelocity = -15;
            isJumping = true;
        }
    }
    
    private void updateDino() {
        if (isJumping) {
            dinoY += dinoVelocity;
            dinoVelocity += 1; // Gravity
            
            if (dinoY >= GROUND) {
                dinoY = GROUND;
                isJumping = false;
                dinoVelocity = 0;
            }
        }
    }
    
    private void updateObstacles() {
        // Di chuyển chướng ngại vật
        for (int i = 0; i < obstacles.size(); i++) {
            Rectangle obstacle = obstacles.get(i);
            obstacle.x -= gameSpeed;
            
            // Xóa chướng ngại vật đã ra khỏi màn hình
            if (obstacle.x + obstacle.width < 0) {
                obstacles.remove(i);
                i--;
                score++;
                
                // Tăng độ khó sau mỗi 10 điểm
                if (score % 10 == 0) {
                    gameSpeed++;
                }
            }
        }
        
        // Tạo chướng ngại vật mới
        if (obstacles.isEmpty() || obstacles.get(obstacles.size() - 1).x < WIDTH - 200) {
            if (random.nextInt(100) < 3) { // 3% cơ hội mỗi frame
                spawnObstacle();
            }
        }
    }
    
    private void checkCollision() {
        Rectangle dinoRect = new Rectangle(dinoX, dinoY, DINO_SIZE, DINO_SIZE);
        
        for (Rectangle obstacle : obstacles) {
            if (dinoRect.intersects(obstacle)) {
                isGameOver = true;
                timer.stop();
                break;
            }
        }
    }
    
    private void restartGame() {
        obstacles.clear();
        dinoY = GROUND;
        dinoVelocity = 0;
        isJumping = false;
        isGameOver = false;
        score = 0;
        gameSpeed = 10;
        spawnObstacle();
        timer.start();
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        // Vẽ nền
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, WIDTH, HEIGHT);
        
        // Vẽ mặt đất
        g.setColor(Color.BLACK);
        g.drawLine(0, GROUND + DINO_SIZE, WIDTH, GROUND + DINO_SIZE);
        
        // Vẽ khủng long
        g.setColor(Color.GREEN);
        g.fillRect(dinoX, dinoY, DINO_SIZE, DINO_SIZE);
        
        // Vẽ chướng ngại vật
        g.setColor(Color.RED);
        for (Rectangle obstacle : obstacles) {
            g.fillRect(obstacle.x, obstacle.y, obstacle.width, obstacle.height);
        }
        
        // Vẽ điểm số
        g.setColor(Color.BLACK);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString("Điểm: " + score, 20, 30);
        
        // Vẽ thông báo game over
        if (isGameOver) {
            g.setFont(new Font("Arial", Font.BOLD, 40));
            g.drawString("GAME OVER", WIDTH/2 - 100, HEIGHT/2 - 20);
            g.setFont(new Font("Arial", Font.PLAIN, 20));
            g.drawString("Nhấn SPACE để chơi lại", WIDTH/2 - 100, HEIGHT/2 + 20);
        }
        
        // Vẽ hướng dẫn
        if (!isGameOver && score == 0) {
            g.setFont(new Font("Arial", Font.PLAIN, 16));
            g.drawString("Nhấn SPACE để nhảy", WIDTH/2 - 80, 60);
        }
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (!isGameOver) {
            updateDino();
            updateObstacles();
            checkCollision();
        }
        repaint();
    }
    
    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_SPACE) {
            if (isGameOver) {
                restartGame();
            } else {
                jump();
            }
        }
    }
    
    @Override
    public void keyReleased(KeyEvent e) {}
    
    @Override
    public void keyTyped(KeyEvent e) {}
    
    public static void main(String[] args) {
        JFrame frame = new JFrame("Game Khủng Long");
        DinosaurGame game = new DinosaurGame();
        
        frame.add(game);
        frame.pack();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setVisible(true);
    }
}
