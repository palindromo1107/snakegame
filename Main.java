import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.util.ArrayList;
import java.util.Random;

public class SnakeGameTwoPlayers extends JPanel implements ActionListener, KeyListener {
    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;
    private static final int UNIT_SIZE = 25;
    private static final int GAME_UNITS = (WIDTH * HEIGHT) / (UNIT_SIZE * UNIT_SIZE);
    private static final int DELAY = 100;

    private final Timer timer;
    private final Random random;

    // Cobra 1
    private final ArrayList<Point> snake1;
    private char dir1 = 'R'; // Direção inicial (Right)
    private boolean alive1 = true;

    // Cobra 2
    private final ArrayList<Point> snake2;
    private char dir2 = 'L'; // Direção inicial (Left)
    private boolean alive2 = true;

    // Comida
    private Point food;

    public SnakeGameTwoPlayers() {
        random = new Random();
        timer = new Timer(DELAY, this);
        snake1 = new ArrayList<>();
        snake2 = new ArrayList<>();
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(Color.black);
        setFocusable(true);
        addKeyListener(this);
        startGame();
    }

    public void startGame() {
        snake1.clear();
        snake2.clear();
        // Posições iniciais das cobras
        snake1.add(new Point(UNIT_SIZE * 5, UNIT_SIZE * 5));
        snake2.add(new Point(WIDTH - UNIT_SIZE * 5, HEIGHT - UNIT_SIZE * 5));
        spawnFood();
        timer.start();
    }

    public void spawnFood() {
        food = new Point(random.nextInt(WIDTH / UNIT_SIZE) * UNIT_SIZE,
                         random.nextInt(HEIGHT / UNIT_SIZE) * UNIT_SIZE);
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g) {
        if (alive1 && alive2) {
            // Desenha comida
            g.setColor(Color.red);
            g.fillOval(food.x, food.y, UNIT_SIZE, UNIT_SIZE);

            // Cobra 1 (verde)
            g.setColor(Color.green);
            for (Point p : snake1) {
                g.fillRect(p.x, p.y, UNIT_SIZE, UNIT_SIZE);
            }

            // Cobra 2 (azul)
            g.setColor(Color.cyan);
            for (Point p : snake2) {
                g.fillRect(p.x, p.y, UNIT_SIZE, UNIT_SIZE);
            }

        } else {
            gameOver(g);
        }
    }

    public void move() {
        if (alive1) moveSnake(snake1, dir1);
        if (alive2) moveSnake(snake2, dir2);
    }

    private void moveSnake(ArrayList<Point> snake, char direction) {
        Point head = new Point(snake.get(0));
        switch (direction) {
            case 'U' -> head.y -= UNIT_SIZE;
            case 'D' -> head.y += UNIT_SIZE;
            case 'L' -> head.x -= UNIT_SIZE;
            case 'R' -> head.x += UNIT_SIZE;
        }
        snake.add(0, head);
        snake.remove(snake.size() - 1);
    }

    public void checkFood() {
        if (snake1.get(0).equals(food)) {
            snake1.add(new Point(snake1.get(snake1.size() - 1)));
            spawnFood();
        }
        if (snake2.get(0).equals(food)) {
            snake2.add(new Point(snake2.get(snake2.size() - 1)));
            spawnFood();
        }
    }

    public void checkCollisions() {
        // Colisão cobra 1
        checkCollisionFor(snake1);
        // Colisão cobra 2
        checkCollisionFor(snake2);

        // Colisão entre cobras
        if (snake1.get(0).equals(snake2.get(0))) {
            alive1 = false;
            alive2 = false;
        }
        for (Point p : snake1) {
            if (p.equals(snake2.get(0))) alive2 = false;
        }
        for (Point p : snake2) {
            if (p.equals(snake1.get(0))) alive1 = false;
        }
    }

    private void checkCollisionFor(ArrayList<Point> snake) {
        Point head = snake.get(0);
        // Bordas
        if (head.x < 0 || head.x >= WIDTH || head.y < 0 || head.y >= HEIGHT) {
            if (snake == snake1) alive1 = false;
            if (snake == snake2) alive2 = false;
        }
        // Corpo
        for (int i = 1; i < snake.size(); i++) {
            if (head.equals(snake.get(i))) {
                if (snake == snake1) alive1 = false;
                if (snake == snake2) alive2 = false;
            }
        }
    }

    public void gameOver(Graphics g) {
        g.setColor(Color.white);
        g.setFont(new Font("Ink Free", Font.BOLD, 50));
        g.drawString("FIM DE JOGO!", WIDTH / 3, HEIGHT / 2);

        g.setFont(new Font("Arial", Font.PLAIN, 30));
        String winner;
        if (!alive1 && !alive2) winner = "Empate!";
        else if (!alive1) winner = "Jogador 2 venceu!";
        else winner = "Jogador 1 venceu!";
        g.drawString(winner, WIDTH / 3, HEIGHT / 2 + 50);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (alive1 || alive2) {
            move();
            checkFood();
            checkCollisions();
        }
        repaint();
    }

    @Override
    public void keyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {
            // Jogador 1 (setas)
            case KeyEvent.VK_LEFT -> { if (dir1 != 'R') dir1 = 'L'; }
            case KeyEvent.VK_RIGHT -> { if (dir1 != 'L') dir1 = 'R'; }
            case KeyEvent.VK_UP -> { if (dir1 != 'D') dir1 = 'U'; }
            case KeyEvent.VK_DOWN -> { if (dir1 != 'U') dir1 = 'D'; }

            // Jogador 2 (WASD)
            case KeyEvent.VK_A -> { if (dir2 != 'R') dir2 = 'L'; }
            case KeyEvent.VK_D -> { if (dir2 != 'L') dir2 = 'R'; }
            case KeyEvent.VK_W -> { if (dir2 != 'D') dir2 = 'U'; }
            case KeyEvent.VK_S -> { if (dir2 != 'U') dir2 = 'D'; }
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {}
    @Override
    public void keyTyped(KeyEvent e) {}

    public static void main(String[] args) {
        JFrame frame = new JFrame("Jogo da Cobrinha - 2 Jogadores");
        SnakeGameTwoPlayers game = new SnakeGameTwoPlayers();
        frame.add(game);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.pack();
        frame.setVisible(true);
        frame.setLocationRelativeTo(null);
    }
}
