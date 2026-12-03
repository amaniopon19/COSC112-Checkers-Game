
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.Random;

/*
 *  Checkers Game
 * Uses a 2D array, loops, methods, a JFrame, buttons, and ActionListener.
 * R = Red, B = Black, and a blank space = no piece.
 */
public class CheckersGame extends JFrame implements ActionListener {

    private final int SIZE = 8;
    private final char EMPTY = ' ';
    private final char RED = 'R';
    private final char BLACK = 'B';

    private char[][] board = new char[SIZE][SIZE];
    private JButton[][] buttons = new JButton[SIZE][SIZE];
    private Random random = new Random();

    private String playerName;
    private char playerColor;
    private char computerColor;
    private char turn = RED;

    private int selectedRow = -1;
    private int selectedCol = -1;
    private boolean[][] legalSquares = new boolean[SIZE][SIZE];
    private int moveCount = 0;
    private boolean gameOver = false;

    private JLabel statusLabel;
    private JLabel scoreLabel;
    private JTextArea chatArea;
    private JTextField chatInput;

    private final String SETTINGS_FILE = "GameSettings.txt";
    private final String HISTORY_FILE = "GameHistory.txt";
    private final String CHAT_FILE = "ChatHistory.txt";

    public CheckersGame() {
        playerName = getPlayerName();

        if (random.nextBoolean()) {
            playerColor = RED;
            computerColor = BLACK;
        } else {
            playerColor = BLACK;
            computerColor = RED;
        }

        saveName();
        setUpBoard();
        makeWindow();
        updateScreen();

        if (turn == computerColor) {
            computerMove();
        }

        setVisible(true);
    }

    // Ask for the player's name and use the saved name if available.
    private String getPlayerName() {
        String savedName = "Player";

        try {
            BufferedReader reader = new BufferedReader(new FileReader(SETTINGS_FILE));
            String line = reader.readLine();
            reader.close();

            if (line != null && line.length() > 0) {
                savedName = line;
            }
        } catch (IOException e) {
            // The file may not exist the first time the game runs.
        }

        String name = JOptionPane.showInputDialog(
                null, "Enter your name:", "Welcome to Checkers",
                JOptionPane.QUESTION_MESSAGE);

        if (name == null || name.trim().equals("")) {
            return savedName;
        }

        return name.trim();
    }

    // Save the player's name in GameSettings.txt.
    private void saveName() {
        try {
            PrintWriter writer = new PrintWriter(new FileWriter(SETTINGS_FILE));
            writer.println(playerName);
            writer.close();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not save player name.");
        }
    }

