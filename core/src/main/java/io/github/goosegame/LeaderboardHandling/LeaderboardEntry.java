package io.github.goosegame.LeaderboardHandling;

import java.util.Locale;

public class LeaderboardEntry {
    private String name = "Player";        // name of player
    private int score = 0;                 // players score obtained
    private int time = 300;                // in seconds that the player took to beat the game

    public LeaderboardEntry() {
    }

    public LeaderboardEntry(String name, int score, int time) throws IllegalArgumentException {
        if (name == null) throw new IllegalArgumentException("Null values not allowed here.");

        this.name = name.trim();
        this.score = score;
        this.time = time;
    }

    public String getName() { return name; }
    public void setName(String name) {
        if (name != null)
            this.name = name.trim();
        else this.name = "Player";
    }

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
    public int getTime() { return time; }
    public void setTime(int time) { this.time = time; }
}
