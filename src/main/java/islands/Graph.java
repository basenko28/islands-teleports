package islands;

import java.util.ArrayList;
import java.util.List;

public class Graph {
    public record Edge(int to, int weight) {}

    private final List<List<Edge>> edges = new ArrayList<>();

    public Graph(int size) {
        for (int i = 0; i < size; i++) {
            edges.add(new ArrayList<>());
        }
    }

    public int size() {
        return edges.size();
    }

    public List<Edge> neighbors(int vertex) {
        return edges.get(vertex);
    }

    public void connect(int a, int b, int weight) {
        if (weight < 1) {
            throw new IllegalArgumentException("Вес должен быть положительным");
        }
        edges.get(a).add(new Edge(b, weight));
        edges.get(b).add(new Edge(a, weight));
    }
}