    // Put the pieces in their starting positions.
    private void setUpBoard() {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                board[row][col] = EMPTY;

                if ((row + col) % 2 == 1) {
                    if (row < 3) {
                        board[row][col] = BLACK;
                    } else if (row > 4) {
                        board[row][col] = RED;
                    }
                }
            }
        }
    }

    // Create the game window and its buttons.
    private void makeWindow() {
        setTitle("COSC 112 Checkers");
        setSize(800, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        statusLabel = new JLabel("Welcome, " + playerName + "!", JLabel.CENTER);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 18));
        add(statusLabel, BorderLayout.NORTH);

        JPanel boardPanel = new JPanel(new GridLayout(8, 8));

        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                JButton square = new JButton();
                square.setFont(new Font("Arial", Font.BOLD, 28));
                square.setActionCommand(row + "," + col);
                square.addActionListener(this);
                buttons[row][col] = square;
                boardPanel.add(square);
            }
        }

        add(boardPanel, BorderLayout.CENTER);

        JPanel sidePanel = new JPanel(new GridLayout(0, 1, 5, 5));
        sidePanel.setPreferredSize(new Dimension(150, 0));

        JButton helpButton = new JButton("Help");
        helpButton.setActionCommand("HELP");
        helpButton.addActionListener(this);
        sidePanel.add(helpButton);

        JButton restartButton = new JButton("Restart");
        restartButton.setActionCommand("RESTART");
        restartButton.addActionListener(this);
        sidePanel.add(restartButton);

        scoreLabel = new JLabel("Wins: 0 Losses: 0");
        sidePanel.add(scoreLabel);
        add(sidePanel, BorderLayout.EAST);

        JPanel chatPanel = new JPanel(new BorderLayout());
        chatArea = new JTextArea(4, 25);
        chatArea.setEditable(false);
        chatArea.setText("Computer: Hello! Let's play checkers.\n");
        chatPanel.add(new JScrollPane(chatArea), BorderLayout.CENTER);

        JPanel chatBottom = new JPanel(new BorderLayout());
        chatInput = new JTextField();
        chatInput.setActionCommand("CHAT");
        chatInput.addActionListener(this);
        JButton sendButton = new JButton("Send");
        sendButton.setActionCommand("CHAT");
        sendButton.addActionListener(this);
        chatBottom.add(chatInput, BorderLayout.CENTER);
        chatBottom.add(sendButton, BorderLayout.EAST);
        chatPanel.add(chatBottom, BorderLayout.SOUTH);

        add(chatPanel, BorderLayout.SOUTH);
    }

    // This method responds when the player clicks a button.
    public void actionPerformed(ActionEvent event) {
        String command = event.getActionCommand();

        if (command.equals("HELP")) {
            showHelp();
        } else if (command.equals("RESTART")) {
            restartGame();
        } else if (command.equals("CHAT")) {
            sendChat();
        } else {
            int comma = command.indexOf(",");
            int row = Integer.parseInt(command.substring(0, comma));
            int col = Integer.parseInt(command.substring(comma + 1));
            squareClicked(row, col);
        }
    }

    // Handle selecting a piece and choosing where it moves.
    private void squareClicked(int row, int col) {
        if (gameOver || turn != playerColor) {
            return;
        }

        if (selectedRow == -1) {
            if (board[row][col] == playerColor) {
                selectedRow = row;
                selectedCol = col;
                markLegalSquares(row, col);
                statusLabel.setText("Select a highlighted square to move to.");
            } else {
                statusLabel.setText("Select one of your pieces.");
            }
        } else {
            if (board[row][col] == playerColor) {
                selectedRow = row;
                selectedCol = col;
                markLegalSquares(row, col);
                statusLabel.setText("Select a highlighted square to move to.");
            } else if (validMove(selectedRow, selectedCol, row, col, playerColor)) {
                int answer = JOptionPane.showConfirmDialog(
                        this, "Make this move?", "Confirm Move",
                        JOptionPane.YES_NO_OPTION);

                if (answer == JOptionPane.YES_OPTION) {
                    movePiece(selectedRow, selectedCol, row, col);
                    moveCount++;
                    clearSelection();
                    updateScreen();

                    if (!checkWinner()) {
                        turn = computerColor;
                        computerMove();
                    }
                }
            } else {
                statusLabel.setText("Invalid move. Try another square.");
            }
        }

        updateScreen();
    }

    // Mark every legal destination for the selected piece.
    private void markLegalSquares(int row, int col) {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                legalSquares[r][c] = validMove(row, col, r, c, playerColor);
            }
        }
        updateScreen();
    }

    // Clear the selected piece and all highlighted destinations.
    private void clearSelection() {
        selectedRow = -1;
        selectedCol = -1;
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                legalSquares[r][c] = false;
            }
        }
    }

    // Check whether a piece can move to the chosen square.
    private boolean validMove(int fromRow, int fromCol, int toRow, int toCol, char color) {
        if (toRow < 0 || toRow >= SIZE || toCol < 0 || toCol >= SIZE) {
            return false;
        }

        if (board[toRow][toCol] != EMPTY) {
            return false;
        }

        int direction;
        if (color == RED) {
            direction = -1;
        } else {
            direction = 1;
        }

        int rowChange = toRow - fromRow;
        int colChange = Math.abs(toCol - fromCol);

        if (rowChange == direction && colChange == 1) {
            return true;
        }

        if (rowChange == 2 * direction && colChange == 2) {
            int middleRow = (fromRow + toRow) / 2;
            int middleCol = (fromCol + toCol) / 2;

            if (board[middleRow][middleCol] != EMPTY
                    && board[middleRow][middleCol] != color) {
                return true;
            }
        }

        return false;
    }

    // Move a piece and remove an opponent's piece if it was jumped.
    private void movePiece(int fromRow, int fromCol, int toRow, int toCol) {
        board[toRow][toCol] = board[fromRow][fromCol];
        board[fromRow][fromCol] = EMPTY;

        if (Math.abs(toRow - fromRow) == 2) {
            int middleRow = (fromRow + toRow) / 2;
            int middleCol = (fromCol + toCol) / 2;
            board[middleRow][middleCol] = EMPTY;
        }
    }

    // The computer chooses a capture first whenever one is available.
    private void computerMove() {
        int[][] captureMoves = new int[64][4];
        int[][] regularMoves = new int[64][4];
        int captureCount = 0;
        int regularCount = 0;

        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if (board[row][col] == computerColor) {
                    int direction;
                    if (computerColor == RED) {
                        direction = -1;
                    } else {
                        direction = 1;
                    }

                    for (int side = -1; side <= 1; side += 2) {
                        int nextRow = row + direction;
                        int nextCol = col + side;

                        if (isInsideBoard(nextRow, nextCol)
                                && validMove(row, col, nextRow, nextCol, computerColor)) {
                            regularMoves[regularCount][0] = row;
                            regularMoves[regularCount][1] = col;
                            regularMoves[regularCount][2] = nextRow;
                            regularMoves[regularCount][3] = nextCol;
                            regularCount++;
                        }

                        int jumpRow = row + (2 * direction);
                        int jumpCol = col + (2 * side);

                        if (isInsideBoard(jumpRow, jumpCol)
                                && validMove(row, col, jumpRow, jumpCol, computerColor)) {
                            captureMoves[captureCount][0] = row;
                            captureMoves[captureCount][1] = col;
                            captureMoves[captureCount][2] = jumpRow;
                            captureMoves[captureCount][3] = jumpCol;
                            captureCount++;
                        }
                    }
                }
            }
        }

        // Use capture moves if any were found. Otherwise use regular moves.
        int[][] chosenMoves;
        int numberOfMoves;

        if (captureCount > 0) {
            chosenMoves = captureMoves;
            numberOfMoves = captureCount;
        } else {
            chosenMoves = regularMoves;
            numberOfMoves = regularCount;
        }

        if (numberOfMoves == 0) {
            finishGame("LOSS");
            return;
        }

        int choice = random.nextInt(numberOfMoves);
        int fromRow = chosenMoves[choice][0];
        int fromCol = chosenMoves[choice][1];
        int toRow = chosenMoves[choice][2];
        int toCol = chosenMoves[choice][3];

        movePiece(fromRow, fromCol, toRow, toCol);
        moveCount++;
        turn = playerColor;
        updateScreen();

        if (checkWinner()) {
            return;
        }

        statusLabel.setText("Your turn. Select one of your pieces.");
    }

    // Check if either side has no pieces or no legal moves.
    private boolean checkWinner() {
        if (countPieces(computerColor) == 0 || !hasMove(computerColor)) {
            finishGame("WIN");
            return true;
        }

        if (countPieces(playerColor) == 0 || !hasMove(playerColor)) {
            finishGame("LOSS");
            return true;
        }

        return false;
    }

    private int countPieces(char color) {
        int count = 0;
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if (board[row][col] == color) {
                    count++;
                }
            }
        }
        return count;
    }

    private boolean hasMove(char color) {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if (board[row][col] == color) {
                    int direction = (color == RED) ? -1 : 1;

                    for (int side = -1; side <= 1; side += 2) {
                        int nextRow = row + direction;
                        int nextCol = col + side;
                        int jumpRow = row + 2 * direction;
                        int jumpCol = col + 2 * side;

                        if (isInsideBoard(nextRow, nextCol)
                                && validMove(row, col, nextRow, nextCol, color)) {
                            return true;
                        }
                        if (isInsideBoard(jumpRow, jumpCol)
                                && validMove(row, col, jumpRow, jumpCol, color)) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    private boolean isInsideBoard(int row, int col) {
        return row >= 0 && row < SIZE && col >= 0 && col < SIZE;
    }

    // Save the result and show the player's wins and losses.
    private void finishGame(String result) {
        gameOver = true;
        try {
            PrintWriter writer = new PrintWriter(new FileWriter(HISTORY_FILE, true));
            writer.println(playerName + "," + moveCount + "," + result);
            writer.close();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not save game history.");
        }

        updateScreen();

        if (result.equals("WIN")) {
            statusLabel.setText("You won!");
            JOptionPane.showMessageDialog(this, "Congratulations, you won!");
        } else {
            statusLabel.setText("Computer won!");
            JOptionPane.showMessageDialog(this, "The computer won. Try again!");
        }
    }

    // Count the player's wins and losses from the history file.
    private int countResults(String result) {
        int count = 0;
        try {
            BufferedReader reader = new BufferedReader(new FileReader(HISTORY_FILE));
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 3 && parts[0].equals(playerName)
                        && parts[2].equals(result)) {
                    count++;
                }
            }
            reader.close();
        } catch (IOException e) {
            // No history file exists yet.
        }
        return count;
    }

    // Display the board, turn, and saved statistics.
    private void updateScreen() {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if ((row + col) % 2 == 0) {
                    buttons[row][col].setBackground(new Color(235, 220, 190));
                } else {
                    buttons[row][col].setBackground(new Color(130, 85, 55));
                }

                if (board[row][col] == RED) {
                    buttons[row][col].setText("R");
                    buttons[row][col].setForeground(Color.RED);
                } else if (board[row][col] == BLACK) {
                    buttons[row][col].setText("B");
                    buttons[row][col].setForeground(Color.BLACK);
                } else {
                    buttons[row][col].setText("");
                }

                if (row == selectedRow && col == selectedCol) {
                    buttons[row][col].setBorder(BorderFactory.createLineBorder(Color.YELLOW, 4));
                } else if (legalSquares[row][col]) {
                    buttons[row][col].setBorder(BorderFactory.createLineBorder(Color.GREEN, 4));
                } else {
                    buttons[row][col].setBorder(BorderFactory.createLineBorder(Color.GRAY));
                }
            }
        }

        if (scoreLabel != null) {
            scoreLabel.setText("Wins: " + countResults("WIN")
                    + " Losses: " + countResults("LOSS"));
        }
    }

    private void showHelp() {
        JOptionPane.showMessageDialog(this,
                "CHECKERS RULES\n\n"
                        + "1. Select one of your pieces.\n"
                        + "2. Select a highlighted legal destination.\n"
                        + "3. Move diagonally forward one square.\n"
                        + "4. Jump over an opponent to capture it.\n"
                        + "5. Captures are optional.\n"
                        + "6. The first player with no pieces or no legal moves loses.\n"
                        + "7. This version does not use kings.",
                "Help", JOptionPane.INFORMATION_MESSAGE);
    }

    // Start a new game and randomly assign the player's color again.
    private void restartGame() {
        int answer = JOptionPane.showConfirmDialog(this,
                "Start a new game?", "Restart", JOptionPane.YES_NO_OPTION);

        if (answer == JOptionPane.YES_OPTION) {
            if (random.nextBoolean()) {
                playerColor = RED;
                computerColor = BLACK;
            } else {
                playerColor = BLACK;
                computerColor = RED;
            }

            turn = RED;
            moveCount = 0;
            clearSelection();
            gameOver = false;
            setUpBoard();
            updateScreen();
            statusLabel.setText("New game. Red moves first.");

            if (turn == computerColor) {
                computerMove();
            }
        }
    }

    // Add a simple chat response and save both messages.
    private void sendChat() {
        String message = chatInput.getText().trim();

        if (message.length() == 0) {
            return;
        }

        chatArea.append(playerName + ": " + message + "\n");
        saveChat(playerName + ": " + message);

        String response = "Good luck! Make your next move.";
        if (message.toLowerCase().contains("hello")
                || message.toLowerCase().contains("hi")) {
            response = "Hello! Let's play checkers.";
        } else if (message.toLowerCase().contains("help")) {
            response = "Click the Help button to see the rules.";
        } else if (message.toLowerCase().contains("good")) {
            response = "Thanks! Good game.";
        }

        chatArea.append("Computer: " + response + "\n");
        saveChat("Computer: " + response);
        chatInput.setText("");
    }

    private void saveChat(String message) {
        try {
            PrintWriter writer = new PrintWriter(new FileWriter(CHAT_FILE, true));
            writer.println(message);
            writer.close();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not save chat message.");
        }
    }

    public static void main(String[] args) {
        new CheckersGame();
    }
}
