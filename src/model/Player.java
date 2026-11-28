
package model;

public class Player {

    private String name;
    private Board board;
    private int score;

    public Player(String name) {

        this.name = name;
        this.board = new Board();
        this.score = 0;
    }

    public String getName() {
        return name;
    }

    public Board getBoard() {
        return board;
    }

    public int getScore() {
        return score;
    }

    public void increaseScore() {
        score++;
    }

    // Reset player for rematch
    public void reset() {

        board = new Board();
        score = 0;
    }

    public void displayInfo() {

        System.out.println("Player: " + name);
        System.out.println("Score: " + score);
    }
}
