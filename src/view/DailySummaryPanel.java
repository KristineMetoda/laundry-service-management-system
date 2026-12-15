package view;

import manager.OrderManager;
import manager.DailySummaryManager;

import model.DailySummary;
import model.LaundryOrder;
import model.Payment;

import view.components.UITheme;
import view.components.UIButton;
import view.components.UITable;
import view.components.UIDialog;

import javax.swing.*;
import javax.swing.border.Border;

import java.awt.*;
import java.awt.event.HierarchyEvent;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import java.text.ParseException;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class DailySummaryPanel extends JPanel {

    // DAILY SUMMARY MANAGER
    private final DailySummaryManager SummaryController;

    // DATE SELECTION COMPONENTS
    private JSpinner DateSpinner;
    private JLabel SummaryDateLabel;
    private JLabel LastUpdatedLabel;

    // SUMMARY VALUE LABELS
    private JLabel TotalOrdersLabel;
    private JLabel TotalOrderValueLabel;
    private JLabel TotalCollectedLabel;
    private JLabel TotalOutstandingLabel;

    // ORDER STATUS COMPONENTS
    private JLabel ReceivedLabel;
    private JLabel WashingLabel;
    private JLabel ReadyForPickupLabel;
    private JLabel ReleasedLabel;
    private JLabel OtherOrdersLabel;

    private JProgressBar ReceivedBar;
    private JProgressBar WashingBar;
    private JProgressBar ReadyForPickupBar;
    private JProgressBar ReleasedBar;
    private JProgressBar OtherOrdersBar;

    // PAYMENT STATUS COMPONENTS
    private JLabel PaidLabel;
    private JLabel PartiallyPaidLabel;
    private JLabel UnpaidLabel;

    // TRANSACTION TABLES
    private UITable OrderTable;
    private UITable PaymentTable;

    // TRANSACTION INFORMATION LABELS
    private JLabel OrderCountLabel;
    private JLabel PaymentCountLabel;
    private JLabel PaymentTotalLabel;

    // DATE FORMATS
    private static final DateTimeFormatter DATE_FORMAT =
        DateTimeFormatter.ofPattern(
            "MMMM dd, yyyy",
            Locale.US
        );

    private static final DateTimeFormatter PAYMENT_DATE_FORMAT =
        DateTimeFormatter.ofPattern(
            "MMM dd, yyyy - hh:mm a",
            Locale.US
        );

    // ADDITIONAL STATUS COLORS
    private static final Color WASHING_COLOR =
        new Color(105, 148, 196);

    private static final Color AMBER_COLOR =
        new Color(183, 121, 31);

    // CONSTRUCTOR
    public DailySummaryPanel(
            OrderManager OrderController) {

        if (OrderController == null) {

            throw new IllegalArgumentException(
                "Order manager cannot be null."
            );
        }

        // INITIALIZE SUMMARY MANAGER
        SummaryController =
            new DailySummaryManager(OrderController);

        // CONFIGURE MAIN PANEL
        setLayout(new BorderLayout(0, 15));
        setBackground(UITheme.BACKGROUND);
        setBorder(UITheme.createPadding(20));

        // CREATE INTERFACE COMPONENTS
        add(
            createHeaderPanel(),
            BorderLayout.NORTH
        );

        add(
            createScrollableContent(),
            BorderLayout.CENTER
        );

        // AUTOMATICALLY REFRESH WHEN SCREEN IS SHOWN
        addHierarchyListener(Event -> {

            if ((Event.getChangeFlags()
                    & HierarchyEvent.SHOWING_CHANGED) != 0
                    && isShowing()) {

                refreshSummary();
            }
        });

        // LOAD INITIAL SUMMARY
        refreshSummary();
    }

    // CREATE HEADER PANEL
    private JPanel createHeaderPanel() {

        JPanel HeaderPanel = new JPanel(
            new BorderLayout(15, 0)
        );

        HeaderPanel.setOpaque(false);

        JPanel TitlePanel = new JPanel();

        TitlePanel.setLayout(
            new BoxLayout(TitlePanel, BoxLayout.Y_AXIS)
        );

        TitlePanel.setOpaque(false);

        JLabel TitleLabel = new JLabel(
            "Daily Transaction Summary"
        );

        TitleLabel.setFont(UITheme.TITLE_FONT);
        TitleLabel.setForeground(UITheme.NAVY);

        JLabel SubtitleLabel = createLabel(
            "Monitor daily laundry operations "
            + "and financial collections.",
            UITheme.MUTED,
            13,
            Font.PLAIN
        );

        TitlePanel.add(TitleLabel);
        TitlePanel.add(Box.createVerticalStrut(5));
        TitlePanel.add(SubtitleLabel);

        // REFRESH BUTTON
        UIButton RefreshButton = new UIButton(
            "Refresh Summary",
            UIButton.Type.SECONDARY
        );

        RefreshButton.addActionListener(
            Event -> refreshSummary()
        );

        JPanel ButtonPanel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 0, 0)
        );

        ButtonPanel.setOpaque(false);
        ButtonPanel.add(RefreshButton);

        HeaderPanel.add(
            TitlePanel,
            BorderLayout.CENTER
        );

        HeaderPanel.add(
            ButtonPanel,
            BorderLayout.EAST
        );

        return HeaderPanel;
    }

    // CREATE SCROLLABLE CONTENT
    private JScrollPane createScrollableContent() {

        JPanel ContentPanel = new JPanel();

        ContentPanel.setLayout(
            new BoxLayout(
                ContentPanel,
                BoxLayout.Y_AXIS
            )
        );

        ContentPanel.setBackground(
            UITheme.BACKGROUND
        );

        // CREATE CONTENT SECTIONS
        addContentSection(
            ContentPanel,
            createDateSelectionPanel()
        );

        addContentSection(
            ContentPanel,
            createSummaryCards()
        );

        addContentSection(
            ContentPanel,
            createStatusBreakdownPanel()
        );

        addContentSection(
            ContentPanel,
            createOrderRecordsPanel()
        );

        addContentSection(
            ContentPanel,
            createPaymentRecordsPanel()
        );

        addContentSection(
            ContentPanel,
            createInformationPanel()
        );

        // CONFIGURE SCROLL PANE
        JScrollPane ScrollPane =
            new JScrollPane(ContentPanel);

        ScrollPane.setBorder(
            BorderFactory.createEmptyBorder()
        );

        ScrollPane.getViewport().setBackground(
            UITheme.BACKGROUND
        );

        ScrollPane.setHorizontalScrollBarPolicy(
            JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        ScrollPane.setVerticalScrollBarPolicy(
            JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        ScrollPane.getVerticalScrollBar()
            .setUnitIncrement(16);

        return ScrollPane;
    }

    // ADD SECTION TO SCROLLABLE CONTENT
    private void addContentSection(
            JPanel ContentPanel,
            JPanel SectionPanel) {

        SectionPanel.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        SectionPanel.setMaximumSize(
            new Dimension(
                Integer.MAX_VALUE,
                SectionPanel.getPreferredSize().height
            )
        );

        ContentPanel.add(SectionPanel);

        ContentPanel.add(
            Box.createVerticalStrut(15)
        );
    }

    // CREATE DATE SELECTION PANEL
    private JPanel createDateSelectionPanel() {

        JPanel DatePanel = new JPanel(
            new BorderLayout(10, 10)
        );

        DatePanel.setBackground(UITheme.SURFACE);
        DatePanel.setBorder(createCardBorder(15));

        // DATE SELECTION TITLE
        JPanel DateTitlePanel = new JPanel();

        DateTitlePanel.setLayout(
            new BoxLayout(
                DateTitlePanel,
                BoxLayout.Y_AXIS
            )
        );

        DateTitlePanel.setOpaque(false);

        JLabel DateTitle = createSectionTitle(
            "Transaction Date"
        );

        SummaryDateLabel = createLabel(
            LocalDate.now().format(DATE_FORMAT),
            UITheme.MUTED,
            13,
            Font.PLAIN
        );

        DateTitlePanel.add(DateTitle);

        DateTitlePanel.add(
            Box.createVerticalStrut(4)
        );

        DateTitlePanel.add(SummaryDateLabel);

        // DATE SPINNER
        SpinnerDateModel DateModel =
            new SpinnerDateModel(
                new Date(),
                null,
                null,
                Calendar.DAY_OF_MONTH
            );

        DateSpinner = new JSpinner(DateModel);

        JSpinner.DateEditor DateEditor =
            new JSpinner.DateEditor(
                DateSpinner,
                "yyyy-MM-dd"
            );

        DateSpinner.setEditor(DateEditor);

        DateEditor.getFormat().setLenient(false);

        DateEditor.getTextField().setFont(
            UITheme.BODY_FONT
        );

        DateEditor.getTextField().setForeground(
            UITheme.TEXT
        );

        DateSpinner.setPreferredSize(
            new Dimension(140, UITheme.FIELD_HEIGHT)
        );

        // DATE NAVIGATION BUTTONS
        UIButton PreviousButton = new UIButton(
            "Previous",
            UIButton.Type.NEUTRAL
        );

        UIButton NextButton = new UIButton(
            "Next",
            UIButton.Type.NEUTRAL
        );

        UIButton TodayButton = new UIButton(
            "Today",
            UIButton.Type.SECONDARY
        );

        UIButton ViewButton = new UIButton(
            "View Summary",
            UIButton.Type.PRIMARY
        );

        PreviousButton.addActionListener(
            Event -> changeDate(-1)
        );

        NextButton.addActionListener(
            Event -> changeDate(1)
        );

        TodayButton.addActionListener(Event -> {

            setSelectedDate(LocalDate.now());
            refreshSummary();
        });

        ViewButton.addActionListener(
            Event -> refreshSummary()
        );

        DateEditor.getTextField().addActionListener(
            Event -> refreshSummary()
        );

        // DATE CONTROL PANEL
        JPanel ControlsPanel = new JPanel(
            new FlowLayout(
                FlowLayout.LEFT,
                8,
                0
            )
        );

        ControlsPanel.setOpaque(false);

        ControlsPanel.add(PreviousButton);
        ControlsPanel.add(DateSpinner);
        ControlsPanel.add(NextButton);
        ControlsPanel.add(TodayButton);
        ControlsPanel.add(ViewButton);

        // LAST UPDATED INFORMATION
        LastUpdatedLabel = createLabel(
            "Select a date to view transactions.",
            UITheme.MUTED,
            12,
            Font.PLAIN
        );

        DatePanel.add(
            DateTitlePanel,
            BorderLayout.NORTH
        );

        DatePanel.add(
            ControlsPanel,
            BorderLayout.CENTER
        );

        DatePanel.add(
            LastUpdatedLabel,
            BorderLayout.SOUTH
        );

        return DatePanel;
    }

    // CREATE SUMMARY CARDS
    private JPanel createSummaryCards() {

        JPanel SummaryPanel = new JPanel(
            new GridLayout(2, 2, 12, 12)
        );

        SummaryPanel.setOpaque(false);

        TotalOrdersLabel =
            createValueLabel(UITheme.NAVY);

        TotalOrderValueLabel =
            createValueLabel(UITheme.NAVY);

        TotalCollectedLabel =
            createValueLabel(UITheme.SUCCESS);

        TotalOutstandingLabel =
            createValueLabel(AMBER_COLOR);

        SummaryPanel.add(
            createSummaryCard(
                "Total Orders",
                TotalOrdersLabel,
                "Orders created on the selected date",
                UITheme.PRIMARY
            )
        );

        SummaryPanel.add(
            createSummaryCard(
                "Total Order Value",
                TotalOrderValueLabel,
                "Combined charges of daily orders",
                UITheme.PRIMARY
            )
        );

        SummaryPanel.add(
            createSummaryCard(
                "Actual Collections",
                TotalCollectedLabel,
                "Completed payments on the selected date",
                UITheme.SUCCESS
            )
        );

        SummaryPanel.add(
            createSummaryCard(
                "Outstanding Balance",
                TotalOutstandingLabel,
                "Current balances of daily orders",
                UITheme.WARNING
            )
        );

        return SummaryPanel;
    }

    // CREATE INDIVIDUAL SUMMARY CARD
    private JPanel createSummaryCard(
            String Title,
            JLabel ValueLabel,
            String Description,
            Color AccentColor) {

        JPanel CardPanel = new JPanel(
            new BorderLayout(0, 0)
        );

        CardPanel.setBackground(UITheme.SURFACE);

        CardPanel.setBorder(
            BorderFactory.createLineBorder(
                UITheme.BORDER
            )
        );

        // CARD ACCENT
        JPanel AccentPanel = new JPanel();

        AccentPanel.setBackground(AccentColor);

        AccentPanel.setPreferredSize(
            new Dimension(4, 0)
        );

        // CARD CONTENT
        JPanel CardContent = new JPanel();

        CardContent.setLayout(
            new BoxLayout(
                CardContent,
                BoxLayout.Y_AXIS
            )
        );

        CardContent.setOpaque(false);

        CardContent.setBorder(
            UITheme.createPadding(15)
        );

        JLabel TitleLabel = createLabel(
            Title,
            UITheme.MUTED,
            13,
            Font.BOLD
        );

        JLabel DescriptionLabel = createLabel(
            Description,
            UITheme.MUTED,
            11,
            Font.PLAIN
        );

        CardContent.add(TitleLabel);

        CardContent.add(
            Box.createVerticalStrut(8)
        );

        CardContent.add(ValueLabel);

        CardContent.add(
            Box.createVerticalStrut(8)
        );

        CardContent.add(DescriptionLabel);

        CardPanel.add(
            AccentPanel,
            BorderLayout.WEST
        );

        CardPanel.add(
            CardContent,
            BorderLayout.CENTER
        );

        return CardPanel;
    }

    // CREATE STATUS BREAKDOWN SECTION
    private JPanel createStatusBreakdownPanel() {

        JPanel BreakdownPanel = new JPanel(
            new GridLayout(1, 2, 12, 0)
        );

        BreakdownPanel.setOpaque(false);

        BreakdownPanel.add(
            createOrderStatusPanel()
        );

        BreakdownPanel.add(
            createPaymentStatusPanel()
        );

        return BreakdownPanel;
    }

    // CREATE ORDER STATUS PANEL
    private JPanel createOrderStatusPanel() {

        JPanel StatusPanel = new JPanel();

        StatusPanel.setLayout(
            new BoxLayout(
                StatusPanel,
                BoxLayout.Y_AXIS
            )
        );

        StatusPanel.setBackground(UITheme.SURFACE);

        StatusPanel.setBorder(
            createCardBorder(15)
        );

        StatusPanel.add(
            createSectionTitle(
                "Order Status Breakdown"
            )
        );

        StatusPanel.add(
            Box.createVerticalStrut(5)
        );

        StatusPanel.add(
            createLabel(
                "Current status of daily orders",
                UITheme.MUTED,
                12,
                Font.PLAIN
            )
        );

        StatusPanel.add(
            Box.createVerticalStrut(15)
        );

        // INITIALIZE STATUS LABELS
        ReceivedLabel =
            createStatusCountLabel(UITheme.PRIMARY);

        WashingLabel =
            createStatusCountLabel(WASHING_COLOR);

        ReadyForPickupLabel =
            createStatusCountLabel(AMBER_COLOR);

        ReleasedLabel =
            createStatusCountLabel(UITheme.SUCCESS);

        OtherOrdersLabel =
            createStatusCountLabel(UITheme.MUTED);

        // INITIALIZE PROGRESS BARS
        ReceivedBar =
            createProgressBar(UITheme.PRIMARY);

        WashingBar =
            createProgressBar(WASHING_COLOR);

        ReadyForPickupBar =
            createProgressBar(UITheme.WARNING);

        ReleasedBar =
            createProgressBar(UITheme.SUCCESS);

        OtherOrdersBar =
            createProgressBar(UITheme.MUTED);

        // ADD STATUS ROWS
        StatusPanel.add(
            createStatusRow(
                "Received",
                ReceivedLabel,
                ReceivedBar
            )
        );

        StatusPanel.add(
            createStatusRow(
                "Washing",
                WashingLabel,
                WashingBar
            )
        );

        StatusPanel.add(
            createStatusRow(
                "Ready for Pickup",
                ReadyForPickupLabel,
                ReadyForPickupBar
            )
        );

        StatusPanel.add(
            createStatusRow(
                "Released",
                ReleasedLabel,
                ReleasedBar
            )
        );

        StatusPanel.add(
            createStatusRow(
                "Other",
                OtherOrdersLabel,
                OtherOrdersBar
            )
        );

        return StatusPanel;
    }

    // CREATE INDIVIDUAL ORDER STATUS ROW
    private JPanel createStatusRow(
            String StatusName,
            JLabel CountLabel,
            JProgressBar StatusBar) {

        JPanel RowPanel = new JPanel(
            new BorderLayout(0, 5)
        );

        RowPanel.setOpaque(false);

        RowPanel.setBorder(
            BorderFactory.createEmptyBorder(
                0, 0, 10, 0
            )
        );

        JPanel LabelPanel = new JPanel(
            new BorderLayout()
        );

        LabelPanel.setOpaque(false);

        LabelPanel.add(
            createLabel(
                StatusName,
                UITheme.TEXT,
                12,
                Font.PLAIN
            ),
            BorderLayout.WEST
        );

        LabelPanel.add(
            CountLabel,
            BorderLayout.EAST
        );

        RowPanel.add(
            LabelPanel,
            BorderLayout.NORTH
        );

        RowPanel.add(
            StatusBar,
            BorderLayout.CENTER
        );

        RowPanel.setMaximumSize(
            new Dimension(
                Integer.MAX_VALUE,
                RowPanel.getPreferredSize().height
            )
        );

        return RowPanel;
    }

    // CREATE PAYMENT STATUS PANEL
    private JPanel createPaymentStatusPanel() {

        JPanel PaymentStatusPanel = new JPanel(
            new BorderLayout(0, 15)
        );

        PaymentStatusPanel.setBackground(
            UITheme.SURFACE
        );

        PaymentStatusPanel.setBorder(
            createCardBorder(15)
        );

        JPanel TitlePanel = new JPanel();

        TitlePanel.setLayout(
            new BoxLayout(
                TitlePanel,
                BoxLayout.Y_AXIS
            )
        );

        TitlePanel.setOpaque(false);

        TitlePanel.add(
            createSectionTitle(
                "Payment Status Breakdown"
            )
        );

        TitlePanel.add(
            Box.createVerticalStrut(5)
        );

        TitlePanel.add(
            createLabel(
                "Current payment status of daily orders",
                UITheme.MUTED,
                12,
                Font.PLAIN
            )
        );

        // INITIALIZE PAYMENT STATUS LABELS
        PaidLabel =
            createValueLabel(UITheme.SUCCESS);

        PartiallyPaidLabel =
            createValueLabel(AMBER_COLOR);

        UnpaidLabel =
            createValueLabel(UITheme.ERROR);

        // CREATE PAYMENT STATUS CARDS
        JPanel StatusCards = new JPanel(
            new GridLayout(3, 1, 0, 8)
        );

        StatusCards.setOpaque(false);

        StatusCards.add(
            createPaymentStatusCard(
                "Paid",
                "Fully settled orders",
                PaidLabel,
                UITheme.SUCCESS
            )
        );

        StatusCards.add(
            createPaymentStatusCard(
                "Partially Paid",
                "Orders with remaining balances",
                PartiallyPaidLabel,
                UITheme.WARNING
            )
        );

        StatusCards.add(
            createPaymentStatusCard(
                "Unpaid",
                "Orders without completed payments",
                UnpaidLabel,
                UITheme.ERROR
            )
        );

        PaymentStatusPanel.add(
            TitlePanel,
            BorderLayout.NORTH
        );

        PaymentStatusPanel.add(
            StatusCards,
            BorderLayout.CENTER
        );

        return PaymentStatusPanel;
    }

    // CREATE PAYMENT STATUS CARD
    private JPanel createPaymentStatusCard(
            String Status,
            String Description,
            JLabel CountLabel,
            Color AccentColor) {

        JPanel StatusCard = new JPanel(
            new BorderLayout(10, 0)
        );

        StatusCard.setBackground(
            UITheme.BACKGROUND
        );

        StatusCard.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(
                    0, 3, 0, 0, AccentColor
                ),
                UITheme.createPadding(10)
            )
        );

        JPanel TextPanel = new JPanel();

        TextPanel.setLayout(
            new BoxLayout(
                TextPanel,
                BoxLayout.Y_AXIS
            )
        );

        TextPanel.setOpaque(false);

        TextPanel.add(
            createLabel(
                Status,
                UITheme.TEXT,
                13,
                Font.BOLD
            )
        );

        TextPanel.add(
            Box.createVerticalStrut(4)
        );

        TextPanel.add(
            createLabel(
                Description,
                UITheme.MUTED,
                11,
                Font.PLAIN
            )
        );

        CountLabel.setHorizontalAlignment(
            SwingConstants.RIGHT
        );

        StatusCard.add(
            TextPanel,
            BorderLayout.CENTER
        );

        StatusCard.add(
            CountLabel,
            BorderLayout.EAST
        );

        return StatusCard;
    }

    // CREATE DAILY ORDER RECORDS PANEL
    private JPanel createOrderRecordsPanel() {

        JPanel RecordsPanel = new JPanel(
            new BorderLayout(0, 12)
        );

        RecordsPanel.setBackground(UITheme.SURFACE);

        RecordsPanel.setBorder(
            createCardBorder(15)
        );

        // CREATE TABLE HEADER
        JPanel HeaderPanel = new JPanel(
            new BorderLayout(10, 0)
        );

        HeaderPanel.setOpaque(false);

        HeaderPanel.add(
            createSectionTitle(
                "Daily Order Records"
            ),
            BorderLayout.WEST
        );

        OrderCountLabel = createLabel(
            "0 orders",
            UITheme.MUTED,
            12,
            Font.PLAIN
        );

        HeaderPanel.add(
            OrderCountLabel,
            BorderLayout.EAST
        );

        // CREATE ORDER TABLE
        String[] Columns = {
            "Order ID",
            "Customer",
            "Order Status",
            "Total",
            "Paid",
            "Balance",
            "Payment Status"
        };

        OrderTable = new UITable(Columns);

        OrderTable.setPreferredSize(
            new Dimension(0, 235)
        );

        RecordsPanel.add(
            HeaderPanel,
            BorderLayout.NORTH
        );

        RecordsPanel.add(
            OrderTable,
            BorderLayout.CENTER
        );

        return RecordsPanel;
    }

    // CREATE DAILY PAYMENT RECORDS PANEL
    private JPanel createPaymentRecordsPanel() {

        JPanel RecordsPanel = new JPanel(
            new BorderLayout(0, 12)
        );

        RecordsPanel.setBackground(UITheme.SURFACE);

        RecordsPanel.setBorder(
            createCardBorder(15)
        );

        // CREATE TABLE HEADER
        JPanel HeaderPanel = new JPanel(
            new BorderLayout(10, 0)
        );

        HeaderPanel.setOpaque(false);

        HeaderPanel.add(
            createSectionTitle(
                "Daily Payment Collections"
            ),
            BorderLayout.WEST
        );

        PaymentCountLabel = createLabel(
            "0 payment transactions",
            UITheme.MUTED,
            12,
            Font.PLAIN
        );

        HeaderPanel.add(
            PaymentCountLabel,
            BorderLayout.EAST
        );

        // CREATE PAYMENT TABLE
        String[] Columns = {
            "Payment ID",
            "Order ID",
            "Customer",
            "Payment Date",
            "Method",
            "Amount",
            "Status"
        };

        PaymentTable = new UITable(Columns);

        PaymentTable.setPreferredSize(
            new Dimension(0, 235)
        );

        // CREATE COLLECTION TOTAL FOOTER
        JPanel TotalPanel = new JPanel(
            new BorderLayout()
        );

        TotalPanel.setBackground(
            UITheme.BACKGROUND
        );

        TotalPanel.setBorder(
            UITheme.createPadding(12)
        );

        JLabel TotalTitle = createLabel(
            "Total Actual Collections",
            UITheme.TEXT,
            13,
            Font.BOLD
        );

        PaymentTotalLabel = createLabel(
            formatMoney(0.00),
            UITheme.SUCCESS,
            18,
            Font.BOLD
        );

        PaymentTotalLabel.setHorizontalAlignment(
            SwingConstants.RIGHT
        );

        TotalPanel.add(
            TotalTitle,
            BorderLayout.WEST
        );

        TotalPanel.add(
            PaymentTotalLabel,
            BorderLayout.EAST
        );

        RecordsPanel.add(
            HeaderPanel,
            BorderLayout.NORTH
        );

        RecordsPanel.add(
            PaymentTable,
            BorderLayout.CENTER
        );

        RecordsPanel.add(
            TotalPanel,
            BorderLayout.SOUTH
        );

        return RecordsPanel;
    }

    // CREATE REPORT INFORMATION PANEL
    private JPanel createInformationPanel() {

        JPanel InformationPanel = new JPanel(
            new BorderLayout(0, 8)
        );

        InformationPanel.setBackground(
            UITheme.TABLE_HEADER
        );

        InformationPanel.setBorder(
            createCardBorder(15)
        );

        JLabel TitleLabel = createLabel(
            "Understanding This Summary",
            UITheme.NAVY,
            13,
            Font.BOLD
        );

        JTextArea InformationText = new JTextArea(
            "Order totals are based on the date each "
            + "laundry order was created.\n\n"
            + "Actual collections include completed "
            + "payments recorded on the selected date, "
            + "including payments for previous orders.\n\n"
            + "Order statuses, payment statuses, and "
            + "outstanding balances reflect the current "
            + "condition of orders created on that date."
        );

        InformationText.setFont(UITheme.BODY_FONT);
        InformationText.setForeground(UITheme.TEXT);
        InformationText.setOpaque(false);
        InformationText.setEditable(false);
        InformationText.setFocusable(false);
        InformationText.setLineWrap(true);
        InformationText.setWrapStyleWord(true);
        InformationText.setRows(7);

        InformationPanel.add(
            TitleLabel,
            BorderLayout.NORTH
        );

        InformationPanel.add(
            InformationText,
            BorderLayout.CENTER
        );

        return InformationPanel;
    }

    // REFRESH DAILY TRANSACTION SUMMARY
    public void refreshSummary() {

        try {

            // VALIDATE AND RETRIEVE SELECTED DATE
            LocalDate SelectedDate =
                getSelectedDate();

            // GENERATE SUMMARY
            DailySummary CurrentSummary =
                SummaryController.generateSummary(
                    SelectedDate
                );

            // UPDATE SUMMARY DATE
            SummaryDateLabel.setText(
                CurrentSummary.getSummaryDate()
                    .format(DATE_FORMAT)
            );

            // UPDATE INTERFACE COMPONENTS
            updateSummaryCards(CurrentSummary);

            updateOrderStatuses(CurrentSummary);

            updatePaymentStatuses(CurrentSummary);

            populateOrderTable(CurrentSummary);

            populatePaymentTable(CurrentSummary);

            // UPDATE REFRESH INFORMATION
            String CurrentTime =
                java.time.LocalTime.now().format(
                    DateTimeFormatter.ofPattern(
                        "hh:mm a",
                        Locale.US
                    )
                );

            if (CurrentSummary.isEmpty()) {

                LastUpdatedLabel.setText(
                    "No transactions found for this date."
                    + " | Updated: " + CurrentTime
                );

            } else {

                LastUpdatedLabel.setText(
                    "Summary successfully updated at "
                    + CurrentTime
                );
            }

            revalidate();
            repaint();

        } catch (ParseException Exception) {

            UIDialog.showWarning(
                this,
                "Please enter a valid date using "
                + "the YYYY-MM-DD format."
            );

        } catch (Exception Exception) {

            UIDialog.showError(
                this,
                "Unable to generate daily summary.\n"
                + Exception.getMessage()
            );
        }
    }

    // UPDATE FINANCIAL SUMMARY CARDS
    private void updateSummaryCards(
            DailySummary CurrentSummary) {

        TotalOrdersLabel.setText(
            String.valueOf(
                CurrentSummary.getTotalOrders()
            )
        );

        TotalOrderValueLabel.setText(
            formatMoney(
                CurrentSummary.getTotalOrderValue()
            )
        );

        TotalCollectedLabel.setText(
            formatMoney(
                CurrentSummary.getTotalCollected()
            )
        );

        TotalOutstandingLabel.setText(
            formatMoney(
                CurrentSummary.getTotalOutstanding()
            )
        );
    }

    // UPDATE ORDER STATUS BREAKDOWN
    private void updateOrderStatuses(
            DailySummary CurrentSummary) {

        int TotalOrders =
            CurrentSummary.getTotalOrders();

        updateStatusRow(
            ReceivedLabel,
            ReceivedBar,
            CurrentSummary.getReceivedOrders(),
            TotalOrders
        );

        updateStatusRow(
            WashingLabel,
            WashingBar,
            CurrentSummary.getWashingOrders(),
            TotalOrders
        );

        updateStatusRow(
            ReadyForPickupLabel,
            ReadyForPickupBar,
            CurrentSummary.getReadyForPickupOrders(),
            TotalOrders
        );

        updateStatusRow(
            ReleasedLabel,
            ReleasedBar,
            CurrentSummary.getReleasedOrders(),
            TotalOrders
        );

        updateStatusRow(
            OtherOrdersLabel,
            OtherOrdersBar,
            CurrentSummary.getOtherOrders(),
            TotalOrders
        );
    }

    // UPDATE INDIVIDUAL STATUS ROW
    private void updateStatusRow(
            JLabel CountLabel,
            JProgressBar StatusBar,
            int Count,
            int TotalOrders) {

        CountLabel.setText(
            String.valueOf(Count)
        );

        StatusBar.setMaximum(
            Math.max(TotalOrders, 1)
        );

        StatusBar.setValue(Count);

        double Percentage = 0.00;

        if (TotalOrders > 0) {

            Percentage =
                (Count * 100.00) / TotalOrders;
        }

        StatusBar.setToolTipText(
            String.format(
                Locale.US,
                "%d of %d orders (%.1f%%)",
                Count,
                TotalOrders,
                Percentage
            )
        );
    }

    // UPDATE PAYMENT STATUS BREAKDOWN
    private void updatePaymentStatuses(
            DailySummary CurrentSummary) {

        PaidLabel.setText(
            String.valueOf(
                CurrentSummary.getPaidOrders()
            )
        );

        PartiallyPaidLabel.setText(
            String.valueOf(
                CurrentSummary.getPartiallyPaidOrders()
            )
        );

        UnpaidLabel.setText(
            String.valueOf(
                CurrentSummary.getUnpaidOrders()
            )
        );
    }

    // POPULATE DAILY ORDER TABLE
    private void populateOrderTable(
            DailySummary CurrentSummary) {

        OrderTable.clearRows();

        for (LaundryOrder OrderRecord :
                CurrentSummary.getDailyOrders()) {

            int OrderId =
                OrderRecord.getOrderId();

            double TotalPaid =
                SummaryController.getTotalPaid(
                    OrderId
                );

            double Balance =
                SummaryController.getOutstandingBalance(
                    OrderId
                );

            String PaymentStatus =
                SummaryController.getPaymentStatus(
                    OrderId
                );

            OrderTable.addRow(
                new Object[] {
                    OrderId,
                    OrderRecord.getCustomer().getName(),
                    OrderRecord.getStatus(),
                    formatMoney(
                        OrderRecord.getTotalAmount()
                    ),
                    formatMoney(TotalPaid),
                    formatMoney(Balance),
                    PaymentStatus
                }
            );
        }

        int TotalOrders =
            CurrentSummary.getTotalOrders();

        OrderCountLabel.setText(
            TotalOrders
            + (TotalOrders == 1
                ? " order"
                : " orders")
        );
    }

    // POPULATE DAILY PAYMENT TABLE
    private void populatePaymentTable(
            DailySummary CurrentSummary) {

        PaymentTable.clearRows();

        for (Payment PaymentRecord :
                CurrentSummary.getDailyPayments()) {

            int OrderId =
                PaymentRecord.getOrderId();

            // RETRIEVE ASSOCIATED ORDER
            LaundryOrder AssociatedOrder =
                SummaryController.findOrderById(
                    OrderId
                );

            String CustomerName =
                "Unavailable";

            if (AssociatedOrder != null &&
                AssociatedOrder.getCustomer() != null) {

                CustomerName =
                    AssociatedOrder
                        .getCustomer()
                        .getName();
            }

            PaymentTable.addRow(
                new Object[] {
                    PaymentRecord.getPaymentId(),
                    OrderId,
                    CustomerName,
                    PaymentRecord.getPaymentDate()
                        .format(PAYMENT_DATE_FORMAT),
                    PaymentRecord.getPaymentMethod(),
                    formatMoney(
                        PaymentRecord.getAmount()
                    ),
                    PaymentRecord.getPaymentStatus()
                }
            );
        }

        int TotalPayments =
            CurrentSummary.getTotalPaymentTransactions();

        PaymentCountLabel.setText(
            TotalPayments
            + (TotalPayments == 1
                ? " payment transaction"
                : " payment transactions")
        );

        PaymentTotalLabel.setText(
            formatMoney(
                CurrentSummary.getTotalCollected()
            )
        );
    }

    // RETRIEVE SELECTED TRANSACTION DATE
    private LocalDate getSelectedDate()
            throws ParseException {

        DateSpinner.commitEdit();

        Date SelectedValue =
            (Date) DateSpinner.getValue();

        return SelectedValue.toInstant()
            .atZone(ZoneId.systemDefault())
            .toLocalDate();
    }

    // SET SELECTED TRANSACTION DATE
    private void setSelectedDate(
            LocalDate SelectedDate) {

        Date SelectedValue = Date.from(
            SelectedDate
                .atStartOfDay(
                    ZoneId.systemDefault()
                )
                .toInstant()
        );

        DateSpinner.setValue(SelectedValue);
    }

    // NAVIGATE BETWEEN TRANSACTION DATES
    private void changeDate(int Days) {

        try {

            LocalDate SelectedDate =
                getSelectedDate();

            setSelectedDate(
                SelectedDate.plusDays(Days)
            );

            refreshSummary();

        } catch (ParseException Exception) {

            UIDialog.showWarning(
                this,
                "Please enter a valid transaction date."
            );
        }
    }

    // CREATE SECTION TITLE
    private JLabel createSectionTitle(
            String Title) {

        return createLabel(
            Title,
            UITheme.NAVY,
            16,
            Font.BOLD
        );
    }

    // CREATE GENERAL LABEL
    private JLabel createLabel(
            String Text,
            Color TextColor,
            int FontSize,
            int FontStyle) {

        JLabel Label = new JLabel(Text);

        Label.setFont(
            new Font(
                "SansSerif",
                FontStyle,
                FontSize
            )
        );

        Label.setForeground(TextColor);

        Label.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        return Label;
    }

    // CREATE SUMMARY VALUE LABEL
    private JLabel createValueLabel(
            Color TextColor) {

        return createLabel(
            "0",
            TextColor,
            26,
            Font.BOLD
        );
    }

    // CREATE STATUS COUNT LABEL
    private JLabel createStatusCountLabel(
            Color TextColor) {

        return createLabel(
            "0",
            TextColor,
            13,
            Font.BOLD
        );
    }

    // CREATE STATUS PROGRESS BAR
    private JProgressBar createProgressBar(
            Color ProgressColor) {

        JProgressBar ProgressBar =
            new JProgressBar(0, 1);

        ProgressBar.setValue(0);

        ProgressBar.setForeground(
            ProgressColor
        );

        ProgressBar.setBackground(
            UITheme.TABLE_HEADER
        );

        ProgressBar.setBorderPainted(false);
        ProgressBar.setStringPainted(false);
        ProgressBar.setOpaque(true);

        ProgressBar.setPreferredSize(
            new Dimension(0, 8)
        );

        return ProgressBar;
    }

    // CREATE CARD BORDER
    private Border createCardBorder(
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
}