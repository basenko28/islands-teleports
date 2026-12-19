package islands;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.function.IntConsumer;
import static islands.Level.*;

public class MapPanel extends JPanel {
    private static final Color SEA = new Color(0x99D4EB);
    private static final Color GRASS = new Color(0xC0DF99);
    private static final Color PURPLE = new Color(0x65439B);
    private static final Color ORANGE = new Color(0xE25716);
    private Level level;
    private List<Integer> path = List.of();
    private int selected;

    public MapPanel(IntConsumer click) {
        setPreferredSize(new Dimension(Level.WIDTH * 30, Level.HEIGHT * 30));
        addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                int s = cellSize();
                int x = e.getX() - left();
                int y = e.getY() - top();
                if (x >= 0 && y >= 0 && x < s * Level.WIDTH && y < s * Level.HEIGHT) {
                    click.accept(y / s * Level.WIDTH + x / s);
                }
            }
        });
    }

    public void showMap(Level level, List<Integer> path, int selected) {
        this.level = level;
        this.path = path;
        this.selected = selected;
        repaint();
    }

    private int cellSize() {
        return Math.max(1, Math.min(getWidth() / Level.WIDTH, getHeight() / Level.HEIGHT));
    }

    private int left() {
        return (getWidth() - Level.WIDTH * cellSize()) / 2;
    }

    private int top() {
        return (getHeight() - Level.HEIGHT * cellSize()) / 2;
    }

    private int x(int v) {
        return (v % Level.WIDTH) * cellSize() + cellSize() / 2;
    }

    private int y(int v) {
        return (v / Level.WIDTH) * cellSize() + cellSize() / 2;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        if (level == null) {
            return;
        }
        Graphics2D g = (Graphics2D) graphics.create();
        g.translate(left(), top());
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int s = cellSize();
        for (int i = 0; i < level.tiles.length; i++) {
            g.setColor(switch (level.tiles[i]) {
                case WATER -> SEA;
                case LAND -> GRASS;
                case ROCK -> new Color(0x394659);
            });
            g.fillRect(i % Level.WIDTH * s, i / Level.WIDTH * s, s - 1, s - 1);
        }

        if (selected >= 0) {
            Teleport p = level.portals.get(selected);
            g.setColor(p.isEnabled() ? PURPLE : Color.GRAY);
            g.setStroke(dashed(2));
            g.drawLine(x(p.a), y(p.a), x(p.b), y(p.b));
        }
        g.setColor(ORANGE);
        for (int i = 1; i < path.size(); i++) {
            int a = path.get(i - 1);
            int b = path.get(i);
            boolean walk = Math.abs(a % Level.WIDTH - b % Level.WIDTH) + Math.abs(a / Level.WIDTH - b / Level.WIDTH) == 1;
            g.setStroke(walk ? new BasicStroke(5, 1, 1) : dashed(4));
            g.drawLine(x(a), y(a), x(b), y(b));
        }
        g.setFont(getFont().deriveFont(Font.BOLD, s * 0.46f));
        for (int i = 0; i < level.portals.size(); i++) {
            if (i != selected) {
                drawPortal(g, i);
            }
        }
        if (selected >= 0) {
            drawPortal(g, selected);
        }
        marker(g, level.start, level.start == level.finish ? "АБ" : "А", new Color(0x006952));
        if (level.finish != level.start) {
            marker(g, level.finish, "Б", new Color(0xAE2545));
        }
        g.dispose();
    }

    private BasicStroke dashed(int width) {
        return new BasicStroke(width, 0, 0, 10, new float[]{7, 5}, 0);
    }

    private void drawPortal(Graphics2D g, int index) {
        Teleport p = level.portals.get(index);
        Color color = p.isEnabled() ? PURPLE : Color.GRAY;
        for (int v : new int[]{p.a, p.b}) {
            if (index == selected || v == level.start || v == level.finish) {
                int s = cellSize();
                g.setColor(index == selected ? new Color(0xFFCE38) : color);
                g.fillRect(x(v) - s / 2, y(v) - s / 2, s - 1, s - 1);
            }
            marker(g, v, String.valueOf(index + 1), color);
        }
    }

    private void marker(Graphics2D g, int v, String label, Color color) {
        int r = cellSize() * 2 / 5;
        g.setColor(color);
        g.fillOval(x(v) - r, y(v) - r, 2 * r, 2 * r);
        g.setColor(Color.WHITE);
        FontMetrics fm = g.getFontMetrics();
        g.drawString(label, x(v) - fm.stringWidth(label) / 2,
                y(v) + (fm.getAscent() - fm.getDescent()) / 2);
    }
}
