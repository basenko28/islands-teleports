package islands;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import static islands.Level.*;

public class Generator {
    private final Random random = new Random();

    public Level generate() {
        Level level = new Level();
        Arrays.fill(level.tiles, Tile.WATER);
        for (int y = 4; y < HEIGHT; y += 9) {
            for (int x = 5; x < WIDTH; x += 10) {
                int radius = 3 + random.nextInt(2);
                for (int dy = -3; dy <= 3; dy++) {
                    for (int dx = -4; dx <= 3; dx++) {
                        int limit = radius + random.nextInt(3) - 1;
                        if (dx * dx + dy * dy <= limit * limit) {
                            level.tiles[(y + dy) * WIDTH + x + dx] = Tile.LAND;
                        }
                    }
                }
            }
        }
        for (List<Integer> part : level.islands()) {
            if (part.size() < 12) {
                for (int cell : part) {
                    level.tiles[cell] = Tile.WATER;
                }
            }
        }
        level.start = 4 * WIDTH + 5;
        level.finish = 13 * WIDTH + 25;
        connect(level);
        return level;
    }

    public void connect(Level level) {
        List<List<Integer>> parts = level.islands();
        for (List<Integer> part : parts) {
            Collections.shuffle(part, random);
        }
        level.portals.clear();
        for (int i = 1; i < parts.size(); i++) {
            add(level, parts.get(i - 1), parts.get(i));
        }
        for (int i = 0; i + 2 < parts.size() && level.portals.size() < parts.size() + 2; i++) {
            List<Integer> a = parts.get(i);
            List<Integer> b = parts.get(i + 2);
            add(level, a, b);
        }
    }

    private int take(List<Integer> cells) {
        return cells.size() == 1 ? cells.get(0) : cells.remove(cells.size() - 1);
    }

    private void add(Level level, List<Integer> a, List<Integer> b) {
        int from = take(a);
        int to = take(b);
        level.portals.add(new Teleport(from, to, 2 + random.nextInt(14)));
    }
}
