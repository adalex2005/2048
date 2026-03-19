package TwentyFortyEight;

//import org.checkerframework.checker.units.qual.A;
import processing.core.PApplet;
import processing.core.PConstants;
import processing.core.PFont;
import processing.core.PImage;
import processing.event.KeyEvent;
import processing.event.MouseEvent;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

import java.io.*;
import java.util.*;

public class App extends PApplet {

    public static int GRID_SIZE = 4; // Default 4x4 grid, can be changed via args
    public static final int CELLSIZE = 100; // Cell size in pixels
    public static final int CELL_BUFFER = 8; // Space between cells
    public static int WIDTH; // Will be calculated based on GRID_SIZE
    public static int HEIGHT; // Will be calculated based on GRID_SIZE
    public static final int FPS = 30;

    private Cell[][] board;
    private int score;
    private boolean gameOver;
    private boolean gameWon;
    private boolean continueAfterWin;
    
    // Timer variables
    private int startTime;
    private int currentTime;
    private boolean timerRunning;

    public static Random random = new Random();

    private PFont font;
    public PImage eight;
    
    // Variables to track mouse position for hover effect
    private int hoverX = -1;
    private int hoverY = -1;

    // Feel free to add any additional methods or attributes you want. Please put
    // classes in different files.

    public App() {
        // WIDTH and HEIGHT will be calculated in settings()
    }
    
    /**
     * Process command line arguments
     */
    public void processArgs(String[] args) {
        if (args.length > 0) {
            try {
                int size = Integer.parseInt(args[0]);
                if (size > 1) {
                    GRID_SIZE = size;
                }
            } catch (NumberFormatException e) {
                // If argument is invalid, use default value (4)
                System.out.println("Invalid grid size. Using default (4x4).");
            }
        }
        
        // Update width and height based on grid size
        WIDTH = GRID_SIZE * CELLSIZE;
        HEIGHT = GRID_SIZE * CELLSIZE + 50; // Extra space for score and timer
        
        // Initialize board with the correct size
        this.board = new Cell[GRID_SIZE][GRID_SIZE];
        this.score = 0;
        this.gameOver = false;
        this.gameWon = false;
        this.continueAfterWin = false;
        
        // Initialize timer
        startTime = 0;
        currentTime = 0;
        timerRunning = false;
    }

    /**
     * Initialise the setting of the window size.
     */
    @Override
    public void settings() {
        // Process command line arguments first
        String[] args = PApplet.args;
        processArgs(args);
        
        size(WIDTH, HEIGHT);
    }

