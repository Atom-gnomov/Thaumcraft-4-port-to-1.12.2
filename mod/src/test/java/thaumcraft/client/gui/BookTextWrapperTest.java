package thaumcraft.client.gui;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.gui.FontRenderer;
import org.junit.BeforeClass;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class BookTextWrapperTest {
    private static BookTextWrapper wrapper;

    @BeforeClass
    public static void readGlyphs() throws IOException {
        try (InputStream in = FontRenderer.class.getResourceAsStream("/assets/minecraft/font/glyph_sizes.bin")) {
            wrapper = BookTextWrapper.read(in);
        }
    }

    private static float drawn(String line) {
        float width = 0;
        for (int i = 0; i < line.length(); i++) {
            if (line.charAt(i) == '\u00a7') i++;
            else width += wrapper.charWidth(line.charAt(i));
        }
        return width;
    }

    @Test
    public void everyResearchPageLineShouldFitThePage() throws IOException {
        for (String lang : new String[]{"ru_ru", "en_us"}) {
            for (String entry : Files.readAllLines(Paths.get("src/main/resources/assets/thaumcraft/lang/" + lang + ".lang"),
                    StandardCharsets.UTF_8)) {
                if (!entry.startsWith("tc.research_page.")) continue;
                String text = entry.substring(entry.indexOf('=') + 1).replaceAll("<IMG>.*?</IMG>|<LINE/?>|<BR/?>", "\n");
                for (String line : wrapper.wrap(text, 139)) {
                    assertTrue(entry.substring(0, entry.indexOf('=')) + ": " + line, drawn(line.trim()) <= 139.0F);
                }
            }
        }
    }

    @Test
    public void wrappingShouldKeepWordsBlankLinesAndFormatting() {
        assertEquals(Arrays.asList("a", "", "b"), wrapper.wrap("a\n\nb", 139));
        String text = "\u00a7lЖирный текст, который не помещается в одну строку страницы книги";
        List<String> lines = wrapper.wrap(text, 100);
        assertTrue(lines.size() > 1);
        assertTrue(lines.get(1).startsWith("\u00a7l"));
        assertEquals(text.replace("\u00a7l", ""), String.join(" ", lines).replace("\u00a7l", ""));
    }

    @Test
    public void wordLongerThanLineShouldBeCutNotLoopForever() {
        String word = String.join("", java.util.Collections.nCopies(60, "ш"));
        assertEquals(word, String.join("", wrapper.wrap(word, 50)));
    }
}
