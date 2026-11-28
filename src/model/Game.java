
package model;

public class Game {

    private Player player1;
    private Player player2;

    private int currentTurn;

    private Player winner;

    public Game(String name1, String name2) {

        player1 = new Player(name1);
        player2 = new Player(name2);

        currentTurn = 0;
        winner = null;
    }

    // Access players
    public Player getPlayer1() {
        return player1;
    }

    public Player getPlayer2() {
        return player2;
    }

    // Get current player
    public Player getCurrentPlayer() {

        return currentTurn == 0 ? player1 : player2;
    }

    // Get opponent
    private Player getOpponent() {

        return currentTurn == 0 ? player2 : player1;
    }

    // Place a ship for a player
    public boolean placePlayerShip(
            int playerNumber,
            String shipName,
            int size,
            int row,
            int col,
            boolean horizontal) {

        if (winner != null) {
            return false;
        }

        Player player;

        if (playerNumber == 1) {
            player = player1;
        }
        else if (playerNumber == 2) {
            player = player2;
        }
        else {
            return false;
        }

        Ship ship = new Ship(shipName, size);

        return player.getBoard().placeShip(
            row, col, ship, horizontal
        );
    }

    // Start attacking
    public String makeAttack(int row, int col) {

        if (winner != null) {
            return "GAME OVER";
        }

        Player opponent = getOpponent();

        String result = opponent.getBoard().attack(row, col);

        if (result.equals("INVALID") ||
            result.equals("ALREADY ATTACKED")) {
            return result;
        }

        if (result.startsWith("HIT")) {

            getCurrentPlayer().increaseScore();

            if (opponent.getBoard().allShipsDestroyed()) {
                winner = getCurrentPlayer();
            }
        }

        // Switch turn after every valid attack
        currentTurn = 1 - currentTurn;

        return result;
    }

    // Get winner
    public Player getWinner() {
        return winner;
    }

    // Check whether game is over
    public boolean isGameOver() {
        return winner != null;
    }

    // Display game status
    public void displayStatus() {

        System.out.println("\n----- GAME STATUS -----");

        player1.displayInfo();
        player2.displayInfo();

        if (winner != null) {
            System.out.println("Winner: " + winner.getName());
        }
        else {
            System.out.println(
                "Current Turn: " + getCurrentPlayer().getName()
            );
        }
    }

    // Start a rematch
    public void rematch() {

        player1.reset();
        player2.reset();

        currentTurn = 0;
        winner = null;

        System.out.println("\nREMATCH STARTED!");
        System.out.println("Both players must place their ships again.");
    }
}
