package islands;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.function.ToIntFunction;

public class BinaryHeap<T> {
    private final ArrayList<T> items = new ArrayList<>();
    private final int[] positions;
    private final Comparator<T> order;
    private final ToIntFunction<T> key;

    public BinaryHeap(int capacity, Comparator<T> order, ToIntFunction<T> key) {
        this.order = order;
        this.key = key;
        positions = new int[capacity];
        Arrays.fill(positions, -1);
    }

    public int size() {
        return items.size();
    }

    public T peek() {
        return items.isEmpty() ? null : items.get(0);
    }

    public void push(T item) {
        int id = key.applyAsInt(item);
        if (positions[id] >= 0) {
            throw new IllegalArgumentException("Ключ уже занят");
        }
        positions[id] = size();
        items.add(item);
        siftUp(size() - 1);
    }

    public T pop() {
        if (items.isEmpty()) {
            return null;
        }
        T top = peek();
        T last = items.remove(size() - 1);
        positions[key.applyAsInt(top)] = -1;
        if (!items.isEmpty()) {
            putAt(0, last);
            siftDown(0);
        }
        return top;
    }

    public void update(T item) {
        int i = positions[key.applyAsInt(item)];
        if (i == -1) {
            return;
        }
        T old = items.set(i, item);
        if (order.compare(item, old) < 0) {
            siftUp(i);
        } else {
            siftDown(i);
        }
    }

    private void putAt(int i, T item) {
        items.set(i, item);
        positions[key.applyAsInt(item)] = i;
    }

    private void swap(int a, int b) {
        T first = items.get(a);
        putAt(a, items.get(b));
        putAt(b, first);
    }

    private void siftUp(int i) {
        while (i > 0) {
            int parent = (i - 1) / 2;
            if (order.compare(items.get(i), items.get(parent)) >= 0) {
                break;
            }
            swap(i, parent);
            i = parent;
        }
    }

    private void siftDown(int i) {
        while (i < size() / 2) {
            int child = 2 * i + 1;
            int right = child + 1;
            if (right < size() && order.compare(items.get(right), items.get(child)) < 0) {
                child = right;
            }
            if (order.compare(items.get(i), items.get(child)) <= 0) {
                break;
            }
            swap(i, child);
            i = child;
        }
    }
}
