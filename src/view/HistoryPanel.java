package view;

import manager.OrderManager;
import manager.HistoryManager;
import manager.ReceiptManager;

import model.LaundryOrder;
import model.Payment;
import model.Receipt;

import view.components.UITheme;
import view.components.UIButton;
import view.components.UITable;
import view.components.UISearchBar;
import view.components.UIDialog;

import javax.swing.*;
import javax.swing.border.Border;

import java.awt.*;
import java.awt.event.HierarchyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import java.util.List;
import java.util.Locale;

public class HistoryPanel extends JPanel {

    // BACKEND MANAGERS
    private final HistoryManager HistoryController;
    private final ReceiptManager ReceiptController;

    // SEARCH AND FILTER COMPONENTS
    private UISearchBar SearchBar;
    private JComboBox<String> StatusFilter;
    private JTextField StartDateField;
    private JTextField EndDateField;

    // SUMMARY COMPONENTS
    private JLabel TotalOrdersLabel;
    private JLabel TotalCollectedLabel;
    private JLabel TotalOutstandingLabel;

    // HISTORY TABLES
    private UITable OrderTable;
    private UITable PaymentTable;

    // SELECTED ORDER COMPONENTS
    private JLabel SelectedOrderLabel;
    private JLabel CustomerLabel;
    private JLabel TotalLabel;
    private JLabel PaidLabel;
    private JLabel BalanceLabel;
    private JLabel StatusLabel;
    private JLabel ResultLabel;

    // ACTION BUTTONS
    private UIButton ViewDetailsButton;
    private UIButton ViewReceiptButton;

    // DATE FORMATS
    private static final DateTimeFormatter ORDER_DATE_FORMAT =
        DateTimeFormatter.ofPattern("MMM dd, yyyy");

    private static final DateTimeFormatter PAYMENT_DATE_FORMAT =
        DateTimeFormatter.ofPattern("MMM dd, yyyy - hh:mm a");

    // CONSTRUCTOR
    public HistoryPanel(OrderManager OrderController) {
        this(OrderController, new ReceiptManager(OrderController));
    }

