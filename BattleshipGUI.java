import javax.swing.*;
import java.awt.*;
import java.util.Random;

public class BattleshipGUI extends JFrame {

    //variable
    private String[][] board;
    private JButton[][] buttons;
    private JLabel statusLabel;

    private int size = 9;
    private int hits = 0;
    private int totalGuesses = 0;
    private int maxGuesses = 25;
    private int totalShipCells = 0;

    public BattleshipGUI() {
        initializeGame();
        setupWindow();
        createBoard();
        createStatusPanel();
        setVisible(true);
    }

    private void initializeGame() {
        board = new String[size][size];

        // water
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                board[i][j] = "~";
            }
        }

        // ships
        int[] shipLengths = {2, 3, 3, 4, 5};

        for (int len : shipLengths) {
            totalShipCells += len;
        }

        placeShips(shipLengths);
    }

    private void placeShips(int[] shipLengths) {
        Random random = new Random();

        for (int length : shipLengths) {
            boolean placed = false;

            while (!placed) {
                int row = random.nextInt(size);
                int col = random.nextInt(size);
                boolean horizontal = random.nextBoolean();
                boolean canPlace = true;

                for (int i = 0; i < length; i++) {
                    int r = row + (horizontal ? 0 : i);
                    int c = col + (horizontal ? i : 0);

                    if (r >= size || c >= size || board[r][c].equals("⏅")) {
                        canPlace = false;
                        break;
                    }
                }

                if (canPlace) {
                    for (int i = 0; i < length; i++) {
                        int r = row + (horizontal ? 0 : i);
                        int c = col + (horizontal ? i : 0);
                        board[r][c] = "⏅";
                    }
                    placed = true;
                }
            }
        }
    }
    
//GUI
    private void setupWindow() {
        setTitle("Battleships");
        setSize(650, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
    }

    private void createBoard() {
        JPanel boardPanel = new JPanel();
        boardPanel.setLayout(new GridLayout(size, size));

        buttons = new JButton[size][size];

        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {

                JButton button = new JButton("~");
                button.setFont(new Font("Arial", Font.BOLD, 18));

                int r = row;
                int c = col;

                button.addActionListener(e -> handleGuess(r, c));

                buttons[row][col] = button;
                boardPanel.add(button);
            }
        }

        add(boardPanel, BorderLayout.CENTER);
    }

    private void createStatusPanel() {
        JPanel panel = new JPanel();

        statusLabel = new JLabel("Welcome to Battleships!");
        statusLabel.setFont(new Font("Arial", Font.BOLD, 16));

        panel.add(statusLabel);
        add(panel, BorderLayout.SOUTH);
    }
    
    //guessing
    private void handleGuess(int row, int col) {

        if (board[row][col].equals("⏅")) {
            board[row][col] = "X";
            buttons[row][col].setText("X");
            buttons[row][col].setBackground(Color.RED);
            hits++;
            totalGuesses++;
        }
        else if (board[row][col].equals("~")) {
            board[row][col] = "O";
            buttons[row][col].setText("O");
            buttons[row][col].setBackground(Color.CYAN);
            totalGuesses++;
        }
        else {
            statusLabel.setText("You already guessed that spot!");
            return;
        }

        updateStatus();

        if (hits == totalShipCells) {
            statusLabel.setText("Congratulations! You sank all the ships!");
            revealShips();
            disableBoard();
        }
        else if (totalGuesses >= maxGuesses) {
            statusLabel.setText("Out of guesses! Game Over.");
            revealShips();
            disableBoard();
        }
    }

    private void updateStatus() {
        statusLabel.setText("Hits: " + hits + " | Guesses: " + totalGuesses + "/" + maxGuesses);
    }

    private void disableBoard() {
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                buttons[i][j].setEnabled(false);
            }
        }
    }

    private void revealShips() {
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (board[i][j].equals("⏅")) {
                    buttons[i][j].setText("⏅");
                }
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BattleshipGUI());
    }
}
