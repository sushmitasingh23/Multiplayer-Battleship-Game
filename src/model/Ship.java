
package model;

public class Ship {

    private String name;
    private int size;
    private int hits;

    // Constructor
    public Ship(String name, int size) {

        if (size <= 0) {
            throw new IllegalArgumentException(
                "Ship size must be positive"
            );
        }

        this.name = name;
        this.size = size;
        this.hits = 0;
    }

    public String getName() {
        return name;
    }

    public int getSize() {
        return size;
    }

    public int getHits() {
        return hits;
    }

    // Register one successful hit
    public void hit() {

        if (!isSunk()) {
            hits++;
        }
    }

    // Check if ship is destroyed
    public boolean isSunk() {
        return hits >= size;
    }

    // Reset ship for rematch
    public void reset() {
        hits = 0;
    }

    public void displayInfo() {

        System.out.println("Ship: " + name);
        System.out.println("Size: " + size);
        System.out.println("Hits: " + hits);
        System.out.println("Destroyed: " + isSunk());
    }
}