    public HistoryPanel(OrderManager OrderController, ReceiptManager ReceiptController) {

        if (OrderController == null) {

            throw new IllegalArgumentException(
                "Order manager is required."
            );
        }

        this.HistoryController =
            new HistoryManager(OrderController);

        if (ReceiptController == null || !ReceiptController.usesOrderManager(OrderController)) {
            throw new IllegalArgumentException("Receipt manager must use the same order manager.");
        }
        this.ReceiptController = ReceiptController;

        // PANEL CONFIGURATION
        setLayout(new BorderLayout(0, 15));
        setBackground(UITheme.BACKGROUND);
        setBorder(UITheme.createPadding(20));

        // INITIALIZE INTERFACE
        JPanel Content = new JPanel(new BorderLayout(0, 15));
        Content.setOpaque(false);
        Content.add(createTopPanel(), BorderLayout.NORTH);
        Content.add(createContentPanel(), BorderLayout.CENTER);
        Content.setPreferredSize(new Dimension(0, 1000));
        JScrollPane Scroll = new JScrollPane(Content, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        Scroll.setBorder(null);
        Scroll.getVerticalScrollBar().setUnitIncrement(20);
        add(Scroll, BorderLayout.CENTER);

        // REFRESH WHEN SCREEN BECOMES VISIBLE
        addHierarchyListener(Event -> {

            if ((Event.getChangeFlags()
                    & HierarchyEvent.SHOWING_CHANGED) != 0
                    && isShowing()) {

                refreshHistory();
            }
        });

        // INITIAL LOAD
        refreshHistory();
    }

    // CREATE HEADER AND SUMMARY SECTION
    private JPanel createTopPanel() {

        JPanel Panel = new JPanel(
            new BorderLayout(0, 15)
        );

        Panel.setOpaque(false);

        JPanel Header = new JPanel(
            new BorderLayout(10, 5)
        );

        Header.setOpaque(false);

        JPanel TextPanel = new JPanel(
            new GridLayout(2, 1, 0, 5)
        );

        TextPanel.setOpaque(false);

        JLabel Title = new JLabel(
            "Transaction History"
        );

        Title.setFont(UITheme.TITLE_FONT);
        Title.setForeground(UITheme.NAVY);

        JLabel Subtitle = new JLabel(
            "Review laundry orders and associated payment records."
        );

        Subtitle.setFont(UITheme.BODY_FONT);
        Subtitle.setForeground(UITheme.MUTED);

        TextPanel.add(Title);
        TextPanel.add(Subtitle);

        // REFRESH BUTTON
        UIButton RefreshButton = new UIButton(
            "Refresh History",
            UIButton.Type.SECONDARY
        );

        RefreshButton.addActionListener(
            Event -> refreshHistory()
        );

        Header.add(TextPanel, BorderLayout.CENTER);
        Header.add(RefreshButton, BorderLayout.EAST);

        Panel.add(Header, BorderLayout.NORTH);

        Panel.add(
            createSummaryPanel(),
            BorderLayout.CENTER
        );

        return Panel;
    }

    // CREATE SUMMARY CARDS
    private JPanel createSummaryPanel() {

        JPanel Panel = new JPanel(
            new GridLayout(1, 3, 12, 0)
        );

        Panel.setOpaque(false);

        TotalOrdersLabel = createValueLabel(
            "0",
            UITheme.NAVY
        );

        TotalCollectedLabel = createValueLabel(
            formatMoney(0),
            UITheme.SUCCESS
        );

        TotalOutstandingLabel = createValueLabel(
            formatMoney(0),
            UITheme.WARNING
        );

        Panel.add(
            createSummaryCard(
                "Total Orders",
                TotalOrdersLabel,
                "All recorded laundry orders"
            )
        );

        Panel.add(
            createSummaryCard(
                "Total Collected",
                TotalCollectedLabel,
                "Completed payment transactions"
            )
        );

        Panel.add(
            createSummaryCard(
                "Outstanding Balance",
                TotalOutstandingLabel,
                "Remaining customer balances"
            )
        );

        return Panel;
    }

    // CREATE INDIVIDUAL SUMMARY CARD
    private JPanel createSummaryCard(
            String Title,
            JLabel ValueLabel,
            String Description) {

        JPanel Card = new JPanel();

        Card.setLayout(
            new BoxLayout(Card, BoxLayout.Y_AXIS)
        );

        Card.setBackground(UITheme.SURFACE);
        Card.setBorder(createCardBorder(14));

        JLabel TitleLabel = createLabel(Title);

        JLabel DescriptionLabel =
            new JLabel(Description);

        DescriptionLabel.setFont(
            new Font("SansSerif", Font.PLAIN, 11)
        );

        DescriptionLabel.setForeground(
            UITheme.MUTED
        );

        TitleLabel.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        ValueLabel.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        DescriptionLabel.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        Card.add(TitleLabel);
        Card.add(Box.createVerticalStrut(8));
        Card.add(ValueLabel);
        Card.add(Box.createVerticalStrut(5));
        Card.add(DescriptionLabel);

        return Card;
    }

    // CREATE MAIN CONTENT
    private JPanel createContentPanel() {

        JPanel Panel = new JPanel(
            new BorderLayout(0, 12)
        );

        Panel.setOpaque(false);

        JPanel OrdersPanel =
            createOrderHistoryPanel();

        JPanel PaymentsPanel =
            createPaymentHistoryPanel();

        // SEPARATE ORDER AND PAYMENT HISTORY
        JSplitPane SplitPane = new JSplitPane(
            JSplitPane.VERTICAL_SPLIT,
            OrdersPanel,
            PaymentsPanel
        );

        SplitPane.setResizeWeight(0.55);
        SplitPane.setDividerSize(8);
        SplitPane.setContinuousLayout(true);
        SplitPane.setBorder(null);
        SplitPane.setBackground(UITheme.BACKGROUND);

        OrdersPanel.setMinimumSize(
            new Dimension(0, 190)
        );

        PaymentsPanel.setMinimumSize(
            new Dimension(0, 170)
        );

        Panel.add(
            createFilterPanel(),
            BorderLayout.NORTH
        );

        Panel.add(SplitPane, BorderLayout.CENTER);

        return Panel;
    }

    // CREATE SEARCH AND FILTER PANEL
    private JPanel createFilterPanel() {

        JPanel Panel = new JPanel(
            new BorderLayout(0, 10)
        );

        Panel.setBackground(UITheme.SURFACE);
        Panel.setBorder(createCardBorder(12));

        // SEARCH BAR
        SearchBar = new UISearchBar(
            "Search order ID, customer, phone or date..."
        );

        SearchBar.addSearchListener(
            Event -> applyFilters()
        );

        SearchBar.addClearListener(
            Event -> applyFilters()
        );

        // FILTER COMPONENTS
        JPanel Filters = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 8, 0)
        );

