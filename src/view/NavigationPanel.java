
package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class NavigationPanel extends JPanel {

    // Sidebar colors
    private static final Color SIDEBAR_COLOR =
            new Color(25, 45, 75);

    private static final Color SELECTED_COLOR =
            new Color(48, 105, 170);

    private static final Color TEXT_COLOR =
            new Color(230, 235, 245);

    private static final Color MUTED_COLOR =
            new Color(160, 175, 195);

    // Navigation components
    private JButton selectedButton;
    private Consumer<String> navigationListener;

    public NavigationPanel(Consumer<String> listener) {

        this.navigationListener = listener;

        setPreferredSize(new Dimension(230, 750));
        setBackground(SIDEBAR_COLOR);
        setLayout(new BorderLayout());

        // Create sidebar sections
        add(createHeader(), BorderLayout.NORTH);
        add(createNavigationMenu(), BorderLayout.CENTER);
        add(createFooter(), BorderLayout.SOUTH);
    }

    // Creates the application branding
    private JPanel createHeader() {

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(
                header, BoxLayout.Y_AXIS));

        header.setBackground(SIDEBAR_COLOR);
        header.setBorder(
                BorderFactory.createEmptyBorder(
                        30, 20, 25, 20));

        JLabel appName = new JLabel("LAUNDRY CARE");

        appName.setFont(new Font(
                "SansSerif", Font.BOLD, 19));

        appName.setForeground(Color.WHITE);
        appName.setAlignmentX(LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel(
                "SERVICE MANAGEMENT");

        subtitle.setFont(new Font(
                "SansSerif", Font.PLAIN, 10));

        subtitle.setForeground(MUTED_COLOR);
        subtitle.setAlignmentX(LEFT_ALIGNMENT);

        header.add(appName);
        header.add(Box.createVerticalStrut(5));
        header.add(subtitle);

        return header;
    }

    // Creates the navigation menu
    private JPanel createNavigationMenu() {

        JPanel menu = new JPanel();

        menu.setLayout(new BoxLayout(
                menu, BoxLayout.Y_AXIS));

        menu.setBackground(SIDEBAR_COLOR);

        menu.setBorder(
                BorderFactory.createEmptyBorder(
                        10, 12, 10, 12));

        JLabel menuTitle = new JLabel("MAIN MENU");

        menuTitle.setFont(new Font(
                "SansSerif", Font.BOLD, 10));

        menuTitle.setForeground(MUTED_COLOR);

        menuTitle.setBorder(
                BorderFactory.createEmptyBorder(
                        0, 10, 15, 0));

        menuTitle.setAlignmentX(LEFT_ALIGNMENT);

        menu.add(menuTitle);

        addNavigationButton(menu, "Dashboard");
        addNavigationButton(menu, "Customers");
        addNavigationButton(menu, "Laundry Services");
        addNavigationButton(menu, "Orders");
        addNavigationButton(menu, "Payments");
        addNavigationButton(menu, "Reports");

        return menu;
    }

    // Creates an individual navigation button
    private void addNavigationButton(
            JPanel menu, String pageName) {

        JButton button = new JButton(pageName);

        button.setFont(new Font(
                "SansSerif", Font.PLAIN, 14));

        button.setForeground(TEXT_COLOR);
        button.setBackground(SIDEBAR_COLOR);

        button.setHorizontalAlignment(
                SwingConstants.LEFT);

        button.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 45));

        button.setPreferredSize(
                new Dimension(200, 45));

        button.setBorder(
                BorderFactory.createEmptyBorder(
                        0, 15, 0, 10));

        button.setFocusPainted(false);
        button.setContentAreaFilled(true);
        button.setOpaque(true);
        button.setMargin(new Insets(0, 0, 0, 0));

        button.addActionListener(e -> {

            setSelectedButton(button);

            if (navigationListener != null) {
                navigationListener.accept(pageName);
            }

        });

        button.setAlignmentX(LEFT_ALIGNMENT);

        menu.add(button);
        menu.add(Box.createVerticalStrut(5));

        // Dashboard is selected by default
        if (pageName.equals("Dashboard")) {
            setSelectedButton(button);
        }
    }

    // Highlights the currently selected button
    private void setSelectedButton(JButton button) {

        if (selectedButton != null) {
            selectedButton.setBackground(SIDEBAR_COLOR);
        }

        selectedButton = button;

        selectedButton.setBackground(SELECTED_COLOR);
    }

    // Creates the sidebar footer
    private JPanel createFooter() {

        JPanel footer = new JPanel(
                new BorderLayout());

        footer.setBackground(SIDEBAR_COLOR);

        footer.setBorder(
                BorderFactory.createEmptyBorder(
                        15, 20, 25, 20));

        JLabel footerText = new JLabel(
                "Laundry Service Management System");

        footerText.setFont(new Font(
                "SansSerif", Font.PLAIN, 10));

        footerText.setForeground(MUTED_COLOR);

        footer.add(footerText, BorderLayout.CENTER);

        return footer;
    }
}