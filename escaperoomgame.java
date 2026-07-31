import java.util.Random;
import java.util.Scanner;

/**
 * ===================================================================
 *  ESCAPE ROOM - A Java OOP Console Game
 * ===================================================================
 *  Story   : You are trapped in a mysterious escape room with four
 *            locked doors. Solve the puzzle in each room to move on.
 *  Rules   : - Start with 3 lives.
 *            - Each room = 1 puzzle. Correct answer -> next room.
 *            - Wrong answer -> lose 1 life.
 *            - 0 lives left  -> Game Over.
 *            - Clear all 4 rooms -> You escaped!
 * ===================================================================
 */

/* -------------------------------------------------------------------
 *  Player class
 *  Encapsulates the player's name and remaining lives.
 * ------------------------------------------------------------------- */
class Player {
    private String name;
    private int lives;

    public Player(String name, int lives) {
        this.name = name;
        this.lives = lives;
    }

    public String getName() {
        return name;
    }

    public int getLives() {
        return lives;
    }

    public void loseLife() {
        if (lives > 0) {
            lives--;
        }
    }

    public boolean isAlive() {
        return lives > 0;
    }
}

/* -------------------------------------------------------------------
 *  Abstract Room class
 *  Every room in the escape room is a "Room" that knows how to
 *  present a puzzle and check the player's answer.
 *  This is the core abstraction used for polymorphism: the Game
 *  class simply calls room.play(...) without caring which puzzle
 *  type it actually is.
 * ------------------------------------------------------------------- */
abstract class Room {
    protected String roomTitle;

    public Room(String roomTitle) {
        this.roomTitle = roomTitle;
    }

    public String getRoomTitle() {
        return roomTitle;
    }

    /**
     * Presents the puzzle to the player and returns true if the
     * player answered correctly, false otherwise.
     * Concrete subclasses implement the actual puzzle logic.
     */
    public abstract boolean play(Scanner sc);

    /**
     * Utility: safely reads an integer from the user, re-prompting
     * on invalid (non-numeric) input so the game never crashes.
     */
    protected int readInt(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a whole number.");
            }
        }
    }
}

/* -------------------------------------------------------------------
 *  Room 1 - Guess the Number
 * ------------------------------------------------------------------- */
class NumberGuessRoom extends Room {
    private int secretNumber;
    private static final int MAX_TRIES_PER_ROOM = 3; // hints allowed within the room

    public NumberGuessRoom() {
        super("Room 1 - Guess the Number");
        Random rand = new Random();
        secretNumber = rand.nextInt(10) + 1; // 1 to 10
    }

    @Override
    public boolean play(Scanner sc) {
        System.out.println("\n===== " + roomTitle + " =====");
        System.out.println("A glowing panel reads: \"I am a number between 1 and 10. Find me!\"");

        int attempts = 0;
        while (attempts < MAX_TRIES_PER_ROOM) {
            int guess = readInt(sc, "Enter your guess: ");
            attempts++;

            if (guess == secretNumber) {
                System.out.println("The panel beeps happily. Correct! The door creaks open...");
                return true;
            } else if (guess < secretNumber) {
                System.out.println("Too low! (" + (MAX_TRIES_PER_ROOM - attempts) + " tries left in this room)");
            } else {
                System.out.println("Too high! (" + (MAX_TRIES_PER_ROOM - attempts) + " tries left in this room)");
            }
        }
        System.out.println("The panel locks up. The correct number was " + secretNumber + ".");
        return false;
    }
}

/* -------------------------------------------------------------------
 *  Room 2 - Array Puzzle
 * ------------------------------------------------------------------- */
class ArrayPuzzleRoom extends Room {
    private int[] numbers;
    private int correctSum;

    public ArrayPuzzleRoom() {
        super("Room 2 - Array Puzzle");
        numbers = new int[]{4, 8, 15, 16, 23};
        correctSum = 0;
        for (int n : numbers) {
            correctSum += n;
        }
    }

    @Override
    public boolean play(Scanner sc) {
        System.out.println("\n===== " + roomTitle + " =====");
        System.out.print("A stone tablet shows an array: [");
        for (int i = 0; i < numbers.length; i++) {
            System.out.print(numbers[i]);
            if (i != numbers.length - 1) System.out.print(", ");
        }
        System.out.println("]");
        System.out.println("Riddle: What is the SUM of all elements in this array?");

        int answer = readInt(sc, "Your answer: ");
        if (answer == correctSum) {
            System.out.println("Correct! The array locks itself back together as a key...");
            return true;
        } else {
            System.out.println("Wrong! The correct sum was " + correctSum + ".");
            return false;
        }
    }
}

/* -------------------------------------------------------------------
 *  Room 3 - String Puzzle
 * ------------------------------------------------------------------- */
class StringPuzzleRoom extends Room {
    private String secretWord;
    private String reversedWord;

    public StringPuzzleRoom() {
        super("Room 3 - String Puzzle");
        secretWord = "escape";
        reversedWord = new StringBuilder(secretWord).reverse().toString();
    }