        Filters.setOpaque(false);

        StatusFilter = new JComboBox<>(
            new String[]{
                "All Statuses",
                "Unpaid",
                "Partially Paid",
                "Paid"
            }
        );

        StatusFilter.setFont(UITheme.BODY_FONT);
        StatusFilter.setBackground(UITheme.SURFACE);

        StatusFilter.setPreferredSize(
            new Dimension(
                145,
                UITheme.FIELD_HEIGHT
            )
        );

        StartDateField = createDateField();
        EndDateField = createDateField();

        // FILTER BUTTONS
        UIButton ApplyButton = new UIButton(
            "Apply Filters",
            UIButton.Type.PRIMARY
        );

        UIButton ClearButton = new UIButton(
            "Clear Filters",
            UIButton.Type.NEUTRAL
        );

        ApplyButton.addActionListener(
            Event -> applyFilters()
        );

        ClearButton.addActionListener(
            Event -> clearFilters()
        );

        StatusFilter.addActionListener(
            Event -> applyFilters()
        );

        StartDateField.addActionListener(
            Event -> applyFilters()
        );

        EndDateField.addActionListener(
            Event -> applyFilters()
        );

        Filters.add(createLabel("Payment:"));
        Filters.add(StatusFilter);

        Filters.add(createLabel("From:"));
        Filters.add(StartDateField);

        Filters.add(createLabel("To:"));
        Filters.add(EndDateField);

        Filters.add(ApplyButton);
        Filters.add(ClearButton);

        JLabel DateHint = new JLabel(
            "Date format: YYYY-MM-DD. Leave blank for all dates."
        );

        DateHint.setFont(
            new Font("SansSerif", Font.PLAIN, 11)
        );

        DateHint.setForeground(UITheme.MUTED);

        Panel.add(SearchBar, BorderLayout.NORTH);
        Panel.add(Filters, BorderLayout.CENTER);
        Panel.add(DateHint, BorderLayout.SOUTH);

