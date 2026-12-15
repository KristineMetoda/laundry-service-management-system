package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class NavigationPanel extends JPanel {

    // SIDEBAR COLORS
    private static final Color SIDEBAR_COLOR =
            new Color(25, 45, 75);

    private static final Color SELECTED_COLOR =
            new Color(48, 105, 170);

    private static final Color TEXT_COLOR =
            new Color(230, 235, 245);

    private static final Color MUTED_COLOR =
            new Color(160, 175, 195);

    // NAVIGATION COMPONENTS
    private JButton SelectedButton;

    private final Consumer<String> NavigationListener;

    private final Map<String, JButton> NavigationButtons;

    // CONSTRUCTOR
    public NavigationPanel(Consumer<String> Listener) {

        this.NavigationListener = Listener;

        NavigationButtons = new HashMap<>();

        setPreferredSize(new Dimension(230, 750));
        setBackground(SIDEBAR_COLOR);
        setLayout(new BorderLayout());

        // CREATE SIDEBAR SECTIONS
        add(createHeader(), BorderLayout.NORTH);
        add(createNavigationMenu(), BorderLayout.CENTER);
        add(createFooter(), BorderLayout.SOUTH);
    }

    // CREATE APPLICATION BRANDING
    private JPanel createHeader() {

        JPanel Header = new JPanel();

        Header.setLayout(new BoxLayout(
                Header, BoxLayout.Y_AXIS));

        Header.setBackground(SIDEBAR_COLOR);

        Header.setBorder(
                BorderFactory.createEmptyBorder(
                        30, 20, 25, 20));

        JLabel AppName = new JLabel("LAUNDRY CARE");

        AppName.setFont(new Font(
                "SansSerif", Font.BOLD, 19));

        AppName.setForeground(Color.WHITE);
        AppName.setAlignmentX(LEFT_ALIGNMENT);

        JLabel Subtitle = new JLabel(
                "SERVICE MANAGEMENT");

        Subtitle.setFont(new Font(
                "SansSerif", Font.PLAIN, 10));

        Subtitle.setForeground(MUTED_COLOR);
        Subtitle.setAlignmentX(LEFT_ALIGNMENT);

        Header.add(AppName);
        Header.add(Box.createVerticalStrut(5));
        Header.add(Subtitle);

        return Header;
    }

    // CREATE NAVIGATION MENU
    private JPanel createNavigationMenu() {

        JPanel Menu = new JPanel();

        Menu.setLayout(new BoxLayout(
                Menu, BoxLayout.Y_AXIS));

        Menu.setBackground(SIDEBAR_COLOR);

        Menu.setBorder(
                BorderFactory.createEmptyBorder(
                        10, 12, 10, 12));

        JLabel MenuTitle = new JLabel("MAIN MENU");

        MenuTitle.setFont(new Font(
                "SansSerif", Font.BOLD, 10));

        MenuTitle.setForeground(MUTED_COLOR);

        MenuTitle.setBorder(
                BorderFactory.createEmptyBorder(
                        0, 10, 15, 0));

        MenuTitle.setAlignmentX(LEFT_ALIGNMENT);

        Menu.add(MenuTitle);

        // REGISTER NAVIGATION BUTTONS
        addNavigationButton(Menu, "Dashboard");
        addNavigationButton(Menu, "Customers");
        addNavigationButton(Menu, "Laundry Services");
        addNavigationButton(Menu, "Orders");
        addNavigationButton(Menu, "Payments");
        addNavigationButton(Menu, "History");
        addNavigationButton(Menu, "Reports");

        return Menu;
    }

    // CREATE INDIVIDUAL NAVIGATION BUTTON
    private void addNavigationButton(
            JPanel Menu, String PageName) {

        JButton Button = new JButton(PageName);

        Button.setFont(new Font(
                "SansSerif", Font.PLAIN, 14));

        Button.setForeground(TEXT_COLOR);
        Button.setBackground(SIDEBAR_COLOR);

        Button.setHorizontalAlignment(
                SwingConstants.LEFT);

        Button.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 45));

        Button.setPreferredSize(
                new Dimension(200, 45));

        Button.setBorder(
                BorderFactory.createEmptyBorder(
                        0, 15, 0, 10));

        Button.setFocusPainted(true);
        Button.setContentAreaFilled(true);
        Button.setOpaque(true);
        Button.setMargin(new Insets(0, 0, 0, 0));

        // REGISTER BUTTON
        NavigationButtons.put(PageName, Button);

        // NAVIGATION EVENT LISTENER
        Button.addActionListener(e -> {

            if (NavigationListener != null) {

                NavigationListener.accept(PageName);

            } else {

                selectPage(PageName);
            }
        });

        Button.setAlignmentX(LEFT_ALIGNMENT);

        Menu.add(Button);
        Menu.add(Box.createVerticalStrut(5));

        // DEFAULT SELECTED PAGE
        if (PageName.equals("Dashboard")) {

            setSelectedButton(Button);
        }
    }

    // HIGHLIGHT CURRENTLY SELECTED BUTTON
    private void setSelectedButton(JButton Button) {

        if (SelectedButton != null) {

            SelectedButton.setBackground(SIDEBAR_COLOR);
        }

        SelectedButton = Button;

        SelectedButton.setBackground(SELECTED_COLOR);

        repaint();
    }

    // SELECT NAVIGATION PAGE
    public void selectPage(String PageName) {

        // SUPPORT ALTERNATIVE SERVICE PAGE NAME
        if ("Services".equals(PageName)) {

            PageName = "Laundry Services";
        }

        JButton Button = NavigationButtons.get(PageName);

        if (Button != null) {

            setSelectedButton(Button);
        }
    }

    // GET CURRENTLY SELECTED PAGE
    public String getSelectedPage() {

        if (SelectedButton == null) {

            return null;
        }

        return SelectedButton.getText();
    }

    // CHECK IF NAVIGATION PAGE EXISTS
    public boolean hasPage(String PageName) {

        return NavigationButtons.containsKey(PageName);
    }

    // CREATE SIDEBAR FOOTER
    private JPanel createFooter() {

        JPanel Footer = new JPanel(
                new BorderLayout());

        Footer.setBackground(SIDEBAR_COLOR);

        Footer.setBorder(
                BorderFactory.createEmptyBorder(
                        15, 20, 25, 20));

        JLabel FooterText = new JLabel(
                "Laundry Service Management System");

        FooterText.setFont(new Font(
                "SansSerif", Font.PLAIN, 10));

        FooterText.setForeground(MUTED_COLOR);

        Footer.add(FooterText, BorderLayout.CENTER);

        return Footer;
    }
}