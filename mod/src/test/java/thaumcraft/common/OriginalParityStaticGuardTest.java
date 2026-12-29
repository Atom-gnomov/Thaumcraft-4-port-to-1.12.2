package thaumcraft.common;

import org.junit.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Behaviour of the original that the port had lost (1.2.8.4). */
public class OriginalParityStaticGuardTest {

    private static final String MAIN = "src/main/java/thaumcraft/";

    @Test
    public void warpEventsRollEveryTwoThousandTicksAndNotUnderTheWard() throws IOException {
        String source = read("common/lib/events/EventHandlerEntity.java");
        assertTrue(source.contains("player.ticksExisted % 2000 == 0"));
        assertTrue(source.contains("!player.isPotionActive(Config.potionWarpWard)"));
        assertTrue(source.contains("!Config.wuss && player.ticksExisted > 0"));
    }

    @Test
    public void everyChangeOfWarpRefillsTheCounter() throws IOException {
        String source = read("common/Thaumcraft.java");
        assertTrue(source.contains("knowledge.setWarpCounter(knowledge.getTotalWarp());"));
        assertTrue(source.contains("warpChanged(player, knowledge, temporary ? 2 : 0, amount);"));
        assertTrue(source.contains("warpChanged(player, knowledge, 1, amount);"));
    }

    @Test
    public void flightBanReachesTheClient() throws IOException {
        String source = read("common/lib/events/EventHandlerEntity.java");
        int tick = source.indexOf("public void onLivingUpdate(");
        int bounds = source.indexOf("enforceHoverFlightBounds(", tick);
        int serverOnly = source.indexOf("world.isRemote", tick);
        assertTrue(bounds > tick && bounds < serverOnly);
        assertTrue(source.contains("player.sendPlayerAbilities();"));
    }

    /** A dedicated server has no player language: it would answer in English. */
    @Test
    public void whispersAreTranslatedByTheClient() throws IOException {
        String source = read("common/lib/WarpEvents.java");
        assertTrue(source.contains("whisper(player, \"warp.text.2\");"));
        assertTrue(!source.contains("translateToLocal"));
    }

    @Test
    public void eatingBrainsWarps() throws IOException {
        String source = read("common/items/ItemZombieBrain.java");
        assertTrue(source.contains("super(4, 0.2F, true);"));
        assertTrue(source.contains("Thaumcraft.addStickyWarpToPlayer(player, 1);"));
        assertTrue(source.contains("Thaumcraft.addWarpToPlayer(player, 1 + world.rand.nextInt(3), true);"));
    }

    @Test
    public void runicShieldHasItsBar() throws IOException {
        assertTrue(read("client/lib/RenderEventHandler.java")
                .contains("this.shieldHandler.handleRunicShieldBar(mc, event.getResolution());"));
    }

    @Test
    public void filteredTubeDoesNotPullAnotherAspectIntoItself() throws IOException {
        assertTrue(read("common/tiles/TileTube.java")
                .contains("if (filter != null && this.getEssentiaAmount(dir) > 0 && this.getEssentiaType(dir) != null"));
    }

    /** Names from 1.7 are not registered in 1.12: such a lookup returns null and nothing is played. */
    @Test
    public void noSoundIsLookedUpByItsOldName() throws IOException {
        Pattern old = Pattern.compile("ResourceLocation\\(\"(game|random|mob|liquid|dig|step)\\.");
        List<String> found;
        try (Stream<Path> files = Files.walk(Paths.get(MAIN))) {
            found = files.filter(path -> path.toString().endsWith(".java"))
                    .filter(path -> old.matcher(text(path)).find())
                    .map(Path::toString).collect(Collectors.toList());
        }
        assertEquals("[]", found.toString());
    }

    private static String read(String path) {
        return text(Paths.get(MAIN + path));
    }

    private static String text(Path path) {
        try {
            return new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }
}
