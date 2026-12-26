package io.github.goosegame.Util;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;

/**
 * Utility for dealing with tff->bitmap font
 */
public class TextUtil {
    /**
     * Takes params and gets a font from it
     * @param fontPath file path for a ttf font
     * @param color desired color of produced bitmap font
     * @param size desired size of produced bitmap font
     * @return bitmap font
     */
    public static BitmapFont getFont(String fontPath, Color color, int size, float borderWidth, Color borderColor) {
        FreeTypeFontGenerator generator = createGenerator(fontPath);                 // gets font generator
        BitmapFont font = getFont(generator, color, size, borderWidth, borderColor); // takes params with ttf font to generate bitmap font
        generator.dispose();

        return font;
    }

    /**
     * Takes params and gets a font from it
     * @param generator generator to create the bitmap font
     * @param color desired color of produced bitmap font
     * @param size desired size of produced bitmap font
     * @param borderWidth can be 0, draws a border around a font
     * @param borderColor can be null, draws a border around a font
     * @return bitmap font
     */
    public static BitmapFont getFont(FreeTypeFontGenerator generator, Color color, int size, float borderWidth, Color borderColor) {
        FreeTypeFontGenerator.FreeTypeFontParameter fontParam = new FreeTypeFontGenerator.FreeTypeFontParameter();
        fontParam.size = size;
        fontParam.color = color;

        if (borderColor != null && borderWidth != 0) {
            fontParam.borderWidth = borderWidth;
            fontParam.borderColor = borderColor;
            fontParam.borderStraight = false;
        }

        return generator.generateFont(fontParam);
    }

    /**
     * Scales text for fine-tuning. Scaling text this way reduces quality
     * so if a much larger or smaller text is needed just generate a new bitmap font
     * @param font target font
     * @param scale scale amount
     */
    public static void scaleFont(BitmapFont font, float scale) {
        if (font != null && scale != 0f) {
            font.getData().setScale(scale);
        }
    }

    /**
     * Creating a generator separately allows easy generation of multiple
     * Bitmap fonts of the same ttf font.
     * @param fontPath file path for the ttf font
     * @return generator used in getFont(generator, color, size)
     */
    public static FreeTypeFontGenerator createGenerator(String fontPath) {
        return new FreeTypeFontGenerator(Gdx.files.internal(fontPath));
    }

}
