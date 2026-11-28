
import model.Game;

public class Main {

    public static void main(String[] args) {

        Game game = new Game("Player A", "Player B");

        System.out.println("===== BATTLESHIP GAME =====");

        // STEP 1: Place Player A's ships
        System.out.println("\nPlacing Player A's ships:");

        System.out.println(
            game.placePlayerShip(1, "Destroyer", 2, 1, 1, true)
        );

        // STEP 2: Place Player B's ships
        System.out.println("\nPlacing Player B's ships:");

        System.out.println(
            game.placePlayerShip(2, "Cruiser", 2, 4, 2, true)
        );

        // STEP 3: Display boards
        System.out.println("\nPlayer A's Board:");

        game.getPlayer1().getBoard().displayBoard(true);

        System.out.println("\nPlayer B's Board:");

        game.getPlayer2().getBoard().displayBoard(true);

        // STEP 4: Player A attacks Player B
        System.out.println("\nPlayer A attacks:");

        System.out.println(game.makeAttack(4, 2));

        game.displayStatus();

        // STEP 5: Player B attacks Player A
        System.out.println("\nPlayer B attacks:");

        System.out.println(game.makeAttack(8, 8));

        game.displayStatus();

        // STEP 6: Player A attacks again
        System.out.println("\nPlayer A attacks again:");

        System.out.println(game.makeAttack(4, 3));

        game.displayStatus();

        // STEP 7: Check winner
        if (game.isGameOver()) {

            System.out.println("\nWINNER: "
                + game.getWinner().getName());
        }

        // STEP 8: Rematch
        game.rematch();

        game.displayStatus();
    }
}