    /**
     * Load all resources such as images. Initialise the elements such as the player
     * and map elements.
     */
    @Override
    public void setup() {
        frameRate(FPS);
        this.font = createFont("Arial", 16, true);
        textFont(font);
        
        // Load the image from resources directory
        try {
            this.eight = loadImage("resources/TwentyFortyEight/8.png");
        } catch (Exception e) {
            System.out.println("Error loading image: " + e.getMessage());
        }
        
        // Initialize the board
        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board[i].length; j++) {
                board[i][j] = new Cell(j, i);
            }
        }
        
        // Place two initial cells
        addRandomCell();
        addRandomCell();
        
        // Start the timer
        startTime = millis();
        timerRunning = true;
    }

    /**
     * Receive key pressed signal from the keyboard.
     */
    @Override
    public void keyPressed(KeyEvent event) {
        if (gameOver && keyCode != 'R') {
            return; // Ignore all keys except 'R' if game is over
        }
        
        boolean moved = false;
        
        switch (keyCode) {
            case UP:
            case 'W':
                moved = moveUp();
                break;
            case DOWN:
            case 'S':
                moved = moveDown();
                break;
            case LEFT:
            case 'A':
                moved = moveLeft();
                break;
            case RIGHT:
            case 'D':
                moved = moveRight();
                break;
            case 'R':
                restartGame();
                break;
            case ' ':
                if (gameWon && !continueAfterWin) {
                    continueAfterWin = true;
                }
                break;
        }
        
        // Only add a new cell if there was actual movement
        if (moved) {
            addRandomCell();
            checkGameStatus();
        }
    }

    /**
     * Receive key released signal from the keyboard.
     */
    @Override
    public void keyReleased() {
        // Not needed for 2048
    }
    
    /**
     * Track mouse movement for hover effect
     */
    @Override
    public void mouseMoved() {
        // Calculate which cell the mouse is hovering over
        hoverX = mouseX / CELLSIZE;
        hoverY = mouseY / CELLSIZE;
        
        // Ensure hover coordinates are within grid bounds
        if (hoverX >= GRID_SIZE || hoverY >= GRID_SIZE || hoverX < 0 || hoverY < 0) {
            hoverX = -1;
            hoverY = -1;
        }
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        // Click to restart when game is over
        if (gameOver && e.getButton() == PConstants.LEFT) {
            restartGame();
            return;
        }
        
        // Place a tile when clicking on an empty cell
        if (e.getButton() == PConstants.LEFT) {
            int cellX = e.getX() / CELLSIZE;
            int cellY = e.getY() / CELLSIZE;
            
            if (cellX < GRID_SIZE && cellY < GRID_SIZE && board[cellY][cellX].isEmpty()) {
                board[cellY][cellX].place();
                checkGameStatus();
            }
        }
    }

    @Override
    public void mousePressed(MouseEvent e) {
        // Not needed for 2048
    }

    /**
     * Draw all elements in the game by current frame.
     */
    @Override
    public void draw() {
        background(250, 248, 239);
        this.textSize(40);
        this.strokeWeight(15);
        
        // Update timer if game is running
        if (timerRunning) {
            currentTime = (millis() - startTime) / 1000; // Convert to seconds
        }
        
        // Draw game board
        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board[i].length; j++) {
                // Pass hover information to cell for highlighting
                boolean isHovered = (j == hoverX && i == hoverY);
                board[i][j].draw(this, isHovered);
            }
        }
        
        // Draw score
        fill(119, 110, 101);
        textSize(24);
        textAlign(LEFT);
        text("Score: " + score, 10, HEIGHT - 15);
        
        // Draw timer
        textAlign(RIGHT);
        text("Time: " + currentTime + "s", WIDTH - 10, 30);
        
        // Draw instructions
        textSize(14);
        textAlign(RIGHT);
        text("Move: WASD/Arrows | Restart: R", WIDTH - 10, HEIGHT - 15);
        
        // Draw game over or win message
        if (gameOver) {
            fill(0, 0, 0, 150);
            rect(0, 0, WIDTH, HEIGHT);
            
            fill(255, 255, 255);
            textSize(48);
            textAlign(CENTER);
            text("GAME OVER", WIDTH/2, HEIGHT/2 - 24);
            
            textSize(24);
            text("Click or press 'R' to restart", WIDTH/2, HEIGHT/2 + 24);
            
            // Stop the timer when game is over
            timerRunning = false;
        } else if (gameWon && !continueAfterWin) {
            fill(0, 0, 0, 150);
            rect(0, 0, WIDTH, HEIGHT);
            
            fill(255, 255, 255);
            textSize(48);
            textAlign(CENTER);
            text("You Win!", WIDTH/2, HEIGHT/2 - 24);
            
            textSize(24);
            text("Press SPACE to continue", WIDTH/2, HEIGHT/2 + 24);
            
            // Stop the timer when game is won
            timerRunning = false;
        }
    }
    
    /**
     * Adds a random cell (2 or 4) to an empty spot on the board
     */
    private void addRandomCell() {
        ArrayList<Cell> emptyCells = new ArrayList<>();
        
        // Find all empty cells
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                if (board[i][j].isEmpty()) {
                    emptyCells.add(board[i][j]);
                }
            }
        }
        
        // If there are empty cells, add a random value to one of them
        if (!emptyCells.isEmpty()) {
            Cell randomCell = emptyCells.get(random.nextInt(emptyCells.size()));
            randomCell.place();
        }
    }
    
    /**
     * Reset merged flags for all cells
     */
    private void resetMergedFlags() {
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                board[i][j].setMerged(false);
            }
        }
    }
    
    /**
     * Move cells up and merge if possible
     */
    private boolean moveUp() {
        boolean moved = false;
        resetMergedFlags();
        
        for (int j = 0; j < GRID_SIZE; j++) {
            for (int i = 1; i < GRID_SIZE; i++) {
                if (!board[i][j].isEmpty()) {
                    int row = i;
                    while (row > 0) {
                        // If the cell above is empty, move up
                        if (board[row-1][j].isEmpty()) {
                            board[row-1][j].setValue(board[row][j].getValue());
                            board[row][j].setValue(0);
                            row--;
                            moved = true;
                        } 
                        // If the cell above has the same value and hasn't been merged, merge
                        else if (board[row-1][j].getValue() == board[row][j].getValue() && !board[row-1][j].isMerged()) {
                            int newValue = board[row][j].getValue() * 2;
                            board[row-1][j].setValue(newValue);
                            board[row-1][j].setMerged(true);
                            board[row][j].setValue(0);
                            score += newValue;
                            moved = true;
                            break;
                        } else {
                            break;
                        }
                    }
                }
            }
        }
        
        return moved;
    }
    
    /**
     * Move cells down and merge if possible
     */
    private boolean moveDown() {
        boolean moved = false;
        resetMergedFlags();
        
        for (int j = 0; j < GRID_SIZE; j++) {
            for (int i = GRID_SIZE - 2; i >= 0; i--) {
                if (!board[i][j].isEmpty()) {
                    int row = i;
                    while (row < GRID_SIZE - 1) {
                        // If the cell below is empty, move down
                        if (board[row+1][j].isEmpty()) {
                            board[row+1][j].setValue(board[row][j].getValue());
                            board[row][j].setValue(0);
                            row++;
                            moved = true;
                        } 
                        // If the cell below has the same value and hasn't been merged, merge
                        else if (board[row+1][j].getValue() == board[row][j].getValue() && !board[row+1][j].isMerged()) {
                            int newValue = board[row][j].getValue() * 2;
                            board[row+1][j].setValue(newValue);
                            board[row+1][j].setMerged(true);
                            board[row][j].setValue(0);
                            score += newValue;
                            moved = true;
                            break;
                        } else {
                            break;
                        }
                    }
                }
            }
        }
        
        return moved;
    }
    
    /**
     * Move cells left and merge if possible
     */
    private boolean moveLeft() {
        boolean moved = false;
        resetMergedFlags();
        
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 1; j < GRID_SIZE; j++) {
                if (!board[i][j].isEmpty()) {
                    int col = j;
                    while (col > 0) {
                        // If the cell to the left is empty, move left
                        if (board[i][col-1].isEmpty()) {
                            board[i][col-1].setValue(board[i][col].getValue());
                            board[i][col].setValue(0);
                            col--;
                            moved = true;
                        } 
                        // If the cell to the left has the same value and hasn't been merged, merge
                        else if (board[i][col-1].getValue() == board[i][col].getValue() && !board[i][col-1].isMerged()) {
                            int newValue = board[i][col].getValue() * 2;
                            board[i][col-1].setValue(newValue);
                            board[i][col-1].setMerged(true);
                            board[i][col].setValue(0);
                            score += newValue;
                            moved = true;
                            break;
                        } else {
                            break;
                        }
                    }
                }
            }
        }
        
        return moved;
    }
    
    /**
     * Move cells right and merge if possible
     */
    private boolean moveRight() {
        boolean moved = false;
        resetMergedFlags();
        
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = GRID_SIZE - 2; j >= 0; j--) {
                if (!board[i][j].isEmpty()) {
                    int col = j;
                    while (col < GRID_SIZE - 1) {
                        // If the cell to the right is empty, move right
                        if (board[i][col+1].isEmpty()) {
                            board[i][col+1].setValue(board[i][col].getValue());
                            board[i][col].setValue(0);
                            col++;
                            moved = true;
                        } 
                        // If the cell to the right has the same value and hasn't been merged, merge
                        else if (board[i][col+1].getValue() == board[i][col].getValue() && !board[i][col+1].isMerged()) {
                            int newValue = board[i][col].getValue() * 2;
                            board[i][col+1].setValue(newValue);
                            board[i][col+1].setMerged(true);
                            board[i][col].setValue(0);
                            score += newValue;
                            moved = true;
                            break;
                        } else {
                            break;
                        }
                    }
                }
            }
        }
        
        return moved;
    }
    
    /**
     * Check if the game is won (2048 reached) or lost (no moves possible)
     */
    private void checkGameStatus() {
        // Check for win condition (2048 tile)
        if (!gameWon) {
            for (int i = 0; i < GRID_SIZE; i++) {
                for (int j = 0; j < GRID_SIZE; j++) {
                    if (board[i][j].getValue() == 2048) {
                        gameWon = true;
                        return;
                    }
                }
            }
        }
        
        // Check for available moves
        // If there are empty cells, moves are still possible
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                if (board[i][j].isEmpty()) {
                    return; // At least one empty cell, game not over
                }
            }
        }
        
        // Check for possible merges
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                int currentValue = board[i][j].getValue();
                
                // Check cell to the right
                if (j < GRID_SIZE - 1 && board[i][j+1].getValue() == currentValue) {
                    return; // Merge possible, game not over
                }
                
                // Check cell below
                if (i < GRID_SIZE - 1 && board[i+1][j].getValue() == currentValue) {
                    return; // Merge possible, game not over
                }
            }
        }
        
        // If we get here, no moves are possible, game over
        gameOver = true;
    }
    
    /**
     * Restart the game
     */
    private void restartGame() {
        // Clear the board
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                board[i][j].setValue(0);
            }
        }
        
        // Reset game state
        score = 0;
        gameOver = false;
        gameWon = false;
        continueAfterWin = false;
        
        // Reset and start timer
        startTime = millis();
        timerRunning = true;
        
        // Add two new cells
        addRandomCell();
        addRandomCell();
    }

    public static void main(String[] args) {
        PApplet.main("TwentyFortyEight.App");
    }

}
