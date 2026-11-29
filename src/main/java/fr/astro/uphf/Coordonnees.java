package fr.astro.uphf;

import java.util.Objects;
import java.util.Random;

public final class Coordonnees implements Comparable<Coordonnees> {
    private final int x;
    private final int y;

    public Coordonnees(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public Coordonnees(int largeur, int hauteur, Random random) {
        this.x = random.nextInt(largeur);
        this.y = random.nextInt(hauteur);
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Coordonnees that = (Coordonnees) o;
        return x == that.x && y == that.y;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }

    @Override
    public int compareTo(Coordonnees autre) {
        if (this.x != autre.x) {
            return Integer.compare(this.x, autre.x);
        }
        return Integer.compare(this.y, autre.y);
    }

    @Override
    public String toString() {
        return "(" + x + ", " + y + ")";
    }
}