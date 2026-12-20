package islands;

import java.awt.*;
import javax.swing.*;
import static islands.Level.Tile;

public class GamePanel extends JPanel {
    private final Generator generator = new Generator();
    private Level level = generator.generate();
    private final MapPanel map = new MapPanel(this::click);
    private final JComboBox<String> tool = new JComboBox<>(new String[]{
            "Телепорт", "Старт А", "Финиш Б", "Препятствие", "Суша", "Вода"});
    private final JComboBox<Integer> numbers = new JComboBox<>();
    private final JCheckBox enabled = new JCheckBox("Включён");
    private final JSpinner time = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
    private final JLabel status = new JLabel("", SwingConstants.CENTER);
    private boolean loading;

    public GamePanel() {
        super(new BorderLayout(0, 5));
        setBorder(BorderFactory.createEmptyBorder(8, 10, 10, 10));
        JPanel toolbar = new JPanel();
        JButton create = new JButton("Новая карта");
        JButton connect = new JButton("Соединить острова заново");
        toolbar.add(new JLabel("Инструмент"));
        toolbar.add(tool);
        toolbar.add(create);
        toolbar.add(connect);
        add(toolbar, BorderLayout.NORTH);
        add(map, BorderLayout.CENTER);

        JPanel controls = new JPanel();
        controls.add(new JLabel("Телепорт №"));
        controls.add(numbers);
        controls.add(enabled);
        controls.add(new JLabel("Время перехода"));
        controls.add(time);
        JPanel bottom = new JPanel(new GridLayout(3, 1));
        bottom.add(controls);
        bottom.add(new JLabel("А и Б — точки маршрута      •      Линия — шаги      •      Оранжевый пунктир — переход",
                SwingConstants.CENTER));
        status.setFont(status.getFont().deriveFont(Font.BOLD, 15f));
        bottom.add(status);
        add(bottom, BorderLayout.SOUTH);

        create.addActionListener(e -> {
            level = generator.generate();
            reload();
        });
        connect.addActionListener(e -> {
            generator.connect(level);
            reload();
        });
        numbers.addActionListener(e -> select());
        enabled.addActionListener(e -> change());
        time.addChangeListener(e -> change());
        reload();
    }

    private void reload() {
        loading = true;
        numbers.removeAllItems();
        for (int i = 1; i <= level.portals.size(); i++) {
            numbers.addItem(i);
        }
        loading = false;
        select();
    }

    private void select() {
        if (loading) {
            return;
        }
        int i = numbers.getSelectedIndex();
        enabled.setEnabled(i >= 0);
        time.setEnabled(i >= 0);
        loading = true;
        enabled.setSelected(i >= 0 && level.portals.get(i).isEnabled());
        time.setValue(i < 0 ? 1 : level.portals.get(i).getTime());
        loading = false;
        refresh();
    }

    private void change() {
        int i = numbers.getSelectedIndex();
        if (!loading && i >= 0) {
            Teleport p = level.portals.get(i);
            p.setEnabled(enabled.isSelected());
            p.setTime((Integer) time.getValue());
            refresh();
        }
    }

    private void click(int v) {
        int mode = tool.getSelectedIndex();
        int portal = level.portalAt(v);
        if (mode == 0) {
            if (portal >= 0) {
                numbers.setSelectedIndex(portal);
            } else {
                status.setText("Нажмите на клетку с номером телепорта.");
            }
            return;
        }
        if (mode == 1 || mode == 2) {
            if (level.tiles[v] != Tile.LAND) {
                status.setText("Старт и финиш можно поставить только на суше.");
                return;
            }
            if (mode == 1) {
                level.start = v;
            } else {
                level.finish = v;
            }
        } else {
            if (v == level.start || v == level.finish || portal >= 0) {
                status.setText("Клетка занята стартом, финишем или телепортом.");
                return;
            }
            level.tiles[v] = switch (mode) {
                case 3 -> Tile.ROCK;
                case 4 -> Tile.LAND;
                default -> Tile.WATER;
            };
        }
        refresh();
    }

    private void refresh() {
        Dijkstra.Route route = level.route();
        map.showMap(level, route.path(), numbers.getSelectedIndex());
        String result = route.time() < 0 ? "Пути нет" : "Время маршрута   " + route.time();
        status.setText("Островов   " + level.islands().size() + "      •      " + result);
    }
}
