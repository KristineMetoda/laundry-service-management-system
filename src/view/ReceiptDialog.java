package view;

import model.Receipt;
import view.components.UITheme;
import view.components.UIButton;
import view.components.UIDialog;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.print.PrinterException;

import java.time.format.DateTimeFormatter;
import java.util.Locale;

import javax.swing.*;

public class ReceiptDialog extends JDialog {

    // RECEIPT INFORMATION
    private final Receipt ReceiptRecord;

    // RECEIPT COMPONENTS
    private final JEditorPane ReceiptPreview;

    // DATE FORMATS
    private static final DateTimeFormatter DATE_FORMAT =
        DateTimeFormatter.ofPattern("MMMM dd, yyyy");

    private static final DateTimeFormatter DATE_TIME_FORMAT =
        DateTimeFormatter.ofPattern(
            "MMM dd, yyyy - hh:mm a"
        );

    // CONSTRUCTOR
    public ReceiptDialog(Component Parent,
                         Receipt ReceiptRecord) {

        super(
            Parent instanceof Window
                ? (Window) Parent
                : Parent == null
                    ? null
                    : SwingUtilities.getWindowAncestor(Parent),
            "Receipt Preview",
            ModalityType.APPLICATION_MODAL
        );

        if (ReceiptRecord == null) {
            throw new IllegalArgumentException(
                "Receipt information is required."
            );
        }

        this.ReceiptRecord = ReceiptRecord;

        // DIALOG CONFIGURATION
        setSize(620, 720);
        setMinimumSize(new Dimension(480, 420));
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel MainPanel = new JPanel(
            new BorderLayout(0, UITheme.MEDIUM_GAP)
        );

        MainPanel.setBackground(UITheme.BACKGROUND);
        MainPanel.setBorder(UITheme.createPadding(20));

        // INITIALIZE RECEIPT PREVIEW
        ReceiptPreview = new JEditorPane();
        ReceiptPreview.setContentType("text/html");
        ReceiptPreview.setEditable(false);
        ReceiptPreview.setBackground(UITheme.SURFACE);
        ReceiptPreview.setText(generateReceiptHTML());
        ReceiptPreview.setCaretPosition(0);

        JScrollPane ScrollPane =
            new JScrollPane(ReceiptPreview);

        ScrollPane.setBorder(
            BorderFactory.createLineBorder(UITheme.BORDER)
        );

        ScrollPane.getVerticalScrollBar()
            .setUnitIncrement(16);

        // ADD DIALOG COMPONENTS
        MainPanel.add(createHeader(), BorderLayout.NORTH);
        MainPanel.add(ScrollPane, BorderLayout.CENTER);
        MainPanel.add(createButtons(), BorderLayout.SOUTH);

        setContentPane(MainPanel);

        // FIT DIALOG TO AVAILABLE SCREEN
        RectangleAdjustment();

        setLocationRelativeTo(Parent);

        // ESCAPE KEY TO CLOSE
        getRootPane().registerKeyboardAction(
            e -> dispose(),
            KeyStroke.getKeyStroke("ESCAPE"),
            JComponent.WHEN_IN_FOCUSED_WINDOW
        );
    }

    // ADJUST DIALOG SIZE
    private void RectangleAdjustment() {

        java.awt.Rectangle ScreenBounds =
            java.awt.GraphicsEnvironment
                .getLocalGraphicsEnvironment()
                .getMaximumWindowBounds();

        setSize(
            Math.min(getWidth(), ScreenBounds.width - 40),
            Math.min(getHeight(), ScreenBounds.height - 40)
        );
    }

    // CREATE DIALOG HEADER
    private JPanel createHeader() {

        JPanel HeaderPanel = new JPanel();
        HeaderPanel.setLayout(
            new BoxLayout(HeaderPanel, BoxLayout.Y_AXIS)
        );

        HeaderPanel.setBackground(UITheme.BACKGROUND);

        JLabel TitleLabel =
            new JLabel("Receipt Preview");

        TitleLabel.setFont(UITheme.TITLE_FONT);
        TitleLabel.setForeground(UITheme.NAVY);

        JLabel DescriptionLabel = new JLabel(
            "Review and print transaction details."
        );

        DescriptionLabel.setFont(UITheme.BODY_FONT);
        DescriptionLabel.setForeground(UITheme.MUTED);

        HeaderPanel.add(TitleLabel);
        HeaderPanel.add(Box.createVerticalStrut(5));
        HeaderPanel.add(DescriptionLabel);

        return HeaderPanel;
    }