        return Panel;
    }

    // CREATE DATE INPUT FIELD
    private JTextField createDateField() {

        JTextField Field = new JTextField();

        Field.setFont(UITheme.BODY_FONT);
        Field.setBorder(UITheme.createFieldBorder());

        Field.setPreferredSize(
            new Dimension(
                105,
                UITheme.FIELD_HEIGHT
            )
        );

        Field.setToolTipText("YYYY-MM-DD");

        return Field;
    }

    // CREATE ORDER HISTORY SECTION
    private JPanel createOrderHistoryPanel() {

        JPanel Panel = new JPanel(
            new BorderLayout(0, 10)
        );

        Panel.setBackground(UITheme.SURFACE);
        Panel.setBorder(createCardBorder(12));

        JPanel Header = new JPanel(
            new BorderLayout()
        );

        Header.setOpaque(false);

        JLabel Title = createSectionTitle(
            "Order History"
        );

        ResultLabel = new JLabel(
            "0 orders found"
        );

        ResultLabel.setFont(UITheme.BODY_FONT);
        ResultLabel.setForeground(UITheme.MUTED);

        Header.add(Title, BorderLayout.WEST);
        Header.add(ResultLabel, BorderLayout.EAST);

        // ORDER TABLE
        OrderTable = new UITable(
            new String[]{
                "Order ID",
                "Customer",
                "Order Date",
                "Order Status",
                "Total",
                "Paid",
                "Balance",
                "Payment Status"
            }
        );

        // UPDATE PAYMENT HISTORY WHEN SELECTED
        OrderTable.getTable()
            .getSelectionModel()
            .addListSelectionListener(Event -> {

                if (!Event.getValueIsAdjusting()) {

                    displaySelectedOrder();
                }
            });

        // DOUBLE CLICK TO VIEW ORDER DETAILS
        OrderTable.getTable().addMouseListener(
            new MouseAdapter() {

                @Override
                public void mouseClicked(
                        MouseEvent Event) {

                    int Row = OrderTable.getTable()
                        .rowAtPoint(Event.getPoint());

                    if (Event.getClickCount() == 2
                            && Row >= 0) {

                        viewOrderDetails();
                    }
                }
            }
        );

        Panel.add(Header, BorderLayout.NORTH);
        Panel.add(OrderTable, BorderLayout.CENTER);

        return Panel;
    }

    // CREATE PAYMENT HISTORY SECTION
    private JPanel createPaymentHistoryPanel() {

        JPanel Panel = new JPanel(
            new BorderLayout(0, 10)
        );

        Panel.setBackground(UITheme.SURFACE);
        Panel.setBorder(createCardBorder(12));

        JPanel Header = new JPanel(
            new BorderLayout(0, 8)
        );

        Header.setOpaque(false);

        // SELECTED ORDER INFORMATION
        JPanel Information = new JPanel(
            new GridLayout(2, 1, 0, 4)
        );

        Information.setOpaque(false);

        SelectedOrderLabel = createSectionTitle(
            "Associated Payment Records"
        );

        CustomerLabel = new JLabel(
            "Select an order to view its payment history."
        );

        CustomerLabel.setFont(UITheme.BODY_FONT);
        CustomerLabel.setForeground(UITheme.MUTED);

        Information.add(SelectedOrderLabel);
        Information.add(CustomerLabel);

        // PAYMENT SUMMARY
        JPanel Summary = new JPanel(
            new GridLayout(1, 4, 10, 0)
        );

        Summary.setOpaque(false);

        TotalLabel = createLabel("Total: -");
        PaidLabel = createLabel("Paid: -");
        BalanceLabel = createLabel("Balance: -");
        StatusLabel = createLabel("Status: -");

        Summary.add(TotalLabel);
        Summary.add(PaidLabel);
        Summary.add(BalanceLabel);
        Summary.add(StatusLabel);

        Header.add(Information, BorderLayout.NORTH);
        Header.add(Summary, BorderLayout.SOUTH);

        // PAYMENT HISTORY TABLE
        PaymentTable = new UITable(
            new String[]{
                "Payment ID",
                "Payment Date",
                "Amount",
                "Payment Method",
                "Status"
            }
        );

        // ACTION BUTTONS
        JPanel Actions = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 8, 0)
        );

        Actions.setOpaque(false);

        ViewDetailsButton = new UIButton(
            "View Order Details",
            UIButton.Type.SECONDARY
        );

        ViewReceiptButton = new UIButton(
            "View Receipt",
            UIButton.Type.PRIMARY
        );

        ViewDetailsButton.setEnabled(false);
        ViewReceiptButton.setEnabled(false);

        ViewDetailsButton.addActionListener(
            Event -> viewOrderDetails()
        );

        ViewReceiptButton.addActionListener(
            Event -> viewReceipt()
        );

        Actions.add(ViewDetailsButton);
        Actions.add(ViewReceiptButton);

        Panel.add(Header, BorderLayout.NORTH);
        Panel.add(PaymentTable, BorderLayout.CENTER);
        Panel.add(Actions, BorderLayout.SOUTH);

        return Panel;
    }

    // REFRESH ENTIRE HISTORY
    public void refreshHistory() {

        try {

            updateSummary();
            applyFilters();

        } catch (Exception Exception) {

            UIDialog.showError(
                this,
                "Unable to refresh transaction history.\n"
                + Exception.getMessage()
            );
        }
    }

    // UPDATE SUMMARY CARDS
    private void updateSummary() {

        TotalOrdersLabel.setText(
            String.valueOf(
                HistoryController.getTotalOrderCount()
            )
        );

        TotalCollectedLabel.setText(
            formatMoney(
                HistoryController.getTotalCollected()
            )
        );

        TotalOutstandingLabel.setText(
            formatMoney(
                HistoryController.getTotalOutstanding()
            )
        );
    }

    // APPLY SEARCH AND FILTERS
    private void applyFilters() {

        try {

            String Keyword =
                SearchBar.getSearchText();

            String PaymentStatus =
                (String) StatusFilter.getSelectedItem();

            LocalDate StartDate = parseDate(
                StartDateField.getText()
            );

            LocalDate EndDate = parseDate(
                EndDateField.getText()
            );

            List<LaundryOrder> Orders =
                HistoryController.filterOrders(
                    Keyword,
                    PaymentStatus,
                    StartDate,
                    EndDate
                );

            populateOrderTable(Orders);

        } catch (DateTimeParseException Exception) {

            UIDialog.showError(
                this,
                "Please enter dates using YYYY-MM-DD."
            );

        } catch (Exception Exception) {

            UIDialog.showError(
                this,
                Exception.getMessage()
            );
        }
    }

    // PARSE OPTIONAL DATE INPUT
    private LocalDate parseDate(String Text) {

        if (Text == null ||
            Text.trim().isEmpty()) {

            return null;
        }

        return LocalDate.parse(Text.trim());
    }

    // CLEAR ALL SEARCH FILTERS
    private void clearFilters() {

        SearchBar.clearSearch();

        StartDateField.setText("");
        EndDateField.setText("");

        StatusFilter.setSelectedIndex(0);

        refreshHistory();
    }

    // POPULATE ORDER HISTORY TABLE
    private void populateOrderTable(
            List<LaundryOrder> Orders) {

        Integer PreviousOrderId =
            getSelectedOrderId();

        OrderTable.clearSelection();
        OrderTable.clearRows();

        clearSelectedOrder();

        for (LaundryOrder Order : Orders) {

            int OrderId = Order.getOrderId();

            OrderTable.addRow(new Object[]{

                OrderId,

                Order.getCustomer().getName(),

                Order.getOrderDate().format(
                    ORDER_DATE_FORMAT
                ),

                Order.getStatus(),

                formatMoney(
                    Order.getTotalAmount()
                ),

                formatMoney(
                    HistoryController.getTotalPaid(
                        OrderId
                    )
                ),

                formatMoney(
                    HistoryController.getOutstandingBalance(
                        OrderId
                    )
                ),

                HistoryController.getPaymentStatus(
                    OrderId
                )
            });
        }

        ResultLabel.setText(
            Orders.size()
            + (Orders.size() == 1
                ? " order found"
                : " orders found")
        );

        // RESTORE PREVIOUS SELECTION
        if (PreviousOrderId != null) {

            restoreSelection(PreviousOrderId);
        }
    }

    // RESTORE ORDER SELECTION
    private void restoreSelection(int OrderId) {

        JTable Table = OrderTable.getTable();

        for (int Row = 0;
                Row < Table.getRowCount();
                Row++) {

            Object Value = Table.getValueAt(
                Row,
                0
            );

            if (String.valueOf(Value).equals(
                    String.valueOf(OrderId))) {

                Table.setRowSelectionInterval(
                    Row,
                    Row
                );

                return;
            }
        }
    }

    // GET SELECTED ORDER ID
    private Integer getSelectedOrderId() {

        if (OrderTable == null ||
            OrderTable.getSelectedRow() < 0) {

            return null;
        }

        Object Value =
            OrderTable.getSelectedValue(0);

        if (Value == null) {

            return null;
        }

        return Integer.parseInt(
            Value.toString()
        );
    }

    // DISPLAY SELECTED ORDER INFORMATION
    private void displaySelectedOrder() {

        // PREVENT ACCESS DURING INITIALIZATION
        if (PaymentTable == null) {

            return;
        }

        Integer OrderId = getSelectedOrderId();

        if (OrderId == null) {

            clearSelectedOrder();
            return;
        }

        try {

            LaundryOrder Order =
                HistoryController.findOrderById(
                    OrderId
                );

            if (Order == null) {

                clearSelectedOrder();
                return;
            }

            // DISPLAY ORDER INFORMATION
            SelectedOrderLabel.setText(
                "Associated Payments - Order #" + OrderId
            );

            CustomerLabel.setText(
                Order.getCustomer().getName()

                + " | "

                + Order.getOrderDate().format(
                    ORDER_DATE_FORMAT
                )

                + " | "

                + Order.getStatus()
            );

            double Total =
                Order.getTotalAmount();

            double Paid =
                HistoryController.getTotalPaid(
                    OrderId
                );

            double Balance =
                HistoryController.getOutstandingBalance(
                    OrderId
                );

            String Status =
                HistoryController.getPaymentStatus(
                    OrderId
                );

            // UPDATE SUMMARY
            TotalLabel.setText(
                "Total: " + formatMoney(Total)
            );

            PaidLabel.setText(
                "Paid: " + formatMoney(Paid)
            );

            BalanceLabel.setText(
                "Balance: " + formatMoney(Balance)
            );

            StatusLabel.setText(
                "Status: " + Status
            );

            PaidLabel.setForeground(
                UITheme.SUCCESS
            );

            BalanceLabel.setForeground(
                Balance > 0
                    ? UITheme.ERROR
                    : UITheme.SUCCESS
            );

            StatusLabel.setForeground(
                getStatusColor(Status)
            );

            // DISPLAY ASSOCIATED PAYMENTS
            populatePaymentTable(OrderId);

            ViewDetailsButton.setEnabled(true);
            ViewReceiptButton.setEnabled(true);

        } catch (Exception Exception) {

            clearSelectedOrder();

            UIDialog.showError(
                this,
                "Unable to retrieve order details.\n"
                + Exception.getMessage()
            );
        }
    }

    // POPULATE PAYMENT HISTORY TABLE
    private void populatePaymentTable(int OrderId) {

        PaymentTable.clearRows();

        List<Payment> Payments =
            HistoryController.getPaymentsByOrderId(
                OrderId
            );

        for (Payment RecordedPayment : Payments) {

            PaymentTable.addRow(new Object[]{

                RecordedPayment.getPaymentId(),

                RecordedPayment.getPaymentDate()
                    .format(PAYMENT_DATE_FORMAT),

                formatMoney(
                    RecordedPayment.getAmount()
                ),

                RecordedPayment.getPaymentMethod(),

                RecordedPayment.getPaymentStatus()
            });
        }
    }

    // CLEAR SELECTED ORDER INFORMATION
    private void clearSelectedOrder() {

        if (PaymentTable == null) {

            return;
        }

        PaymentTable.clearRows();

        SelectedOrderLabel.setText(
            "Associated Payment Records"
        );

        CustomerLabel.setText(
            "Select an order to view its payment history."
        );

        TotalLabel.setText("Total: -");
        PaidLabel.setText("Paid: -");
        BalanceLabel.setText("Balance: -");
        StatusLabel.setText("Status: -");

        TotalLabel.setForeground(UITheme.TEXT);
        PaidLabel.setForeground(UITheme.TEXT);
        BalanceLabel.setForeground(UITheme.TEXT);
        StatusLabel.setForeground(UITheme.MUTED);

        ViewDetailsButton.setEnabled(false);
        ViewReceiptButton.setEnabled(false);
    }

    // VIEW SELECTED ORDER DETAILS
    private void viewOrderDetails() {

        Integer OrderId = getSelectedOrderId();

        if (OrderId == null) {

            UIDialog.showWarning(
                this,
                "Please select an order first."
            );

            return;
        }

        try {

            // OPEN DEDICATED ORDER DETAILS DIALOG
            OrderDetailsDialog.showOrderDetails(
                this,
                HistoryController,
                ReceiptController,
                OrderId
            );

        } catch (Exception Exception) {

            UIDialog.showError(
                this,
                "Unable to display order details.\n"
                + Exception.getMessage()
            );
        }
    }

    // VIEW RECEIPT FOR SELECTED ORDER
    private void viewReceipt() {

        Integer OrderId = getSelectedOrderId();

        if (OrderId == null) {

            UIDialog.showWarning(
                this,
                "Please select an order first."
            );

            return;
        }

        try {

            Receipt CurrentReceipt =
                ReceiptController.generateReceipt(
                    OrderId
                );

            ReceiptDialog.showReceipt(
                this,
                CurrentReceipt
            );

        } catch (Exception Exception) {

            UIDialog.showError(
                this,
                "Unable to generate receipt.\n"
                + Exception.getMessage()
            );
        }
    }

    // GET PAYMENT STATUS COLOR
    private Color getStatusColor(String Status) {

        if ("Paid".equalsIgnoreCase(Status)) {

            return UITheme.SUCCESS;
        }

        if ("Partially Paid".equalsIgnoreCase(Status)) {

            return UITheme.WARNING;
        }

        if ("Unpaid".equalsIgnoreCase(Status)) {

            return UITheme.ERROR;
        }

        return UITheme.MUTED;
    }

    // CREATE STANDARD LABEL
    private JLabel createLabel(String Text) {

        JLabel Label = new JLabel(Text);

        Label.setFont(UITheme.LABEL_FONT);
        Label.setForeground(UITheme.TEXT);

        return Label;
    }

    // CREATE SECTION TITLE
    private JLabel createSectionTitle(String Text) {

        JLabel Label = new JLabel(Text);

        Label.setFont(
            new Font("SansSerif", Font.BOLD, 16)
        );

        Label.setForeground(UITheme.NAVY);

        return Label;
    }

    // CREATE SUMMARY VALUE LABEL
    private JLabel createValueLabel(
            String Text,
            Color TextColor) {

        JLabel Label = new JLabel(Text);

        Label.setFont(
            new Font("SansSerif", Font.BOLD, 24)
        );

        Label.setForeground(TextColor);

        return Label;
    }

    // CREATE CONSISTENT CARD BORDER
    private Border createCardBorder(int Padding) {

        return BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(
                UITheme.BORDER
            ),
            UITheme.createPadding(Padding)
        );
    }

    // FORMAT MONETARY VALUES
    private String formatMoney(double Amount) {

        return String.format(
            Locale.US,
            "\u20B1%,.2f",
            Amount
        );
    }
}