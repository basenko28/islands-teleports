package islands;

import org.junit.Test;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.List;
import javax.swing.SwingUtilities;
import static org.junit.Assert.*;

public class LevelTest {
    @Test
    public void generation() {
        Generator generator = new Generator();
        for (int i = 0; i < 100; i++) {
            Level level = generator.generate();
            int count = level.islands().size();
            assertTrue(count >= 6);
            assertEquals(count + 2, level.portals.size());
            assertTrue(level.route().time() > 0);
            for (int j = count - 1; j < level.portals.size(); j++) {
                level.portals.get(j).setEnabled(false);
            }
            for (List<Integer> part : level.islands()) {
                level.finish = part.get(0);
                assertTrue(level.route().time() >= 0);
            }
        }
    }

    @Test
    public void pricesAndDisconnection() {
        Level level = new Level();
        Arrays.fill(level.tiles, Level.Tile.WATER);
        level.start = 0;
        level.finish = 6;
        for (int cell : new int[]{0, 1, 5, 6}) {
            level.tiles[cell] = Level.Tile.LAND;
        }
        Teleport direct = new Teleport(6, 0, 12);
        Teleport shortcut = new Teleport(1, 5, 2);
        level.portals.add(direct);
        level.portals.add(shortcut);
        assertEquals(2, level.islands().size());
        assertEquals(List.of(0, 1, 5, 6), level.route().path());
        assertEquals(4, level.route().time());
        direct.setTime(3);
        assertEquals(List.of(0, 6), level.route().path());
        direct.setEnabled(false);
        assertEquals(4, level.route().time());
        shortcut.setEnabled(false);
        assertEquals(-1, level.route().time());
        level.finish = level.start;
        assertEquals(0, level.route().time());
    }

    @Test
    public void bordersAndRocks() {
        Level level = new Level();
        Arrays.fill(level.tiles, Level.Tile.WATER);
        level.tiles[29] = level.tiles[30] = Level.Tile.LAND;
        assertEquals(2, level.islands().size());
        level.start = 30;
        level.finish = 32;
        level.tiles[32] = Level.Tile.LAND;
        level.tiles[31] = Level.Tile.ROCK;
        assertEquals(-1, level.route().time());
        level.tiles[31] = Level.Tile.LAND;
        assertEquals(2, level.route().time());
    }

    @Test
    public void drawInterface() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            GamePanel panel = new GamePanel();
            panel.setSize(panel.getPreferredSize());
            panel.doLayout();
            BufferedImage image = new BufferedImage(1000, 800, BufferedImage.TYPE_INT_RGB);
            var graphics = image.createGraphics();
            panel.paint(graphics);
            graphics.dispose();
        });
    }
}
