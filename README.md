# COSC 112 – Java Checkers Game

## Project Description

This project is a Java-based Checkers Game developed for COSC 112. It allows one human player to compete against a computer opponent through a graphical user interface.

The application was developed using Java and Java Swing.

## Features

- Interactive 8×8 checkers board.
- Human versus computer gameplay.
- Random assignment of player colors.
- Legal move detection.
- Highlighting of available moves.
- Diagonal piece movement.
- Optional capturing of opponent pieces.
- Computer opponent that prioritizes capturing.
- Restart game option.
- Help feature with game instructions.
- Chat feature with predefined computer responses.
- Player name settings.
- Win and loss tracking.
- Game history and chat history saved to text files.

## Technologies Used

- Java
- Java Swing
- IntelliJ IDEA
- Java File Input and Output

## Java Concepts Applied

The project demonstrates the use of:

- Variables and data types
- One-dimensional and two-dimensional arrays
- Loops
- Conditional statements
- Methods
- Classes and objects
- Event handling
- File input and output
- Graphical user interface programming

## Requirements

- Java Development Kit (JDK)
- A computer capable of running Java Swing applications.

## How to Compile and Run

### Using IntelliJ IDEA

1. Open IntelliJ IDEA.
2. Open the project folder.
3. Locate `CheckersGame.java` inside the `src` folder.
4. Configure a Java JDK.
5. Run the `CheckersGame` class.

### Using the Command Line

1. Open a terminal in the directory containing `CheckersGame.java`.
2. Compile the program:

   `javac CheckersGame.java`

3. Run the application:

   `java CheckersGame`

## Supporting Files

The application creates and uses the following text files:

- **GameSettings.txt:** Stores the player's name.
- **GameHistory.txt:** Stores completed game results, including the player name, move count, and result.
- **ChatHistory.txt:** Stores player messages and computer responses.

These files are generated or updated when the application uses the corresponding features.

## Game Instructions

1. Launch the application.
2. Enter your player name.
3. Select one of your checkers pieces.
4. Choose a highlighted legal destination.
5. Confirm your move.
6. The computer opponent will make its move.
7. Continue playing until the game ends.
8. Use the Restart button to begin another game.

## Game Limitations

- The game does not include king pieces.
- Only one human player can play at a time against the computer.
- The computer uses a basic capture-priority strategy.
- The chat feature uses predefined responses.


