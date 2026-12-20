package islands;

import javax.swing.*;
import java.awt.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Острова с телепортами");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(new GamePanel());
            frame.pack();
            frame.setMinimumSize(new Dimension(810, 540));
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
