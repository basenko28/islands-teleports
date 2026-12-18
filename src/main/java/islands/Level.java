package islands;

import java.util.ArrayList;
import java.util.List;

public class Level {
    public static final int WIDTH = 30;
    public static final int HEIGHT = 18;
    public enum Tile { WATER, LAND, ROCK }

    final Tile[] tiles = new Tile[WIDTH * HEIGHT];
    final List<Teleport> portals = new ArrayList<>();
    int start;
    int finish;

    public int portalAt(int cell) {
        for (int i = 0; i < portals.size(); i++) {
            if (portals.get(i).contains(cell)) {
                return i;
            }
        }
        return -1;
    }

    private Graph walkingGraph() {
        Graph graph = new Graph(tiles.length);
        for (int i = 0; i < tiles.length; i++) {
            if (tiles[i] != Tile.LAND) {
                continue;
            }
            if (i % WIDTH > 0 && tiles[i - 1] == Tile.LAND) {
                graph.connect(i, i - 1, 1);
            }
            if (i >= WIDTH && tiles[i - WIDTH] == Tile.LAND) {
                graph.connect(i, i - WIDTH, 1);
            }
        }
        return graph;
    }

    public List<List<Integer>> islands() {
        boolean[] land = new boolean[tiles.length];
        for (int i = 0; i < tiles.length; i++) {
            land[i] = tiles[i] == Tile.LAND;
        }
        return Bfs.components(walkingGraph(), land);
    }

    public Dijkstra.Route route() {
        Graph graph = walkingGraph();
        for (Teleport p : portals) {
            if (p.isEnabled()) {
                graph.connect(p.a, p.b, p.getTime());
            }
        }
        return Dijkstra.find(graph, start, finish);
    }
}
