package islands;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

public class Bfs {
    public static List<List<Integer>> components(Graph graph, boolean[] active) {
        List<List<Integer>> result = new ArrayList<>();
        boolean[] visited = new boolean[graph.size()];
        ArrayDeque<Integer> queue = new ArrayDeque<>();

        for (int start = 0; start < graph.size(); start++) {
            if (!active[start] || visited[start]) {
                continue;
            }
            List<Integer> component = new ArrayList<>();
            queue.add(start);
            visited[start] = true;

            while (!queue.isEmpty()) {
                int v = queue.remove();
                component.add(v);
                for (Graph.Edge edge : graph.neighbors(v)) {
                    int u = edge.to();
                    if (active[u] && !visited[u]) {
                        visited[u] = true;
                        queue.add(u);
                    }
                }
            }
            result.add(component);
        }
        return result;
    }
}
