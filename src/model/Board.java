
package model;

import java.util.ArrayList;

public class Board {

    private static final int SIZE = 10;

    // Stores actual Ship objects
    private Ship[][] shipGrid;

    // Tracks attacked positions
    private boolean[][] attacked;

    // Stores all ships on this board
    private ArrayList<Ship> ships;

    // Constructor
    public Board() {

        shipGrid = new Ship[SIZE][SIZE];
        attacked = new boolean[SIZE][SIZE];
        ships = new ArrayList<>();
    }

    // Place a ship horizontally or vertically
    public boolean placeShip(
            int row, int col, Ship ship, boolean horizontal) {

        if (ship == null || ship.getSize() <= 0) {
            return false;
        }

        if (row < 0 || col < 0 ||
            row >= SIZE || col >= SIZE) {
            return false;
        }

        // Check whether ship fits inside the board
        if (horizontal && col + ship.getSize() > SIZE) {
            return false;
        }

        if (!horizontal && row + ship.getSize() > SIZE) {
            return false;
        }

        // Check overlapping positions
        for (int i = 0; i < ship.getSize(); i++) {

            int r = horizontal ? row : row + i;
            int c = horizontal ? col + i : col;

            if (shipGrid[r][c] != null) {
                return false;
            }
        }

        // Place ship in the grid
        for (int i = 0; i < ship.getSize(); i++) {

            int r = horizontal ? row : row + i;
            int c = horizontal ? col + i : col;

            shipGrid[r][c] = ship;
        }

        ships.add(ship);

        return true;
    }

    // Attack a position
    public String attack(int row, int col) {

        if (row < 0 || col < 0 ||
            row >= SIZE || col >= SIZE) {
            return "INVALID";
        }

        if (attacked[row][col]) {
            return "ALREADY ATTACKED";
        }

        attacked[row][col] = true;

        Ship target = shipGrid[row][col];

        if (target != null) {

            target.hit();

            if (target.isSunk()) {
                return "HIT - " + target.getName() + " DESTROYED";
            }

            return "HIT";
        }

        return "MISS";
    }

    // Count remaining unhit ship cells
    public int remainingShips() {

        int count = 0;

        for (Ship ship : ships) {
            count += ship.getSize() - ship.getHits();
        }

        return count;
    }

    // Check whether all ships are destroyed
    public boolean allShipsDestroyed() {

        return !ships.isEmpty() && remainingShips() == 0;
    }

    // Display board
    public void displayBoard(boolean showShips) {

        System.out.print("   ");

        for (int j = 0; j < SIZE; j++) {
            System.out.printf("%2d ", j);
        }

        System.out.println();

        for (int i = 0; i < SIZE; i++) {

            System.out.printf("%2d ", i);

            for (int j = 0; j < SIZE; j++) {

                if (attacked[i][j] && shipGrid[i][j] != null) {
                    System.out.print(" H ");
                }
                else if (attacked[i][j]) {
                    System.out.print(" M ");
                }
                else if (showShips && shipGrid[i][j] != null) {
                    System.out.print(" S ");
                }
                else {
                    System.out.print(" ~ ");
                }
            }

            System.out.println();
        }
    }

    // Reset board for a new game
    public void reset() {

        shipGrid = new Ship[SIZE][SIZE];
        attacked = new boolean[SIZE][SIZE];
        ships.clear();
    }
    public int getShipCount() {
        return ships.size();
    }
}