    @Override
    public boolean play(Scanner sc) {
        System.out.println("\n===== " + roomTitle + " =====");
        System.out.println("Carved into the wall: \"" + secretWord + "\"");
        System.out.println("Riddle: Type this word REVERSED to unlock the door.");

        System.out.print("Your answer: ");
        String answer = sc.nextLine().trim();

        if (answer.equalsIgnoreCase(reversedWord)) {
            System.out.println("Correct! The carved letters rearrange and the door swings open...");
            return true;
        } else {
            System.out.println("Wrong! The correct reversed word was \"" + reversedWord + "\".");
            return false;
        }
    }
}

/* -------------------------------------------------------------------
 *  Room 4 - Java MCQ Challenge
 * ------------------------------------------------------------------- */
class JavaMCQRoom extends Room {
    private String question;
    private String[] options;
    private int correctOptionIndex; // 1-based

    public JavaMCQRoom() {
        super("Room 4 - Java MCQ Challenge");
        question = "Which keyword is used to inherit a class in Java?";
        options = new String[]{"implements", "extends", "inherits", "instanceof"};
        correctOptionIndex = 2; // "extends"
    }

    @Override
    public boolean play(Scanner sc) {
        System.out.println("\n===== " + roomTitle + " =====");
        System.out.println("The final door has a quiz lock:");
        System.out.println(question);
        for (int i = 0; i < options.length; i++) {
            System.out.println((i + 1) + ". " + options[i]);
        }

        int choice = readInt(sc, "Enter option number (1-" + options.length + "): ");
        if (choice == correctOptionIndex) {
            System.out.println("Correct! The final door slides open. Freedom awaits!");
            return true;
        } else {
            String correctText = options[correctOptionIndex - 1];
            System.out.println("Wrong! The correct answer was: " + correctText);
            return false;
        }
    }
}

/* -------------------------------------------------------------------
 *  EscapeRoomGame class
 *  Drives the menu, holds the sequence of rooms, and runs the
 *  game loop that ties everything together.
 * ------------------------------------------------------------------- */
public class EscapeRoomGame {
    private Scanner sc;
    private Player player;
    private Room[] rooms;

    public EscapeRoomGame() {
        sc = new Scanner(System.in);
    }

    /** Shows the main menu and routes to the chosen action. */
    public void showMainMenu() {
        boolean exitProgram = false;

        while (!exitProgram) {
            System.out.println("\n============================");
            System.out.println("        ESCAPE ROOM");
            System.out.println("============================");
            System.out.println("1. Start Game");
            System.out.println("2. Instructions");
            System.out.println("3. Exit");
            System.out.print("Choose an option: ");

            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1":
                    startGame();
                    break;
                case "2":
                    showInstructions();
                    break;
                case "3":
                    System.out.println("Thanks for playing. Goodbye!");
                    exitProgram = true;
                    break;
                default:
                    System.out.println("Invalid choice! Please enter 1, 2, or 3.");
            }
        }
        sc.close();
    }

    private void showInstructions() {
        System.out.println("\n----- INSTRUCTIONS -----");
        System.out.println("You are trapped in an escape room with 4 locked doors.");
        System.out.println("Solve the puzzle in each room to move to the next one.");
        System.out.println("You start with 3 lives. A wrong answer costs 1 life.");
        System.out.println("Lose all lives -> Game Over.");
        System.out.println("Clear all 4 rooms -> You escape and win!");
    }

    /** Sets up a fresh player and room sequence, then runs the game loop. */
    private void startGame() {
        System.out.print("\nEnter your name, adventurer: ");
        String name = sc.nextLine().trim();
        if (name.isEmpty()) {
            name = "Player";
        }

        player = new Player(name, 3);
        rooms = new Room[]{
                new NumberGuessRoom(),
                new ArrayPuzzleRoom(),
                new StringPuzzleRoom(),
                new JavaMCQRoom()
        };

        System.out.println("\nWelcome, " + player.getName() + "! You wake up in a locked room...");
        System.out.println("Lives remaining: " + player.getLives());

        int currentRoomIndex = 0;
        boolean gameWon = false;

        while (currentRoomIndex < rooms.length) {
            if (!player.isAlive()) {
                break;
            }

            Room currentRoom = rooms[currentRoomIndex];
            boolean solved = currentRoom.play(sc); // polymorphic call

            if (solved) {
                currentRoomIndex++;
                if (currentRoomIndex < rooms.length) {
                    System.out.println("Lives remaining: " + player.getLives());
                }
            } else {
                player.loseLife();
                System.out.println("You lost a life! Lives remaining: " + player.getLives());
                if (!player.isAlive()) {
                    break;
                }
                System.out.println("The room resets... try again!");
            }
        }

        if (currentRoomIndex == rooms.length) {
            gameWon = true;
        }

        printResult(gameWon);
    }

    private void printResult(boolean gameWon) {
        System.out.println("\n============================");
        if (gameWon) {
            System.out.println("     YOU ESCAPED!");
            System.out.println("Congratulations, " + player.getName() + "! You cleared all 4 rooms.");
        } else {
            System.out.println("     GAME OVER");
            System.out.println("You ran out of lives, " + player.getName() + ". Better luck next time!");
        }
        System.out.println("============================");
    }

    public static void main(String[] args) {
        EscapeRoomGame game = new EscapeRoomGame();
        game.showMainMenu();
    }
}
