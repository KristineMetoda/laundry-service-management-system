package view;

import manager.HistoryManager;
import manager.ReceiptManager;

import model.LaundryOrder;
import model.Customer;
import model.Payment;
import model.Receipt;

import view.components.UITheme;
import view.components.UIButton;
import view.components.UITable;
import view.components.UIDialog;

import javax.swing.*;

import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class OrderDetailsDialog extends JDialog {

    // BACKEND MANAGERS
    private final HistoryManager HistoryController;
    private final ReceiptManager ReceiptController;

    // SELECTED ORDER
    private final LaundryOrder OrderRecord;

    // DATE FORMATS
    private static final DateTimeFormatter ORDER_DATE_FORMAT =
        DateTimeFormatter.ofPattern("MMM dd, yyyy");

    private static final DateTimeFormatter PAYMENT_DATE_FORMAT =
        DateTimeFormatter.ofPattern("MMM dd, yyyy - hh:mm a");

    // CONSTRUCTOR
    public OrderDetailsDialog(
            Component Parent,
            HistoryManager HistoryController,
            ReceiptManager ReceiptController,
            int OrderId) {

        super(
            Parent instanceof Window
                ? (Window) Parent
                : SwingUtilities.getWindowAncestor(Parent),
            "Order Details",
            Dialog.ModalityType.APPLICATION_MODAL
        );

        // VALIDATE MANAGERS
        if (HistoryController == null ||
            ReceiptController == null) {

            throw new IllegalArgumentException(
                "History and receipt managers are required."
            );
        }

        this.HistoryController = HistoryController;
        this.ReceiptController = ReceiptController;

        // RETRIEVE SELECTED ORDER
        this.OrderRecord =
            HistoryController.findOrderById(OrderId);

        if (OrderRecord == null) {

            throw new IllegalArgumentException(
                "Order does not exist."
            );
        }

        // WINDOW CONFIGURATION
        setSize(780, 760);
        setMinimumSize(new Dimension(540, 420));
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel MainPanel = new JPanel(
            new BorderLayout(0, 15)
        );

        MainPanel.setBackground(UITheme.BACKGROUND);
        MainPanel.setBorder(UITheme.createPadding(20));

        // INITIALIZE INTERFACE
        MainPanel.add(
            createHeaderPanel(),
            BorderLayout.NORTH
        );

        MainPanel.add(
            createScrollableContent(),
            BorderLayout.CENTER
        );

        MainPanel.add(
            createActionPanel(),
            BorderLayout.SOUTH
        );

        setContentPane(MainPanel);

        // CLOSE USING ESCAPE KEY
        getRootPane().registerKeyboardAction(
            Event -> dispose(),
            KeyStroke.getKeyStroke("ESCAPE"),
            JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        // ADJUST WINDOW TO AVAILABLE SCREEN SIZE
        Rectangle ScreenBounds =
            GraphicsEnvironment
                .getLocalGraphicsEnvironment()
                .getMaximumWindowBounds();

        setSize(
            Math.min(getWidth(), ScreenBounds.width),
            Math.min(getHeight(), ScreenBounds.height)
        );

        setLocationRelativeTo(Parent);
    }

    // CREATE HEADER PANEL
    private JPanel createHeaderPanel() {

        JPanel Panel = new JPanel(
            new BorderLayout(10, 5)
        );

        Panel.setOpaque(false);

        JPanel TextPanel = new JPanel(
            new GridLayout(2, 1, 0, 5)
        );

        TextPanel.setOpaque(false);

        JLabel Title = new JLabel(
            "Order #" + OrderRecord.getOrderId()
        );

        Title.setFont(UITheme.TITLE_FONT);
        Title.setForeground(UITheme.NAVY);

        JLabel Subtitle = new JLabel(
            "Complete laundry transaction details"
        );

        Subtitle.setFont(UITheme.BODY_FONT);
        Subtitle.setForeground(UITheme.MUTED);

        TextPanel.add(Title);
        TextPanel.add(Subtitle);

        // ORDER STATUS
        JLabel Status = new JLabel(
            OrderRecord.getStatus()
        );

        Status.setFont(UITheme.LABEL_FONT);

        Status.setForeground(
            getOrderStatusColor(
                OrderRecord.getStatus()
            )
        );

        Status.setHorizontalAlignment(
            SwingConstants.CENTER
        );

        Status.setOpaque(true);
        Status.setBackground(UITheme.SURFACE);
        Status.setBorder(createCardBorder(12));

        Panel.add(TextPanel, BorderLayout.CENTER);
        Panel.add(Status, BorderLayout.EAST);

        return Panel;
    }

    // CREATE SCROLLABLE CONTENT
    private JScrollPane createScrollableContent() {

        JPanel Content = new JPanel();

        Content.setLayout(
            new BoxLayout(Content, BoxLayout.Y_AXIS)
        );

        Content.setBackground(UITheme.BACKGROUND);

        addSection(
            Content,
            createOrderInformationPanel()
        );

        addSection(
            Content,
            createCustomerInformationPanel()
        );

        addSection(
            Content,
            createServiceDetailsPanel()
        );

        addSection(
            Content,
            createPaymentHistoryPanel()
        );

        addSection(
            Content,
            createFinancialSummaryPanel()
        );

        JScrollPane ScrollPane =
            new JScrollPane(Content);

        ScrollPane.setBorder(null);

        ScrollPane.setHorizontalScrollBarPolicy(
            JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        ScrollPane.setVerticalScrollBarPolicy(
            JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        ScrollPane.getVerticalScrollBar()
            .setUnitIncrement(16);

        ScrollPane.getViewport().setBackground(
            UITheme.BACKGROUND
        );

        return ScrollPane;
    }

    // ADD SECTION TO CONTENT
    private void addSection(
            JPanel Content,
            JPanel Section) {

        Section.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        Section.setMaximumSize(
            new Dimension(
                Integer.MAX_VALUE,
                Section.getPreferredSize().height
            )
        );

        Content.add(Section);
        Content.add(Box.createVerticalStrut(12));
    }

    // CREATE ORDER INFORMATION
    private JPanel createOrderInformationPanel() {

        JPanel Panel = createSection(
            "Order Information"
        );

        addInformationRow(
            Panel,
            "Order ID",
            String.valueOf(
                OrderRecord.getOrderId()
            )
        );

        addInformationRow(
            Panel,
            "Order Date",
            OrderRecord.getOrderDate().format(
                ORDER_DATE_FORMAT
            )
        );

        addInformationRow(
            Panel,
            "Order Status",
            OrderRecord.getStatus()
        );

        addInformationRow(
            Panel,
            "Payment Status",
            HistoryController.getPaymentStatus(
                OrderRecord.getOrderId()
            )
        );

        return Panel;
    }

    // CREATE CUSTOMER INFORMATION
    private JPanel createCustomerInformationPanel() {

        JPanel Panel = createSection(
            "Customer Information"
        );

        Customer CustomerRecord =
            OrderRecord.getCustomer();

        addInformationRow(
            Panel,
            "Customer ID",
            String.valueOf(
                CustomerRecord.getCustomerId()
            )
        );

        addInformationRow(
            Panel,
            "Customer Name",
            CustomerRecord.getName()
        );

        addInformationRow(
            Panel,
            "Phone Number",
            CustomerRecord.getPhoneNumber()
        );

        addInformationRow(
            Panel,
            "Address",
            CustomerRecord.getAddress()
        );

        return Panel;
    }

    // CREATE LAUNDRY SERVICE DETAILS
    private JPanel createServiceDetailsPanel() {

        JPanel Panel = createSection(
            "Laundry Service Details"
        );

        // RETRIEVE SERVICE INFORMATION
        StringBuilder Details =
            new StringBuilder();

        if (OrderRecord.getItems().isEmpty()) {

            Details.append(
                OrderRecord.getService()
                    .getServiceName()
            );

            Details.append("\n");

            if (OrderRecord.getSavedPricingType()
                    == model.LaundryService.PricingType.PER_KILO) {

                Details.append("Weight: ")
                    .append(OrderRecord.getWeight())
                    .append(" kg\n");

                Details.append("Rate: ")
                    .append(formatMoney(
                        OrderRecord.getSavedRate()
                    ))
                    .append(" / kg\n");

            } else {

                Details.append("Rate: ")
                    .append(formatMoney(
                        OrderRecord.getSavedRate()
                    ))
                    .append(" / item\n");
            }

            Details.append("Charge: ")
                .append(formatMoney(
                    OrderRecord.getTotalAmount()
                ));

        } else {

            int ItemNumber = 1;

            for (model.LaundryItem Item :
                    OrderRecord.getItems()) {

                Details.append(ItemNumber++)
                    .append(". ")
                    .append(Item.getItemDescription())
                    .append("\n");

                Details.append("Service: ")
                    .append(
                        Item.getService()
                            .getServiceName()
                    )
                    .append("\n");

                if (Item.getSavedPricingType()
                        == model.LaundryService.PricingType.PER_KILO) {

                    Details.append("Weight: ")
                        .append(Item.getWeight())
                        .append(" kg\n");

                    Details.append("Rate: ")
                        .append(formatMoney(
                            Item.getSavedRate()
                        ))
                        .append(" / kg\n");

                } else {

                    Details.append("Quantity: ")
                        .append(Item.getQuantity())
                        .append(" item(s)\n");

                    Details.append("Rate: ")
                        .append(formatMoney(
                            Item.getSavedRate()
                        ))
                        .append(" / item\n");
                }

                Details.append("Charge: ")
                    .append(formatMoney(
                        Item.calculateCharge()
                    ))
                    .append("\n\n");
            }
        }

        // READ-ONLY SERVICE INFORMATION
        JTextArea ServiceDetails = new JTextArea(
            Details.toString().trim()
        );

        ServiceDetails.setEditable(false);
        ServiceDetails.setFocusable(false);
        ServiceDetails.setLineWrap(true);
        ServiceDetails.setWrapStyleWord(true);

        ServiceDetails.setFont(UITheme.BODY_FONT);
        ServiceDetails.setForeground(UITheme.TEXT);
        ServiceDetails.setBackground(UITheme.BACKGROUND);

        ServiceDetails.setBorder(
            UITheme.createPadding(12)
        );

        ServiceDetails.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        ServiceDetails.setRows(
            Math.max(
                4,
                Math.min(
                    12,
                    ServiceDetails.getLineCount()
                )
            )
        );

        JScrollPane ServiceScroll =
            new JScrollPane(ServiceDetails);

        ServiceScroll.setBorder(null);

        ServiceScroll.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        Panel.add(ServiceScroll);

        return Panel;
    }

    // CREATE ASSOCIATED PAYMENT HISTORY
    private JPanel createPaymentHistoryPanel() {

        JPanel Panel = createSection(
            "Associated Payment Records"
        );

        java.util.List<Payment> Payments =
            HistoryController.getPaymentsByOrderId(
                OrderRecord.getOrderId()
            );

        // DISPLAY PAYMENT COUNT
        JLabel PaymentCount = new JLabel(
            Payments.size()
            + (Payments.size() == 1
                ? " recorded payment"
                : " recorded payments")
        );

        PaymentCount.setFont(UITheme.BODY_FONT);
        PaymentCount.setForeground(UITheme.MUTED);

        PaymentCount.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        Panel.add(PaymentCount);
        Panel.add(Box.createVerticalStrut(10));

        // HANDLE UNPAID ORDERS
        if (Payments.isEmpty()) {

            JLabel EmptyMessage = new JLabel(
                "No payment transactions recorded."
            );

            EmptyMessage.setFont(UITheme.BODY_FONT);
            EmptyMessage.setForeground(UITheme.MUTED);

            EmptyMessage.setAlignmentX(
                Component.LEFT_ALIGNMENT
            );

            Panel.add(EmptyMessage);

            return Panel;
        }

        // CREATE PAYMENT TABLE
        UITable PaymentTable = new UITable(
            new String[]{
                "Payment ID",
                "Payment Date",
                "Method",
                "Amount",
                "Status"
            }
        );

        for (Payment RecordedPayment : Payments) {

            PaymentTable.addRow(new Object[]{
                RecordedPayment.getPaymentId(),

                RecordedPayment.getPaymentDate()
                    .format(PAYMENT_DATE_FORMAT),

                RecordedPayment.getPaymentMethod(),

                formatMoney(
                    RecordedPayment.getAmount()
                ),

                RecordedPayment.getPaymentStatus()
            });
        }

        PaymentTable.setPreferredSize(
            new Dimension(
                600,
                Math.min(
                    240,
                    45 + Payments.size()
                        * UITheme.TABLE_ROW_HEIGHT
                )
            )
        );

        PaymentTable.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        Panel.add(PaymentTable);

        return Panel;
    }

    // CREATE FINANCIAL SUMMARY
    private JPanel createFinancialSummaryPanel() {

        JPanel Panel = createSection(
            "Financial Summary"
        );

        int OrderId = OrderRecord.getOrderId();

        double Total =
            OrderRecord.getTotalAmount();

        double Paid =
            HistoryController.getTotalPaid(OrderId);

        double Balance =
            HistoryController.getOutstandingBalance(
                OrderId
            );

        String PaymentStatus =
            HistoryController.getPaymentStatus(
                OrderId
            );

        addSummaryRow(
            Panel,
            "Total Charges",
            formatMoney(Total),
            UITheme.NAVY
        );

        addSummaryRow(
            Panel,
            "Amount Paid",
            formatMoney(Paid),
            UITheme.SUCCESS
        );

        JSeparator Separator = new JSeparator();

        Separator.setForeground(UITheme.BORDER);

        Separator.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 1)
        );

        Panel.add(Box.createVerticalStrut(8));
        Panel.add(Separator);
        Panel.add(Box.createVerticalStrut(8));

        addSummaryRow(
            Panel,
            "Remaining Balance",
            formatMoney(Balance),
            Balance > 0
                ? UITheme.ERROR
                : UITheme.SUCCESS
        );

        addSummaryRow(
            Panel,
            "Payment Status",
            PaymentStatus,
            getPaymentStatusColor(PaymentStatus)
        );

        return Panel;
    }

    // CREATE ACTION BUTTONS
    private JPanel createActionPanel() {

        JPanel Panel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 10, 0)
        );

        Panel.setOpaque(false);

        UIButton CloseButton = new UIButton(
            "Close",
            UIButton.Type.NEUTRAL
        );

        UIButton ReceiptButton = new UIButton(
            "View Receipt",
            UIButton.Type.PRIMARY
        );

        CloseButton.addActionListener(
            Event -> dispose()
        );

        ReceiptButton.addActionListener(
            Event -> viewReceipt()
        );

        Panel.add(CloseButton);
        Panel.add(ReceiptButton);

        return Panel;
    }

    // VIEW RECEIPT
    private void viewReceipt() {

        try {

            Receipt CurrentReceipt =
                ReceiptController.generateReceipt(
                    OrderRecord.getOrderId()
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

    // CREATE STANDARD INFORMATION SECTION
    private JPanel createSection(String Title) {

        JPanel Panel = new JPanel();

        Panel.setLayout(
            new BoxLayout(Panel, BoxLayout.Y_AXIS)
        );

        Panel.setBackground(UITheme.SURFACE);
        Panel.setBorder(createCardBorder(15));

        JLabel SectionTitle = new JLabel(Title);

        SectionTitle.setFont(
            new Font("SansSerif", Font.BOLD, 16)
        );

        SectionTitle.setForeground(UITheme.NAVY);

        SectionTitle.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        Panel.add(SectionTitle);
        Panel.add(Box.createVerticalStrut(12));

        return Panel;
    }

    // ADD INFORMATION ROW
    private void addInformationRow(
            JPanel Panel,
            String Label,
            String Value) {

        JPanel Row = new JPanel(
            new BorderLayout(15, 0)
        );

        Row.setOpaque(false);

        JLabel NameLabel = new JLabel(Label);

        NameLabel.setFont(UITheme.BODY_FONT);
        NameLabel.setForeground(UITheme.MUTED);

        NameLabel.setPreferredSize(
            new Dimension(130, 24)
        );

        JTextArea ValueLabel = new JTextArea(
            Value == null ? "-" : Value
        );

        ValueLabel.setEditable(false);
        ValueLabel.setFocusable(false);
        ValueLabel.setOpaque(false);
        ValueLabel.setLineWrap(true);
        ValueLabel.setWrapStyleWord(true);

        ValueLabel.setFont(UITheme.LABEL_FONT);
        ValueLabel.setForeground(UITheme.TEXT);

        Row.add(NameLabel, BorderLayout.WEST);
        Row.add(ValueLabel, BorderLayout.CENTER);

        Row.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        Panel.add(Row);
        Panel.add(Box.createVerticalStrut(6));
    }

    // ADD FINANCIAL SUMMARY ROW
    private void addSummaryRow(
            JPanel Panel,
            String Label,
            String Value,
            Color ValueColor) {

        JPanel Row = new JPanel(
            new BorderLayout(10, 0)
        );

        Row.setOpaque(false);

        JLabel NameLabel = new JLabel(Label);

        NameLabel.setFont(UITheme.LABEL_FONT);
        NameLabel.setForeground(UITheme.TEXT);

        JLabel ValueLabel = new JLabel(Value);

        ValueLabel.setFont(
            new Font("SansSerif", Font.BOLD, 15)
        );

        ValueLabel.setForeground(ValueColor);

        Row.add(NameLabel, BorderLayout.WEST);
        Row.add(ValueLabel, BorderLayout.EAST);

        Row.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        Panel.add(Row);
        Panel.add(Box.createVerticalStrut(10));
    }

    // GET ORDER STATUS COLOR
    private Color getOrderStatusColor(String Status) {

        if ("Released".equalsIgnoreCase(Status) ||
            "Ready for Pickup".equalsIgnoreCase(Status)) {

            return UITheme.SUCCESS;
        }

        if ("Washing".equalsIgnoreCase(Status)) {

            return UITheme.WARNING;
        }

        if ("Cancelled".equalsIgnoreCase(Status) ||
            "Canceled".equalsIgnoreCase(Status)) {

            return UITheme.ERROR;
        }

        return UITheme.PRIMARY;
    }

    // GET PAYMENT STATUS COLOR
    private Color getPaymentStatusColor(
            String Status) {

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

    // CREATE STANDARD CARD BORDER
    private javax.swing.border.Border createCardBorder(
            int Padding) {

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

    // DISPLAY ORDER DETAILS DIALOG
    public static void showOrderDetails(
            Component Parent,
            HistoryManager HistoryController,
            ReceiptManager ReceiptController,
            int OrderId) {

        OrderDetailsDialog Dialog =
            new OrderDetailsDialog(
                Parent,
                HistoryController,
                ReceiptController,
                OrderId
            );

        Dialog.setVisible(true);
    }
}