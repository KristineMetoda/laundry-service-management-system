package view;

import manager.OrderManager;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class MainFrame extends JFrame {

    private static final Color BACKGROUND_COLOR =
            new Color(245, 247, 250);

    private JPanel contentPanel;
    private NavigationPanel navigationPanel;

    // Shared manager for orders and payments
    private final OrderManager orderManager = new OrderManager();

    public MainFrame() {
        setTitle("Laundry Service Management System");
        setSize(1200, 750);
        setMinimumSize(new Dimension(950, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        navigationPanel = new NavigationPanel(this::showPage);
        add(navigationPanel, BorderLayout.WEST);

        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(BACKGROUND_COLOR);
        add(contentPanel, BorderLayout.CENTER);

        showPage("Dashboard");
    }

    private void showPage(String pageName) {
        contentPanel.removeAll();

        switch (pageName) {
            case "Dashboard":
                contentPanel.add(
                        new DashboardPanel(),
                        BorderLayout.CENTER);
                break;

            case "Payments":
                contentPanel.add(
                        new PaymentsPanel(orderManager),
                        BorderLayout.CENTER);
                break;

            default:
                contentPanel.add(
                        createPlaceholderPanel(pageName),
                        BorderLayout.CENTER);
                break;
        }

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private JPanel createPlaceholderPanel(String pageName) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BACKGROUND_COLOR);

        JLabel message = new JLabel(
                pageName + " Module",
                SwingConstants.CENTER);

        message.setFont(new Font("SansSerif", Font.BOLD, 25));
        message.setForeground(new Color(35, 50, 75));

        panel.add(message, BorderLayout.CENTER);
        return panel;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}