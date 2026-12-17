package islands;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class Dijkstra {
    private record Node(int vertex, int time) {}
    public record Route(List<Integer> path, int time) {}

    public static Route find(Graph graph, int start, int finish) {
        int[] distance = new int[graph.size()];
        int[] previous = new int[graph.size()];
        Arrays.fill(distance, Integer.MAX_VALUE);
        Arrays.fill(previous, -1);

        BinaryHeap<Node> queue = new BinaryHeap<>(graph.size(),
                Comparator.comparingInt(Node::time), Node::vertex);
        distance[start] = 0;
        queue.push(new Node(start, 0));

        while (queue.size() > 0) {
            int v = queue.pop().vertex();
            if (v == finish) {
                break;
            }
            for (Graph.Edge edge : graph.neighbors(v)) {
                int u = edge.to();
                int time = distance[v] + edge.weight();
                if (time < distance[u]) {
                    if (distance[u] == Integer.MAX_VALUE) {
                        queue.push(new Node(u, time));
                    } else {
                        queue.update(new Node(u, time));
                    }
                    previous[u] = v;
                    distance[u] = time;
                }
            }
        }

        if (distance[finish] == Integer.MAX_VALUE) {
            return new Route(List.of(), -1);
        }
        List<Integer> path = new ArrayList<>();
        for (int v = finish; v != -1; v = previous[v]) {
            path.add(v);
        }
        Collections.reverse(path);
        return new Route(path, distance[finish]);
    }
}
