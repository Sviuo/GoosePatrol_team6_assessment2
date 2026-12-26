package io.github.goosegame.LeaderboardHandling;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonWriter;

/**
 * Class to deal with the current leaderboard and provides methods for
 * interacting with the leaderboard stored as a JSON file
 */
public class Leaderboard {
    public static final int MAX_ENTRIES = 5;
    private static final String DEFAULT_FILE = "leaderboard.json";

    private final FileHandle file;
    private final Json json;
    private final Array<LeaderboardEntry> entries = new Array<>();

    public Leaderboard() {
        this(DEFAULT_FILE);
    }

    public Leaderboard(String fileName) {
        // Initialises json object and gets the file we are reading into file variable
        file = Gdx.files.local(fileName);
        json = new Json();
        json.setOutputType(JsonWriter.OutputType.json);
        json.setUsePrototypes(false);
        load();
    }

    /**
     * tries to read the file and store the entries obtained in the entries array
     */
    public void load() {
        // clear any old entries
        entries.clear();

        // If file doesn't exist return early
        if (!file.exists()) {
            save();
            return;
        }

        // read and store each entry from read data from file
        // if empty return early
        try {
            String read = file.readString("UTF-8").trim();
            if (read.isEmpty()) {
                save();
                return;
            }

            @SuppressWarnings("unchecked")
            Array<LeaderboardEntry> loaded = json.fromJson(Array.class, LeaderboardEntry.class, read);
            // adds each entry to entries array
            if (loaded != null) {
                for (int i = 0; i < loaded.size; ++i) {
                    LeaderboardEntry entry = loaded.get(i);
                    if (entry != null) {
                        entries.add(entry);
                    }
                }
            }
            sortAndTrim();
        } catch (Exception e) {
            Gdx.app.error("Leaderboard", "Failed to parse JSON, resetting leaderboard.", e);
            entries.clear();
            save();
        }
    }

    /**
     * Used to save JSON after any changes may have been made
     */
    public void save() {
        sortAndTrim();
        // Converts entries to string for JSON file and formats it
        String raw = json.toJson(entries, Array.class, LeaderboardEntry.class);
        String formatted = json.prettyPrint(raw) + System.lineSeparator();
        file.writeString(formatted, false, "UTF-8");
    }

    /**
     * Checks if given score beats any entry on the leaderboard
     * If score == an existing score and beats its time also return true
     * @param score score the check against entries
     * @param time secondary thing to check in case of a draw
     * @return true if score beats at least 1 entry
     */
    public boolean beatsEntry(int score, int time) {
        if (entries.size < MAX_ENTRIES) return true;
        for (int i = 0; i < entries.size; ++i) {
            if (score > entries.get(i).getScore()) {
                return true;
            }
            // If same score but less time, return true
            if (score == entries.get(i).getScore())
                if (time < entries.get(i).getTime())
                    return true;
        }
        return false;
    }

    /**
     * Attempts to add new entry to leaderboard
     * @param name name associated with entry
     * @param score score associated with entry
     * @param time time associated with entry
     * @return true on success
     */
    public boolean updateLeaderboard(String name, int score, int time) {
        if (!beatsEntry(score, time)) return false;

        // cleans name given
        String cleanName;
        if (name == null || name.trim().isEmpty()) cleanName = "Player";
        else cleanName = name.trim();
        entries.add(new LeaderboardEntry(cleanName, score, time));
        sortAndTrim();
        save();
        return true;
    }

    /**
     * Sorts entries array to be in order of score highest to lowest
     * If 2 entries draw, the entry with a lower time gets the better position on the leaderboard
     */
    private void sortAndTrim() {
        // selection sort
        for (int i = 0; i < entries.size; ++i) {
            for (int j = i + 1; j < entries.size; ++j) {
                LeaderboardEntry a = entries.get(i);
                LeaderboardEntry b = entries.get(j);
                boolean shouldSwap = false;

                if (b.getScore() > a.getScore()) {
                    shouldSwap = true;
                } else if (b.getScore() == a.getScore() && b.getTime() < a.getTime()) {
                    shouldSwap = true;
                }

                if (shouldSwap) {
                    entries.set(i, b);
                    entries.set(j, a);
                }
            }
        }

        while (entries.size > MAX_ENTRIES) {
            entries.pop();
        }
    }

    // --- Getters --- //
    public Array<LeaderboardEntry> getEntries() {
        return entries;
    }
    public LeaderboardEntry getEntry(int index) {
        if (index < 0 || index >= entries.size) return null;
        return entries.get(index);
    }
    public int size() {
        return entries.size;
    }
}