    // CREATE ACTION BUTTONS
    private JPanel createButtons() {

        JPanel ButtonPanel = new JPanel(
            new FlowLayout(
                FlowLayout.RIGHT,
                UITheme.SMALL_GAP,
                0
            )
        );

        ButtonPanel.setBackground(UITheme.BACKGROUND);

        UIButton CloseButton = new UIButton(
            "Close",
            UIButton.Type.NEUTRAL
        );

        UIButton PrintButton = new UIButton(
            "Print Receipt",
            UIButton.Type.PRIMARY
        );

        // BUTTON EVENTS
        CloseButton.addActionListener(
            e -> dispose()
        );

        PrintButton.addActionListener(
            e -> printReceipt()
        );

        ButtonPanel.add(CloseButton);
        ButtonPanel.add(PrintButton);

        return ButtonPanel;
    }

    // GENERATE RECEIPT CONTENT
    private String generateReceiptHTML() {

        StringBuilder HTML = new StringBuilder();

        // RECEIPT STYLING
        HTML.append("<html><head><style>");

        HTML.append(
            "body {"
            + "font-family: sans-serif;"
            + "font-size: 11pt;"
            + "color: #23324B;"
            + "background-color: #FFFFFF;"
            + "margin: 24px;"
            + "}"
        );

        HTML.append(
            "h1 {"
            + "color: #192D4B;"
            + "font-size: 22pt;"
            + "margin-bottom: 4px;"
            + "}"
        );

        HTML.append(
            "h2 {"
            + "color: #192D4B;"
            + "font-size: 13pt;"
            + "margin-top: 14px;"
            + "margin-bottom: 8px;"
            + "}"
        );

        HTML.append(
            "p { margin-top: 4px; margin-bottom: 4px; }"
        );

        HTML.append(
            ".muted { color: #788291; font-size: 10pt; }"
        );

        HTML.append(
            ".section {"
            + "background-color: #F5F7FA;"
            + "padding: 10px;"
            + "}"
        );

        HTML.append(
            "td { padding: 5px; }"
        );

        HTML.append("</style></head><body>");

        // BUSINESS HEADER
        HTML.append("<div align='center'>");
        HTML.append("<h1>LAUNDRY CARE</h1>");

        HTML.append(
            "<p class='muted'>SERVICE MANAGEMENT</p>"
        );

        HTML.append("<hr>");
        HTML.append("<h2>CUSTOMER RECEIPT</h2>");
        HTML.append("</div>");

        // RECEIPT INFORMATION
        HTML.append("<table width='100%'>");

        HTML.append(createRow(
            "Receipt No.",
            ReceiptRecord.getReceiptId()
        ));

        HTML.append(createRow(
            "Generated",
            ReceiptRecord.getReceiptDate()
                .format(DATE_TIME_FORMAT)
        ));

        HTML.append(createRow(
            "Order ID",
            String.valueOf(ReceiptRecord.getOrderId())
        ));

        HTML.append(createRow(
            "Customer",
            ReceiptRecord.getCustomerName()
        ));

        HTML.append(createRow(
            "Order Date",
            ReceiptRecord.getOrderDate()
                .format(DATE_FORMAT)
        ));

        HTML.append(createRow(
            "Order Status",
            ReceiptRecord.getOrderStatus()
        ));

        HTML.append("</table>");
        HTML.append("<hr>");

        // LAUNDRY SERVICE DETAILS
        HTML.append("<h2>LAUNDRY SERVICES</h2>");

        for (String Details :
                ReceiptRecord.getServiceDetails()) {

            HTML.append("<div class='section'>");
            HTML.append(formatDetails(Details));
            HTML.append("</div><br>");
        }

        HTML.append("<hr>");

        // PAYMENT DETAILS
        HTML.append("<h2>PAYMENT DETAILS</h2>");

        if (ReceiptRecord.getPaymentDetails().isEmpty()) {

            HTML.append(
                "<p class='muted'>"
                + "No completed payments recorded."
                + "</p>"
            );

        } else {

            for (String Details :
                    ReceiptRecord.getPaymentDetails()) {

                HTML.append("<div class='section'>");
                HTML.append(formatDetails(Details));
                HTML.append("</div><br>");
            }
        }

        HTML.append("<hr>");

        // TRANSACTION SUMMARY
        HTML.append("<h2>TRANSACTION SUMMARY</h2>");
        HTML.append("<table width='100%'>");

        HTML.append(createAmountRow(
            "Total Charges",
            ReceiptRecord.getTotalAmount(),
            "#192D4B"
        ));

        HTML.append(createAmountRow(
            "Amount Paid",
            ReceiptRecord.getAmountPaid(),
            "#37A578"
        ));

        HTML.append(createAmountRow(
            "Remaining Balance",
            ReceiptRecord.getRemainingBalance(),
            ReceiptRecord.getRemainingBalance() > 0
                ? "#C74646"
                : "#37A578"
        ));

        // PAYMENT STATUS
        HTML.append(
            "<tr><td><b>Payment Status</b></td>"
        );

        HTML.append(
            "<td align='right'><b>"
            + "<font color='"
            + getPaymentStatusColor()
            + "'>"
            + escapeHTML(
                ReceiptRecord.getPaymentStatus()
            )
            + "</font></b></td></tr>"
        );

        HTML.append("</table>");
        HTML.append("<hr>");

        // RECEIPT FOOTER
        HTML.append("<div align='center'>");

        HTML.append(
            "<p><b>Thank you for choosing "
            + "Laundry Care!</b></p>"
        );

        HTML.append(
            "<p class='muted'>Please keep this "
            + "receipt for your reference.</p>"
        );

        HTML.append("</div>");
        HTML.append("</body></html>");

        return HTML.toString();
    }

