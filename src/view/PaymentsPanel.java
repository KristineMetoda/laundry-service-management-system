package view;

import manager.OrderManager;
import manager.ReceiptManager;

import model.LaundryOrder;
import model.Payment;
import model.Receipt;

import view.components.UITheme;
import view.components.UIButton;
import view.components.UIDialog;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.Dimension;
import java.awt.event.HierarchyEvent;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class PaymentsPanel extends JPanel {

    // MANAGERS
    private final OrderManager OrderController;
    private final ReceiptManager ReceiptController;

    // INPUT COMPONENTS
    private boolean PaymentInProgress;
    private UIButton PaymentButton;
    private JTextField OrderIdField;
    private JTextField AmountField;
    private JComboBox<String> MethodBox;

    // TRANSACTION LABELS
    private JLabel TotalLabel;
    private JLabel PaidLabel;
    private JLabel BalanceLabel;
    private JLabel StatusLabel;

    // PAYMENT TABLE
    private DefaultTableModel TableModel;
    private JTable PaymentTable;

    // DATE FORMAT
    private static final DateTimeFormatter DATE_FORMAT =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    // CONSTRUCTOR
    public PaymentsPanel(OrderManager OrderController) {
        this(OrderController, new ReceiptManager(OrderController));
    }

    public PaymentsPanel(OrderManager OrderController, ReceiptManager ReceiptController) {

        if (OrderController == null) {
            throw new IllegalArgumentException(
                "Order manager is required."
            );
        }

        this.OrderController = OrderController;
        if (ReceiptController == null || !ReceiptController.usesOrderManager(OrderController)) {
            throw new IllegalArgumentException("Receipt manager must use the same order manager.");
        }
        this.ReceiptController = ReceiptController;

        // PANEL CONFIGURATION
        setLayout(new BorderLayout(15, 15));
        setBackground(UITheme.BACKGROUND);
        setBorder(UITheme.createPadding(25));

        add(createTopPanel(), BorderLayout.NORTH);
        add(createCenterPanel(), BorderLayout.CENTER);

        // REFRESH TRANSACTION INFORMATION WHEN RETURNING TO PAYMENTS
        addHierarchyListener(Event -> {
            if ((Event.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0
                    && isShowing()) {
                refreshCurrentOrder();
            }
        });
    }

    // CREATE HEADER PANEL
    private JPanel createTopPanel() {

        JPanel Panel = new JPanel(
            new GridLayout(2, 1, 0, 5)
        );

        Panel.setOpaque(false);

        JLabel Title = new JLabel("Payment Management");

        Title.setFont(UITheme.TITLE_FONT);
        Title.setForeground(UITheme.NAVY);

        JLabel Subtitle = new JLabel(
            "Record payments and monitor customer balances."
        );

        Subtitle.setFont(UITheme.BODY_FONT);
        Subtitle.setForeground(UITheme.MUTED);

        Panel.add(Title);
        Panel.add(Subtitle);

        return Panel;
    }

    // CREATE CENTER PANEL
    private JPanel createCenterPanel() {

        JPanel Panel = new JPanel(
            new BorderLayout(10, 15)
        );

        Panel.setOpaque(false);

        Panel.add(
            createFormPanel(),
            BorderLayout.NORTH
        );

        Panel.add(
            createTablePanel(),
            BorderLayout.CENTER
        );

        return Panel;
    }

    // CREATE PAYMENT FORM
    private JPanel createFormPanel() {

        JPanel Panel = new JPanel(
            new GridLayout(0, 2, 12, 10)
        );

        Panel.setBackground(UITheme.SURFACE);

        Panel.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                    "Record Customer Payment"
                ),
                UITheme.createPadding(12)
            )
        );

        // ORDER ID FIELD
        OrderIdField = new JTextField();

        OrderIdField.setFont(UITheme.BODY_FONT);
        OrderIdField.setBorder(
            UITheme.createFieldBorder()
        );

        OrderIdField.setPreferredSize(
            new Dimension(180, UITheme.FIELD_HEIGHT)
        );

        // PAYMENT AMOUNT FIELD
        AmountField = new JTextField();

        AmountField.setFont(UITheme.BODY_FONT);
        AmountField.setBorder(
            UITheme.createFieldBorder()
        );

        AmountField.setPreferredSize(
            new Dimension(180, UITheme.FIELD_HEIGHT)
        );

        // PAYMENT METHODS
        MethodBox = new JComboBox<>(new String[]{
            "Cash",
            "GCash",
            "Bank Transfer"
        });

        MethodBox.setFont(UITheme.BODY_FONT);
        MethodBox.setBackground(UITheme.SURFACE);

        // ACTION BUTTONS
        UIButton SearchButton = new UIButton(
            "Load Order",
            UIButton.Type.SECONDARY
        );

        PaymentButton = new UIButton(
            "Record Payment",
            UIButton.Type.PRIMARY
        );

        UIButton ViewReceiptButton = new UIButton(
            "View Receipt",
            UIButton.Type.SECONDARY
        );

        UIButton ClearButton = new UIButton(
            "Clear",
            UIButton.Type.NEUTRAL
        );

        // BUTTON EVENT LISTENERS
        SearchButton.addActionListener(
            e -> loadOrder()
        );

        PaymentButton.addActionListener(
            e -> recordPayment()
        );

        ViewReceiptButton.addActionListener(
            e -> viewReceipt()
        );

        ClearButton.addActionListener(
            e -> clearForm()
        );

        // KEYBOARD EVENT LISTENERS
        OrderIdField.addActionListener(
            e -> loadOrder()
        );

        AmountField.addActionListener(
            e -> recordPayment()
        );

        // ADD INPUT COMPONENTS
        Panel.add(createLabel("Order ID:"));
        Panel.add(OrderIdField);

        Panel.add(createLabel("Payment Amount:"));
        Panel.add(AmountField);

        Panel.add(createLabel("Payment Method:"));
        Panel.add(MethodBox);

        Panel.add(SearchButton);
        Panel.add(PaymentButton);

        // TRANSACTION SUMMARY
        TotalLabel = createLabel(
            "Total: " + formatMoney(0)
        );

        PaidLabel = createLabel(
            "Paid: " + formatMoney(0)
        );

        BalanceLabel = createLabel(
            "Balance: " + formatMoney(0)
        );

        StatusLabel = createLabel("Status: -");

        TotalLabel.setForeground(UITheme.NAVY);
        PaidLabel.setForeground(UITheme.SUCCESS);
        BalanceLabel.setForeground(UITheme.TEXT);
        StatusLabel.setForeground(UITheme.MUTED);

        Panel.add(TotalLabel);
        Panel.add(PaidLabel);
        Panel.add(BalanceLabel);
        Panel.add(StatusLabel);

        // RECEIPT AND CLEAR ACTIONS
        Panel.add(ClearButton);
        Panel.add(ViewReceiptButton);

        return Panel;
    }

    // CREATE FORM LABEL
    private JLabel createLabel(String Text) {

        JLabel Label = new JLabel(Text);

        Label.setFont(UITheme.LABEL_FONT);
        Label.setForeground(UITheme.TEXT);

        return Label;
    }

    // CREATE PAYMENT HISTORY TABLE
    private JPanel createTablePanel() {

        JPanel Panel = new JPanel(
            new BorderLayout()
        );

        Panel.setBackground(UITheme.SURFACE);

        Panel.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                    "Payment History"
                ),
                UITheme.createPadding(8)
            )
        );

        // TABLE MODEL
        TableModel = new DefaultTableModel(
            new String[]{
                "Payment ID",
                "Order ID",
                "Amount",
                "Method",
                "Status",
                "Date"
            },
            0
        ) {

            @Override
            public boolean isCellEditable(
                    int Row, int Column) {

                return false;
            }
        };

        // TABLE CONFIGURATION
        PaymentTable = new JTable(TableModel);

        PaymentTable.setFont(UITheme.BODY_FONT);
        PaymentTable.setForeground(UITheme.TEXT);
        PaymentTable.setBackground(UITheme.SURFACE);

        PaymentTable.setRowHeight(
            UITheme.TABLE_ROW_HEIGHT
        );

        PaymentTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        PaymentTable.setSelectionBackground(
            UITheme.TABLE_HEADER
        );

        PaymentTable.setSelectionForeground(
            UITheme.TEXT
        );

        PaymentTable.setGridColor(UITheme.BORDER);
        PaymentTable.setShowVerticalLines(false);
        PaymentTable.setFillsViewportHeight(true);

        PaymentTable.setAutoCreateRowSorter(true);

        // TABLE HEADER
        PaymentTable.getTableHeader().setFont(
            UITheme.LABEL_FONT
        );

        PaymentTable.getTableHeader().setBackground(
            UITheme.TABLE_HEADER
        );

        PaymentTable.getTableHeader().setForeground(
            UITheme.NAVY
        );

        PaymentTable.getTableHeader().setReorderingAllowed(
            false
        );

        PaymentTable.getTableHeader().setPreferredSize(
            new Dimension(0, 38)
        );

        // SCROLL PANE
        JScrollPane ScrollPane =
            new JScrollPane(PaymentTable);

        ScrollPane.setBorder(
            BorderFactory.createLineBorder(
                UITheme.BORDER
            )
        );

        ScrollPane.getViewport().setBackground(
            UITheme.SURFACE
        );

        Panel.add(ScrollPane, BorderLayout.CENTER);

        return Panel;
    }

    // LOAD ORDER INFORMATION
    private void loadOrder() {

        try {

            int OrderId = Integer.parseInt(
                OrderIdField.getText().trim()
            );

            LaundryOrder Order =
                OrderController.findOrderById(OrderId);

            // VALIDATE ORDER
            if (Order == null) {

                resetSummary();

                UIDialog.showError(
                    this,
                    "Order does not exist."
                );

                return;
            }

            // DISPLAY ORDER INFORMATION
            refreshOrder(OrderId);

        } catch (NumberFormatException Exception) {

            resetSummary();

            UIDialog.showError(
                this,
                "Please enter a valid Order ID."
            );

        } catch (Exception Exception) {

            showError(Exception);
        }
    }

    // RECORD CUSTOMER PAYMENT
    private void recordPayment() {
        // BLOCK RE-ENTRY WHILE CONFIRMATION OR RECEIPT DIALOGS ARE OPEN
        if (PaymentInProgress || AmountField.getText().trim().isEmpty()) return;
        PaymentInProgress = true;
        PaymentButton.setEnabled(false);
        try {
            processPayment();
        } finally {
            PaymentInProgress = false;
            PaymentButton.setEnabled(true);
        }
    }

    private void processPayment() {

        int OrderId;

        // VALIDATE AND RECORD PAYMENT
        try {

            OrderId = Integer.parseInt(
                OrderIdField.getText().trim()
            );

            double Amount = Double.parseDouble(
                AmountField.getText().trim()
            );

            String Method =
                (String) MethodBox.getSelectedItem();

            // VALIDATE ORDER
            LaundryOrder Order =
                OrderController.findOrderById(OrderId);

            if (Order == null) {

                UIDialog.showError(
                    this,
                    "Order does not exist."
                );

                return;
            }

            // VALIDATE PAYMENT AMOUNT
            if (!Double.isFinite(Amount) ||
                Amount <= 0) {

                UIDialog.showError(
                    this,
                    "Payment amount must be greater than zero."
                );

                return;
            }

            Payment.validateAmount(Amount);

            // VALIDATE REMAINING BALANCE
            double Balance =
                OrderController.getOutstandingBalance(
                    OrderId
                );

            if (Balance <= 0) {

                UIDialog.showWarning(
                    this,
                    "This order has already been fully paid."
                );

                return;
            }

            if (Amount > Balance) {

                UIDialog.showError(
                    this,
                    "Payment cannot exceed the remaining balance of "
                    + formatMoney(Balance) + "."
                );

                return;
            }

            // CONFIRM PAYMENT
            boolean IsConfirmed =
                UIDialog.showConfirmation(
                    this,
                    "Confirm Payment",
                    "Record a payment of "
                    + formatMoney(Amount)
                    + " for Order #" + OrderId
                    + " using " + Method + "?"
                );

            if (!IsConfirmed) {
                return;
            }

            // RECORD ACTUAL PAYMENT
            OrderController.recordPayment(
                OrderId,
                Amount,
                Method
            );

        } catch (NumberFormatException Exception) {

            UIDialog.showError(
                this,
                "Enter a valid Order ID and payment amount."
            );

            return;

        } catch (Exception Exception) {

            showError(Exception);
            return;
        }

        // PAYMENT SUCCESSFULLY RECORDED
        AmountField.setText("");

        // GENERATE RECEIPT AFTER PAYMENT
        try {

            refreshOrder(OrderId);

            Receipt NewReceipt =
                ReceiptController.generateReceipt(
                    OrderId
                );

            UIDialog.showSuccess(
                this,
                "Payment recorded successfully."
            );

            ReceiptDialog.showReceipt(
                this,
                NewReceipt
            );

        } catch (Exception Exception) {

            // PREVENT ACCIDENTAL DUPLICATE PAYMENTS
            UIDialog.showWarning(
                this,
                "Payment was successfully recorded, "
                + "but the receipt or payment display "
                + "could not be updated.\n\n"
                + "Do not record the payment again.\n"
                + Exception.getMessage()
            );
        }
    }

    // VIEW CUSTOMER RECEIPT
    private void viewReceipt() {

        try {

            int OrderId = Integer.parseInt(
                OrderIdField.getText().trim()
            );

            LaundryOrder Order =
                OrderController.findOrderById(OrderId);

            // VALIDATE ORDER
            if (Order == null) {

                UIDialog.showError(
                    this,
                    "Order does not exist."
                );

                return;
            }

            // GENERATE CURRENT RECEIPT
            Receipt CurrentReceipt =
                ReceiptController.generateReceipt(
                    OrderId
                );

            // REFRESH PAYMENT INFORMATION
            refreshOrder(OrderId);

            // DISPLAY RECEIPT
            ReceiptDialog.showReceipt(
                this,
                CurrentReceipt
            );

        } catch (NumberFormatException Exception) {

            UIDialog.showError(
                this,
                "Please enter a valid Order ID."
            );

        } catch (Exception Exception) {

            UIDialog.showError(
                this,
                "Unable to generate receipt.\n"
                + Exception.getMessage()
            );
        }
    }

    // REFRESH THE CURRENT ORDER WITHOUT INTERRUPTING NAVIGATION
    public void refreshCurrentOrder() {
        try {
            int OrderId = Integer.parseInt(OrderIdField.getText().trim());
            refreshOrder(OrderId);
        } catch (NumberFormatException Exception) {
            resetSummary();
        }
    }

    // REFRESH ORDER INFORMATION
    private void refreshOrder(int OrderId) {

        LaundryOrder Order =
            OrderController.findOrderById(OrderId);

        if (Order == null) {

            resetSummary();
            return;
        }

        // RETRIEVE ACTUAL TRANSACTION AMOUNTS
        double Total = Order.getTotalAmount();

        double Paid =
            OrderController.getTotalPaid(OrderId);

        double Balance =
            OrderController.getOutstandingBalance(
                OrderId
            );

        String Status =
            OrderController.getPaymentStatus(OrderId);

        // UPDATE TRANSACTION LABELS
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

        // UPDATE BALANCE COLOR
        BalanceLabel.setForeground(
            Balance > 0
                ? UITheme.ERROR
                : UITheme.SUCCESS
        );

        // UPDATE PAYMENT STATUS COLOR
        if ("Paid".equalsIgnoreCase(Status)) {

            StatusLabel.setForeground(
                UITheme.SUCCESS
            );

        } else if (
            "Partially Paid".equalsIgnoreCase(Status)
        ) {

            StatusLabel.setForeground(
                UITheme.WARNING
            );

        } else {

            StatusLabel.setForeground(
                UITheme.ERROR
            );
        }

        // REFRESH PAYMENT HISTORY
        loadPaymentHistory(OrderId);
    }

    // LOAD PAYMENT HISTORY
    private void loadPaymentHistory(int OrderId) {

        TableModel.setRowCount(0);

        for (Payment RecordedPayment :
                OrderController.getPaymentsByOrderId(
                    OrderId
                )) {

            TableModel.addRow(new Object[]{
                RecordedPayment.getPaymentId(),
                RecordedPayment.getOrderId(),
                formatMoney(
                    RecordedPayment.getAmount()
                ),
                RecordedPayment.getPaymentMethod(),
                RecordedPayment.getPaymentStatus(),
                RecordedPayment.getPaymentDate()
                    .format(DATE_FORMAT)
            });
        }
    }

    // RESET TRANSACTION SUMMARY
    private void resetSummary() {

        TotalLabel.setText(
            "Total: " + formatMoney(0)
        );

        PaidLabel.setText(
            "Paid: " + formatMoney(0)
        );

        BalanceLabel.setText(
            "Balance: " + formatMoney(0)
        );

        StatusLabel.setText("Status: -");

        BalanceLabel.setForeground(UITheme.TEXT);
        StatusLabel.setForeground(UITheme.MUTED);

        TableModel.setRowCount(0);
    }

    // CLEAR PAYMENT FORM
    private void clearForm() {

        OrderIdField.setText("");
        AmountField.setText("");
        MethodBox.setSelectedIndex(0);

        resetSummary();

        OrderIdField.requestFocusInWindow();
    }

    // FORMAT MONETARY VALUES
    private String formatMoney(double Amount) {

        return String.format(
            Locale.US,
            "\u20B1%,.2f",
            Amount
        );
    }

    // DISPLAY PAYMENT ERROR
    private void showError(Exception Exception) {

        UIDialog.showError(
            this,
            Exception.getMessage() == null
                ? "An unexpected payment error occurred."
                : Exception.getMessage()
        );
    }
}