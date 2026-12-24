package thaumcraft.client.gui;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.FontRenderer;

/**
 * Перенос строк по настоящей ширине юникодных глифов.
 *
 * Ванильный {@code FontRenderer.getCharWidth} отбрасывает половину пикселя у
 * каждой буквы, а рисует её полностью: кириллическая строка на 139 пикселей
 * выходила за край страницы на 10-20.
 */
final class BookTextWrapper {
    private static final int GLYPHS = 65536;

    private final byte[] glyphs;

    BookTextWrapper(byte[] glyphs) {
        this.glyphs = glyphs;
    }

    /** Содержимое {@code minecraft:font/glyph_sizes.bin}. */
    static BookTextWrapper read(InputStream stream) throws IOException {
        byte[] glyphs = new byte[GLYPHS];
        new DataInputStream(stream).readFully(glyphs);
        return new BookTextWrapper(glyphs);
    }

    /** То же смещение, на которое рендерер сдвигает перо после буквы. */
    float charWidth(char c) {
        if (c == ' ' || c == '\u00a0') {
            return 4.0F;
        }
        int glyph = this.glyphs[c] & 255;
        return glyph == 0 ? 0.0F : ((glyph & 15) + 1 - (glyph >>> 4)) / 2.0F + 1.0F;
    }

    List<String> wrap(String text, int width) {
        List<String> lines = new ArrayList<String>();
        String format = "";
        for (String paragraph : text.split("\n", -1)) {
            String rest = format + paragraph;
            int end = this.fittingLength(rest, width);
            while (end < rest.length()) {
                String line = rest.substring(0, end);
                lines.add(line);
                int next = rest.charAt(end) == ' ' ? end + 1 : end;
                rest = FontRenderer.getFormatFromString(line) + rest.substring(next);
                end = this.fittingLength(rest, width);
            }
            lines.add(rest);
            format = FontRenderer.getFormatFromString(rest);
        }
        return lines;
    }

    /** Сколько символов помещается; по возможности до последнего пробела. */
    private int fittingLength(String text, int width) {
        float used = 0.0F;
        int space = -1;
        boolean bold = false;
        boolean visible = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\u00a7' && i + 1 < text.length()) {
                char code = Character.toLowerCase(text.charAt(++i));
                if (code == 'l') {
                    bold = true;
                } else if (code == 'r' || "0123456789abcdef".indexOf(code) >= 0) {
                    bold = false;
                }
                continue;
            }
            if (c == ' ' && visible) {
                space = i;
            }
            float advance = this.charWidth(c);
            used += bold && advance > 0.0F ? advance + 1.0F : advance;
            if (used > width && visible && c != ' ') {
                return space > 0 ? space : i;
            }
            visible = true;
        }
        return text.length();
    }
}