    // CREATE INFORMATION ROW
    private String createRow(String Label, String Value) {

        return "<tr>"
            + "<td class='muted'>"
            + escapeHTML(Label)
            + "</td>"
            + "<td align='right'><b>"
            + escapeHTML(Value)
            + "</b></td>"
            + "</tr>";
    }

    // CREATE TRANSACTION AMOUNT ROW
    private String createAmountRow(
            String Label,
            double Amount,
            String Color) {

        return "<tr>"
            + "<td><b>"
            + escapeHTML(Label)
            + "</b></td>"
            + "<td align='right'><b>"
            + "<font color='" + Color + "'>"
            + formatMoney(Amount)
            + "</font></b></td>"
            + "</tr>";
    }

    // FORMAT SERVICE AND PAYMENT DETAILS
    private String formatDetails(String Details) {

        String[] Lines = Details.split("\\R");
        StringBuilder Content = new StringBuilder();

        for (int i = 0; i < Lines.length; i++) {

            if (i == 0) {

                Content.append("<b>");
                Content.append(escapeHTML(Lines[i]));
                Content.append("</b><br>");

            } else {

                Content.append(escapeHTML(Lines[i]));
                Content.append("<br>");
            }
        }

        return Content.toString();
    }

    // DETERMINE PAYMENT STATUS COLOR
    private String getPaymentStatusColor() {

        String Status =
            ReceiptRecord.getPaymentStatus();

        if ("Paid".equalsIgnoreCase(Status)) {

            return "#37A578";

        } else if (
            "Partially Paid".equalsIgnoreCase(Status)
        ) {

            return "#B7791F";

        } else {

            return "#C74646";
        }
    }

    // FORMAT MONETARY VALUES
    private String formatMoney(double Amount) {

        return String.format(
            Locale.US,
            "\u20B1%,.2f",
            Amount
        );
    }

    // PREVENT INVALID HTML CONTENT
    private String escapeHTML(String Value) {

        if (Value == null) {
            return "";
        }

        return Value
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;");
    }

    // PRINT RECEIPT
    private void printReceipt() {

        try {

            boolean IsPrinted = ReceiptPreview.print();

            if (IsPrinted) {

                UIDialog.showSuccess(
                    this,
                    "Receipt successfully sent to printer."
                );
            }

        } catch (PrinterException |
                 java.awt.HeadlessException Exception) {

            UIDialog.showError(
                this,
                "Unable to print the receipt.\n"
                + Exception.getMessage()
            );
        }
    }

    // DISPLAY RECEIPT
    public static void showReceipt(
            Component Parent,
            Receipt ReceiptRecord) {

        ReceiptDialog Dialog =
            new ReceiptDialog(Parent, ReceiptRecord);

        Dialog.setVisible(true);
    }
}