package io.github.goosegame.Util;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;

public class TextUtil {
    /**
     * Takes parameters and generates a bitmap font of the desired color and size from a ttf font
     * @param color color of font
     * @param size size of font
     * @return bitmap font
     */
    public static BitmapFont getFont(Color color, int size) {
        // creates a ttf to bitmap font generator
        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("TTFont.ttf"));  // font file name
        FreeTypeFontGenerator.FreeTypeFontParameter fontParam = new FreeTypeFontGenerator.FreeTypeFontParameter();

        fontParam.size = size;         // font size
        fontParam.color = color;       // font color

        BitmapFont font = generator.generateFont(fontParam); // takes params with ttf font to generate bitmap font
        generator.dispose();

        return font;
    }

    public static void scaleText(BitmapFont font) {
        font.getData().setScale(ScreenUtil.screenScale());
    }
}
