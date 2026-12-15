
package app;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            JFrame frame = new JFrame(
                "Laundry Service Management System"
            );

            JLabel message = new JLabel(
                "Java Project Initialized Successfully!",
                SwingConstants.CENTER
            );

            frame.add(message);
            frame.setSize(500, 300);

            frame.setDefaultCloseOperation(
                JFrame.EXIT_ON_CLOSE
            );

            frame.setLocationRelativeTo(null);
            frame.setVisible(true);

        });
    }
}