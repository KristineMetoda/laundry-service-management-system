
package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class DashboardPanel extends JPanel {

    // Dashboard colors
    private static final Color BACKGROUND_COLOR =
            new Color(245, 247, 250);

    private static final Color CARD_COLOR =
            Color.WHITE;

    private static final Color TITLE_COLOR =
            new Color(35, 50, 75);

    private static final Color MUTED_COLOR =
            new Color(120, 130, 145);

    public DashboardPanel() {

        setLayout(new BorderLayout(0, 25));
        setBackground(BACKGROUND_COLOR);

        setBorder(
                BorderFactory.createEmptyBorder(
                        30, 30, 30, 30));

        // Dashboard header
        add(createHeader(), BorderLayout.NORTH);

        // Dashboard main content
        JPanel content = new JPanel(
                new BorderLayout(0, 25));

        content.setBackground(BACKGROUND_COLOR);

        // Statistics cards
        content.add(
                createStatisticsSection(),
                BorderLayout.NORTH);

        // Recent orders table
        content.add(
                createRecentOrdersSection(),
                BorderLayout.CENTER);

        add(content, BorderLayout.CENTER);
    }

    // Creates the dashboard heading
    private JPanel createHeader() {

        JPanel header = new JPanel(
                new BorderLayout());

        header.setBackground(BACKGROUND_COLOR);

        JLabel title = new JLabel("Dashboard");

        title.setFont(new Font(
                "SansSerif", Font.BOLD, 28));

        title.setForeground(TITLE_COLOR);

        JLabel subtitle = new JLabel(
                "Welcome to your laundry management overview.");

        subtitle.setFont(new Font(
                "SansSerif", Font.PLAIN, 13));

        subtitle.setForeground(MUTED_COLOR);

        JPanel textPanel = new JPanel(
                new BorderLayout(0, 5));

        textPanel.setBackground(BACKGROUND_COLOR);

        textPanel.add(title, BorderLayout.NORTH);
        textPanel.add(subtitle, BorderLayout.CENTER);

        header.add(textPanel, BorderLayout.WEST);

        return header;
    }

    // Creates the four statistics cards
    private JPanel createStatisticsSection() {

        JPanel statistics = new JPanel(
                new GridLayout(1, 4, 15, 0));

        statistics.setBackground(BACKGROUND_COLOR);

        statistics.setPreferredSize(
                new Dimension(700, 125));

        statistics.add(createStatCard(
                "TOTAL ORDERS",
                "128",
                "All recorded orders",
                new Color(55, 125, 210)));

        statistics.add(createStatCard(
                "PENDING LAUNDRY",
                "24",
                "Orders in progress",
                new Color(235, 165, 55)));

        statistics.add(createStatCard(
                "COMPLETED ORDERS",
                "86",
                "Successfully completed",
                new Color(55, 165, 120)));

        statistics.add(createStatCard(
                "DAILY REVENUE",
                "₱8,450.00",
                "Today's collected payments",
                new Color(135, 100, 205)));

        return statistics;
    }

    // Creates an individual statistics card
    private JPanel createStatCard(
            String title,
            String value,
            String description,
            Color accentColor) {

        JPanel card = new JPanel(
                new BorderLayout(0, 12));

        card.setBackground(CARD_COLOR);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(
                                0, 4, 0, 0, accentColor),
                        BorderFactory.createCompoundBorder(
                                BorderFactory.createLineBorder(
                                        new Color(230, 233, 238)),
                                BorderFactory.createEmptyBorder(
                                        15, 15, 15, 15))));

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(new Font(
                "SansSerif", Font.BOLD, 10));

        titleLabel.setForeground(MUTED_COLOR);

        JLabel valueLabel = new JLabel(value);

        valueLabel.setFont(new Font(
                "SansSerif", Font.BOLD, 22));

        valueLabel.setForeground(TITLE_COLOR);

        JLabel descriptionLabel = new JLabel(description);

        descriptionLabel.setFont(new Font(
                "SansSerif", Font.PLAIN, 10));

        descriptionLabel.setForeground(MUTED_COLOR);

        JPanel details = new JPanel(
                new BorderLayout(0, 5));

        details.setBackground(CARD_COLOR);

        details.add(valueLabel, BorderLayout.NORTH);
        details.add(descriptionLabel, BorderLayout.CENTER);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(details, BorderLayout.CENTER);

        return card;
    }

    // Creates the recent orders section
    private JPanel createRecentOrdersSection() {

        JPanel section = new JPanel(
                new BorderLayout(0, 15));

        section.setBackground(BACKGROUND_COLOR);

        JLabel sectionTitle = new JLabel("Recent Orders");

        sectionTitle.setFont(new Font(
                "SansSerif", Font.BOLD, 18));

        sectionTitle.setForeground(TITLE_COLOR);

        section.add(sectionTitle, BorderLayout.NORTH);

        // Table data (temporary sample records)
        String[] columns = {
            "Order ID",
            "Customer",
            "Service",
            "Status",
            "Amount"
        };

        Object[][] data = {
            {"ORD-001", "Maria Santos", "Wash & Dry",
                "Completed", "₱250.00"},

            {"ORD-002", "John Reyes", "Wash, Dry & Fold",
                "Washing", "₱350.00"},

            {"ORD-003", "Ana Cruz", "Ironing",
                "Ready for Pickup", "₱180.00"},

            {"ORD-004", "Mark Garcia", "Wash & Dry",
                "Received", "₱220.00"},

            {"ORD-005", "Sofia Lopez", "Wash, Dry & Fold",
                "Completed", "₱400.00"}
        };

        DefaultTableModel model =
                new DefaultTableModel(data, columns) {

            @Override
            public boolean isCellEditable(
                    int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);

        table.setRowHeight(45);

        table.setFont(new Font(
                "SansSerif", Font.PLAIN, 12));

        table.setForeground(TITLE_COLOR);

        table.setBackground(Color.WHITE);

        table.setGridColor(
                new Color(235, 238, 242));

        table.setShowVerticalLines(false);

        table.setSelectionBackground(
                new Color(225, 237, 250));

        table.setSelectionForeground(TITLE_COLOR);

        table.setFillsViewportHeight(true);

        JTableHeader tableHeader =
                table.getTableHeader();

        tableHeader.setFont(new Font(
                "SansSerif", Font.BOLD, 12));

        tableHeader.setBackground(
                new Color(237, 241, 247));

        tableHeader.setForeground(TITLE_COLOR);

        tableHeader.setPreferredSize(
                new Dimension(0, 40));

        tableHeader.setReorderingAllowed(false);

        JScrollPane scrollPane =
                new JScrollPane(table);

        scrollPane.setBorder(
                BorderFactory.createLineBorder(
                        new Color(230, 233, 238)));

        scrollPane.getViewport().setBackground(
                Color.WHITE);

        section.add(scrollPane, BorderLayout.CENTER);

        return section;
    }
}