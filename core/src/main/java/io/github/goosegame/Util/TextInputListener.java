package io.github.goosegame.Util;

import com.badlogic.gdx.InputAdapter;

/**
 * Class to deal with keyboard TEXT entry - not just all input
 * Captures typed characters into a StringBuilder while writing is enabled,
 * supporting backspace and normal shifted characters (e.g. Shift+1 -> '!').
 */
public class TextInputListener extends InputAdapter {
    private final StringBuilder text = new StringBuilder();    // current typed text
    private final int maxLength;                               // max chars allowed (-1 = no limit)

    // State flags
    private boolean writingEnabled;                            // true when typing should update text

    // --- Constructors --- //
    /**
     * Creates listener with no maxlength
     */
    public TextInputListener() {
        this(-1);
        writingEnabled = false;
    }
    /**
     * @param maxLength creates listener with specified max length
     */
    public TextInputListener(int maxLength) {
        this.maxLength = maxLength;
        writingEnabled = false;
    }


    // --- Methods --- //
    /**
     * Appends typed character. Removes last character if backspace / Del key pressed
     * @param character typed character
     * @return true if character was used - whilst write enabled
     */
    @Override
    public boolean keyTyped(char character) {
        if (!writingEnabled) return false;

        // Backspace / Del removes last char
        if (character == '\b' || character == 127) {
            if (!text.isEmpty()) text.deleteCharAt(text.length() - 1);
            return true;
        }

        // Ignores control chars (null char, Del, backspace etc... )
        if (Character.isISOControl(character)) return false;

        // Keeps within max length - < 0 means negatives give infinite length
        if (maxLength < 0 || text.length() < maxLength) {
            text.append(character);
        }
        return true;
    }

    /**
     * Clears all stored text
     */
    public void clear() {
        text.setLength(0);
    }

    // --- Getters and Setters --- //
    public String getText() { return text.toString(); }
    public void setText(String value) {
        text.setLength(0);
        if (value == null) return;
        if (maxLength >= 0 && value.length() > maxLength) text.append(value, 0, maxLength);
        else text.append(value);
    }
    public boolean isWritingEnabled() { return writingEnabled; }
    public void toggleWriting() {writingEnabled = !writingEnabled; }
}

