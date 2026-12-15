package view;

import manager.OrderManager;
import manager.SalesRevenueManager;

import model.LaundryOrder;
import model.Payment;
import model.RevenueSummaryRow;
import model.SalesRevenueReport;

import view.components.UITheme;
import view.components.UIButton;
import view.components.UITable;
import view.components.UIDialog;

import javax.swing.*;

import java.awt.*;
import java.awt.event.HierarchyEvent;

import java.text.ParseException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SalesRevenuePanel extends JPanel {

    // CONTROLLER
    private final SalesRevenueManager RevenueController;

    // DATE COMPONENTS
    private JSpinner StartDateSpinner;
    private JSpinner EndDateSpinner;

    private JLabel ReportPeriodLabel;
    private JLabel LastUpdatedLabel;

    // FINANCIAL SUMMARY COMPONENTS
    private JLabel TotalSalesLabel;
    private JLabel ActualRevenueLabel;
    private JLabel TotalOrdersLabel;
    private JLabel OutstandingBalanceLabel;

    private JLabel AverageOrderLabel;
    private JLabel AveragePaymentLabel;
    private JLabel PaymentTransactionsLabel;

    // PAYMENT STATUS COMPONENTS
    private JLabel PaidOrdersLabel;
    private JLabel PartiallyPaidOrdersLabel;
    private JLabel UnpaidOrdersLabel;

    private JProgressBar PaidProgress;
    private JProgressBar PartiallyPaidProgress;
    private JProgressBar UnpaidProgress;

    // TRANSACTION TABLES
    private UITable SummaryTable;
    private UITable OrdersTable;
    private UITable PaymentsTable;

    // CHART COMPONENT
    private RevenueChartPanel RevenueChart;

    // REPORT INFORMATION
    private JLabel ReportInformationLabel;

    // DATE FORMATS
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("MMM dd, yyyy");

    private static final DateTimeFormatter PAYMENT_DATE_FORMAT =
            DateTimeFormatter.ofPattern("MMM dd, yyyy - hh:mm a");

    // CONSTRUCTOR
    public SalesRevenuePanel(OrderManager OrderController) {

        if (OrderController == null) {
            throw new IllegalArgumentException(
                    "Order manager cannot be null.");
        }

        this.RevenueController =
                new SalesRevenueManager(OrderController);

        setLayout(new BorderLayout(0, 15));
        setBackground(UITheme.BACKGROUND);
        setBorder(UITheme.createPadding(20));

        // INITIALIZE INTERFACE
        add(createHeader(), BorderLayout.NORTH);
        add(createScrollableContent(), BorderLayout.CENTER);

        // SET DEFAULT REPORTING PERIOD
        LocalDate Today = LocalDate.now();

        setDateRange(
                Today.withDayOfMonth(1),
                Today);

        // REFRESH WHEN SCREEN BECOMES VISIBLE
        addHierarchyListener(Event -> {

            if ((Event.getChangeFlags()
                    & HierarchyEvent.SHOWING_CHANGED) != 0
                    && isShowing()) {

                refreshReport();
            }
        });

        refreshReport();
    }

    // CREATE HEADER
    private JPanel createHeader() {

        JPanel HeaderPanel = new JPanel(
                new BorderLayout(15, 0));

        HeaderPanel.setOpaque(false);

        JPanel TitlePanel = new JPanel();
        TitlePanel.setLayout(
                new BoxLayout(TitlePanel, BoxLayout.Y_AXIS));

        TitlePanel.setOpaque(false);

        JLabel TitleLabel =
                new JLabel("Sales & Revenue");

        TitleLabel.setFont(UITheme.TITLE_FONT);
        TitleLabel.setForeground(UITheme.NAVY);

        JLabel SubtitleLabel = new JLabel(
                "Review financial performance and transaction activity.");

        SubtitleLabel.setFont(UITheme.BODY_FONT);
        SubtitleLabel.setForeground(UITheme.MUTED);

        TitlePanel.add(TitleLabel);
        TitlePanel.add(Box.createVerticalStrut(5));
        TitlePanel.add(SubtitleLabel);

        UIButton RefreshButton = new UIButton(
                "Refresh Report",
                UIButton.Type.SECONDARY);

        RefreshButton.addActionListener(
                Event -> refreshReport());

        HeaderPanel.add(
                TitlePanel,
                BorderLayout.CENTER);

        HeaderPanel.add(
                RefreshButton,
                BorderLayout.EAST);

        return HeaderPanel;
    }

    // CREATE SCROLLABLE CONTENT
    private JScrollPane createScrollableContent() {

        JPanel ContentPanel = new JPanel();

        ContentPanel.setLayout(
                new BoxLayout(ContentPanel, BoxLayout.Y_AXIS));

        ContentPanel.setBackground(UITheme.BACKGROUND);

        addContentSection(
                ContentPanel,
                createDateRangeSection());

        addContentSection(
                ContentPanel,
                createFinancialSummary());

        addContentSection(
                ContentPanel,
                createAdditionalIndicators());

        addContentSection(
                ContentPanel,
                createPaymentStatusSection());

        addContentSection(
                ContentPanel,
                createRevenueChartSection());

        addContentSection(
                ContentPanel,
                createFinancialBreakdownSection());

        addContentSection(
                ContentPanel,
                createOrderRecordsSection());

        addContentSection(
                ContentPanel,
                createPaymentRecordsSection());

        addContentSection(
                ContentPanel,
                createInformationSection());

        JScrollPane ScrollPane =
                new JScrollPane(ContentPanel);

        ScrollPane.setBorder(null);

        ScrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        ScrollPane.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        ScrollPane.getVerticalScrollBar()
                .setUnitIncrement(16);

        ScrollPane.getViewport()
                .setBackground(UITheme.BACKGROUND);

        return ScrollPane;
    }

    // ADD CONTENT SECTION
    private void addContentSection(
            JPanel ParentPanel,
            JPanel SectionPanel) {

        SectionPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        SectionPanel.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE,
                        SectionPanel.getPreferredSize().height));

        ParentPanel.add(SectionPanel);
        ParentPanel.add(Box.createVerticalStrut(15));
    }

    // CREATE DATE RANGE SECTION
    private JPanel createDateRangeSection() {

        JPanel SectionPanel = createCard();

        SectionPanel.setLayout(
                new BoxLayout(SectionPanel, BoxLayout.Y_AXIS));

        JLabel SectionTitle =
                createSectionTitle("Reporting Period");

        SectionTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        SectionPanel.add(SectionTitle);
        SectionPanel.add(Box.createVerticalStrut(12));

        // CUSTOM DATE RANGE
        JPanel DateFieldsPanel = new JPanel(
                new GridLayout(1, 2, 12, 0));

        DateFieldsPanel.setOpaque(false);
        DateFieldsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        StartDateSpinner = createDateSpinner();
        EndDateSpinner = createDateSpinner();

        DateFieldsPanel.add(
                createDateField(
                        "Start Date",
                        StartDateSpinner));

        DateFieldsPanel.add(
                createDateField(
                        "End Date",
                        EndDateSpinner));

        SectionPanel.add(DateFieldsPanel);
        SectionPanel.add(Box.createVerticalStrut(12));

        // QUICK DATE FILTERS
        JPanel QuickFiltersPanel = new JPanel(
                new GridLayout(2, 2, 8, 8));

        QuickFiltersPanel.setOpaque(false);
        QuickFiltersPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        UIButton TodayButton = new UIButton(
                "Today",
                UIButton.Type.SECONDARY);

        UIButton WeekButton = new UIButton(
                "This Week",
                UIButton.Type.SECONDARY);

        UIButton MonthButton = new UIButton(
                "This Month",
                UIButton.Type.SECONDARY);

        UIButton YearButton = new UIButton(
                "This Year",
                UIButton.Type.SECONDARY);

        TodayButton.addActionListener(Event -> {

            LocalDate Today = LocalDate.now();

            setDateRange(Today, Today);
            refreshReport();
        });

        WeekButton.addActionListener(Event -> {

            LocalDate Today = LocalDate.now();

            LocalDate StartDate = Today.with(
                    TemporalAdjusters.previousOrSame(
                            DayOfWeek.MONDAY));

            setDateRange(StartDate, Today);
            refreshReport();
        });

        MonthButton.addActionListener(Event -> {

            LocalDate Today = LocalDate.now();

            setDateRange(
                    Today.withDayOfMonth(1),
                    Today);

            refreshReport();
        });

        YearButton.addActionListener(Event -> {

            LocalDate Today = LocalDate.now();

            setDateRange(
                    Today.withDayOfYear(1),
                    Today);

            refreshReport();
        });

        QuickFiltersPanel.add(TodayButton);
        QuickFiltersPanel.add(WeekButton);
        QuickFiltersPanel.add(MonthButton);
        QuickFiltersPanel.add(YearButton);

        SectionPanel.add(QuickFiltersPanel);
        SectionPanel.add(Box.createVerticalStrut(12));

        // GENERATE REPORT BUTTON
        UIButton GenerateButton = new UIButton(
                "Generate Report",
                UIButton.Type.PRIMARY);

        GenerateButton.addActionListener(
                Event -> refreshReport());

        JPanel ActionPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 0, 0));

        ActionPanel.setOpaque(false);
        ActionPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        ActionPanel.add(GenerateButton);

        SectionPanel.add(ActionPanel);
        SectionPanel.add(Box.createVerticalStrut(10));

        // REPORT PERIOD INFORMATION
        ReportPeriodLabel =
                new JLabel("Reporting period: --");

        ReportPeriodLabel.setFont(UITheme.LABEL_FONT);
        ReportPeriodLabel.setForeground(UITheme.TEXT);

        ReportPeriodLabel.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        LastUpdatedLabel =
                new JLabel("Last updated: --");

        LastUpdatedLabel.setFont(UITheme.BODY_FONT);
        LastUpdatedLabel.setForeground(UITheme.MUTED);

        LastUpdatedLabel.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        SectionPanel.add(ReportPeriodLabel);
        SectionPanel.add(Box.createVerticalStrut(4));
        SectionPanel.add(LastUpdatedLabel);

        return SectionPanel;
    }

    // CREATE DATE SPINNER
    private JSpinner createDateSpinner() {

        SpinnerDateModel DateModel =
                new SpinnerDateModel();

        JSpinner DateSpinner =
                new JSpinner(DateModel);

        JSpinner.DateEditor DateEditor =
                new JSpinner.DateEditor(
                        DateSpinner,
                        "yyyy-MM-dd");

        DateEditor.getFormat().setLenient(false);

        DateSpinner.setEditor(DateEditor);
        DateSpinner.setFont(UITheme.BODY_FONT);

        DateSpinner.setPreferredSize(
                new Dimension(160, UITheme.FIELD_HEIGHT));

        DateEditor.getTextField()
                .setFont(UITheme.BODY_FONT);

        DateEditor.getTextField()
                .addActionListener(
                        Event -> refreshReport());

        return DateSpinner;
    }

    // CREATE DATE FIELD
    private JPanel createDateField(
            String Title,
            JSpinner DateSpinner) {

        JPanel FieldPanel = new JPanel(
                new BorderLayout(0, 6));

        FieldPanel.setOpaque(false);

        JLabel FieldLabel = new JLabel(Title);

        FieldLabel.setFont(UITheme.LABEL_FONT);
        FieldLabel.setForeground(UITheme.TEXT);

        FieldPanel.add(
                FieldLabel,
                BorderLayout.NORTH);

        FieldPanel.add(
                DateSpinner,
                BorderLayout.CENTER);

        return FieldPanel;
    }

    // SET SELECTED DATE RANGE
    public void setDateRange(
            LocalDate StartDate,
            LocalDate EndDate) {

        if (StartDate == null || EndDate == null
                || StartDate.isAfter(EndDate)) {

            throw new IllegalArgumentException(
                    "Invalid reporting date range.");
        }

        StartDateSpinner.setValue(
                convertToDate(StartDate));

        EndDateSpinner.setValue(
                convertToDate(EndDate));
    }

    // GET SELECTED DATE
    private LocalDate getSelectedDate(
            JSpinner DateSpinner)
            throws ParseException {

        DateSpinner.commitEdit();

        Date SelectedDate =
                (Date) DateSpinner.getValue();

        return SelectedDate.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
    }

    // CONVERT LOCAL DATE TO DATE
    private Date convertToDate(LocalDate SelectedDate) {

        return Date.from(
                SelectedDate.atStartOfDay(
                        ZoneId.systemDefault())
                        .toInstant());
    }

    // CREATE FINANCIAL SUMMARY
    private JPanel createFinancialSummary() {

        JPanel SummaryPanel = new JPanel(
                new GridLayout(2, 2, 12, 12));

        SummaryPanel.setOpaque(false);

        TotalSalesLabel =
                createValueLabel(UITheme.NAVY);

        ActualRevenueLabel =
                createValueLabel(UITheme.SUCCESS);

        TotalOrdersLabel =
                createValueLabel(UITheme.PRIMARY);

        OutstandingBalanceLabel =
                createValueLabel(UITheme.WARNING);

        SummaryPanel.add(
                createMetricCard(
                        "Total Sales",
                        TotalSalesLabel,
                        "Value of orders created",
                        UITheme.PRIMARY));

        SummaryPanel.add(
                createMetricCard(
                        "Actual Revenue",
                        ActualRevenueLabel,
                        "Completed payments collected",
                        UITheme.SUCCESS));

        SummaryPanel.add(
                createMetricCard(
                        "Total Orders",
                        TotalOrdersLabel,
                        "Orders created within the period",
                        UITheme.NAVY));

        SummaryPanel.add(
                createMetricCard(
                        "Outstanding Balance",
                        OutstandingBalanceLabel,
                        "Current remaining order balances",
                        UITheme.WARNING));

        return SummaryPanel;
    }

    // CREATE FINANCIAL METRIC CARD
    private JPanel createMetricCard(
            String Title,
            JLabel ValueLabel,
            String Description,
            Color AccentColor) {

        JPanel CardPanel = new JPanel(
                new BorderLayout());

        CardPanel.setBackground(UITheme.SURFACE);

        CardPanel.setBorder(
                BorderFactory.createLineBorder(
                        UITheme.BORDER));

        JPanel AccentPanel = new JPanel();

        AccentPanel.setBackground(AccentColor);

        AccentPanel.setPreferredSize(
                new Dimension(5, 100));

        JPanel DetailsPanel = new JPanel();

        DetailsPanel.setLayout(
                new BoxLayout(
                        DetailsPanel,
                        BoxLayout.Y_AXIS));

        DetailsPanel.setBackground(UITheme.SURFACE);

        DetailsPanel.setBorder(
                UITheme.createPadding(15));

        JLabel TitleLabel = new JLabel(Title);

        TitleLabel.setFont(UITheme.LABEL_FONT);
        TitleLabel.setForeground(UITheme.MUTED);

        JLabel DescriptionLabel = new JLabel(
                "<html>" + Description + "</html>");

        DescriptionLabel.setFont(
                new Font("SansSerif", Font.PLAIN, 11));

        DescriptionLabel.setForeground(UITheme.MUTED);

        DetailsPanel.add(TitleLabel);
        DetailsPanel.add(Box.createVerticalStrut(8));
        DetailsPanel.add(ValueLabel);
        DetailsPanel.add(Box.createVerticalStrut(6));
        DetailsPanel.add(DescriptionLabel);

        CardPanel.add(
                AccentPanel,
                BorderLayout.WEST);

        CardPanel.add(
                DetailsPanel,
                BorderLayout.CENTER);

        CardPanel.setPreferredSize(
                new Dimension(250, 115));

        return CardPanel;
    }

    // CREATE METRIC VALUE LABEL
    private JLabel createValueLabel(Color TextColor) {

        JLabel ValueLabel = new JLabel("--");

        ValueLabel.setFont(
                new Font("SansSerif", Font.BOLD, 23));

        ValueLabel.setForeground(TextColor);

        return ValueLabel;
    }

    // CREATE ADDITIONAL FINANCIAL INDICATORS
    private JPanel createAdditionalIndicators() {

        JPanel SectionPanel = createCard();

        SectionPanel.setLayout(
                new BorderLayout(0, 12));

        SectionPanel.add(
                createSectionTitle("Financial Indicators"),
                BorderLayout.NORTH);

        JPanel IndicatorsPanel = new JPanel(
                new GridLayout(1, 3, 10, 0));

        IndicatorsPanel.setOpaque(false);

        AverageOrderLabel =
                createIndicatorValue();

        AveragePaymentLabel =
                createIndicatorValue();

        PaymentTransactionsLabel =
                createIndicatorValue();

        IndicatorsPanel.add(
                createIndicator(
                        "Average Order Value",
                        AverageOrderLabel));

        IndicatorsPanel.add(
                createIndicator(
                        "Average Payment",
                        AveragePaymentLabel));

        IndicatorsPanel.add(
                createIndicator(
                        "Completed Payments",
                        PaymentTransactionsLabel));

        SectionPanel.add(
                IndicatorsPanel,
                BorderLayout.CENTER);

        return SectionPanel;
    }

    // CREATE INDICATOR VALUE
    private JLabel createIndicatorValue() {

        JLabel ValueLabel = new JLabel("--");

        ValueLabel.setFont(
                new Font("SansSerif", Font.BOLD, 18));

        ValueLabel.setForeground(UITheme.NAVY);

        return ValueLabel;
    }

    // CREATE INDICATOR CARD
    private JPanel createIndicator(
            String Title,
            JLabel ValueLabel) {

        JPanel IndicatorPanel = new JPanel();

        IndicatorPanel.setLayout(
                new BoxLayout(
                        IndicatorPanel,
                        BoxLayout.Y_AXIS));

        IndicatorPanel.setBackground(
                UITheme.BACKGROUND);

        IndicatorPanel.setBorder(
                UITheme.createPadding(10));

        JLabel TitleLabel = new JLabel(
                "<html>" + Title + "</html>");

        TitleLabel.setFont(UITheme.BODY_FONT);
        TitleLabel.setForeground(UITheme.MUTED);

        IndicatorPanel.add(TitleLabel);
        IndicatorPanel.add(Box.createVerticalStrut(8));
        IndicatorPanel.add(ValueLabel);

        return IndicatorPanel;
    }

    // CREATE PAYMENT STATUS SECTION
    private JPanel createPaymentStatusSection() {

        JPanel SectionPanel = createCard();

        SectionPanel.setLayout(
                new BoxLayout(
                        SectionPanel,
                        BoxLayout.Y_AXIS));

        JLabel SectionTitle =
                createSectionTitle("Payment Status Breakdown");

        SectionTitle.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        JLabel DescriptionLabel = new JLabel(
                "Current payment statuses of orders created in the period.");

        DescriptionLabel.setFont(UITheme.BODY_FONT);
        DescriptionLabel.setForeground(UITheme.MUTED);

        DescriptionLabel.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        SectionPanel.add(SectionTitle);
        SectionPanel.add(Box.createVerticalStrut(5));
        SectionPanel.add(DescriptionLabel);
        SectionPanel.add(Box.createVerticalStrut(15));

        PaidOrdersLabel = createStatusCountLabel();
        PartiallyPaidOrdersLabel = createStatusCountLabel();
        UnpaidOrdersLabel = createStatusCountLabel();

        PaidProgress =
                createStatusProgress(UITheme.SUCCESS);

        PartiallyPaidProgress =
                createStatusProgress(UITheme.WARNING);

        UnpaidProgress =
                createStatusProgress(UITheme.ERROR);

        SectionPanel.add(
                createStatusRow(
                        "Paid",
                        PaidOrdersLabel,
                        PaidProgress,
                        UITheme.SUCCESS));

        SectionPanel.add(Box.createVerticalStrut(12));

        SectionPanel.add(
                createStatusRow(
                        "Partially Paid",
                        PartiallyPaidOrdersLabel,
                        PartiallyPaidProgress,
                        UITheme.WARNING));

        SectionPanel.add(Box.createVerticalStrut(12));

        SectionPanel.add(
                createStatusRow(
                        "Unpaid",
                        UnpaidOrdersLabel,
                        UnpaidProgress,
                        UITheme.ERROR));

        return SectionPanel;
    }

    // CREATE STATUS COUNT LABEL
    private JLabel createStatusCountLabel() {

        JLabel CountLabel = new JLabel("0 orders");

        CountLabel.setFont(UITheme.LABEL_FONT);
        CountLabel.setForeground(UITheme.TEXT);

        return CountLabel;
    }

    // CREATE STATUS PROGRESS BAR
    private JProgressBar createStatusProgress(
            Color StatusColor) {

        JProgressBar ProgressBar =
                new JProgressBar(0, 100);

        ProgressBar.setForeground(StatusColor);
        ProgressBar.setBackground(UITheme.BACKGROUND);

        ProgressBar.setBorderPainted(false);
        ProgressBar.setStringPainted(false);

        ProgressBar.setPreferredSize(
                new Dimension(200, 9));

        return ProgressBar;
    }

    // CREATE PAYMENT STATUS ROW
    private JPanel createStatusRow(
            String Status,
            JLabel CountLabel,
            JProgressBar ProgressBar,
            Color StatusColor) {

        JPanel StatusPanel = new JPanel(
                new BorderLayout(0, 6));

        StatusPanel.setOpaque(false);

        StatusPanel.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        JPanel LabelPanel = new JPanel(
                new BorderLayout());

        LabelPanel.setOpaque(false);

        JLabel StatusLabel = new JLabel(Status);

        StatusLabel.setFont(UITheme.LABEL_FONT);
        StatusLabel.setForeground(StatusColor);

        LabelPanel.add(
                StatusLabel,
                BorderLayout.WEST);

        LabelPanel.add(
                CountLabel,
                BorderLayout.EAST);

        StatusPanel.add(
                LabelPanel,
                BorderLayout.NORTH);

        StatusPanel.add(
                ProgressBar,
                BorderLayout.CENTER);

        return StatusPanel;
    }

    // CREATE REVENUE CHART SECTION
    private JPanel createRevenueChartSection() {

        JPanel SectionPanel = createCard();

        SectionPanel.setLayout(
                new BorderLayout(0, 12));

        JPanel HeaderPanel = new JPanel(
                new BorderLayout(0, 8));

        HeaderPanel.setOpaque(false);

        HeaderPanel.add(
                createSectionTitle(
                        "Sales and Revenue Trend"),
                BorderLayout.NORTH);

        JPanel LegendPanel = new JPanel(
                new FlowLayout(
                        FlowLayout.LEFT,
                        12,
                        0));

        LegendPanel.setOpaque(false);

        LegendPanel.add(
                createLegend(
                        "Total Sales",
                        UITheme.PRIMARY));

        LegendPanel.add(
                createLegend(
                        "Actual Revenue",
                        UITheme.SUCCESS));

        HeaderPanel.add(
                LegendPanel,
                BorderLayout.SOUTH);

        RevenueChart = new RevenueChartPanel();

        SectionPanel.add(
                HeaderPanel,
                BorderLayout.NORTH);

        SectionPanel.add(
                RevenueChart,
                BorderLayout.CENTER);

        return SectionPanel;
    }

    // CREATE CHART LEGEND
    private JPanel createLegend(
            String Title,
            Color LegendColor) {

        JPanel LegendPanel = new JPanel(
                new FlowLayout(
                        FlowLayout.LEFT,
                        6,
                        0));

        LegendPanel.setOpaque(false);

        JPanel ColorPanel = new JPanel();

        ColorPanel.setBackground(LegendColor);

        ColorPanel.setPreferredSize(
                new Dimension(12, 12));

        JLabel LegendLabel = new JLabel(Title);

        LegendLabel.setFont(UITheme.BODY_FONT);
        LegendLabel.setForeground(UITheme.TEXT);

        LegendPanel.add(ColorPanel);
        LegendPanel.add(LegendLabel);

        return LegendPanel;
    }

    // CREATE FINANCIAL BREAKDOWN SECTION
    private JPanel createFinancialBreakdownSection() {

        SummaryTable = new UITable(
                new String[] {
                        "Date",
                        "Orders",
                        "Total Sales",
                        "Actual Revenue",
                        "Balance",
                        "Payments"
                });

        return createTableSection(
                "Daily Financial Breakdown",
                "Financial activity for each reporting date.",
                SummaryTable,
                280);
    }

    // CREATE ORDER RECORDS SECTION
    private JPanel createOrderRecordsSection() {

        OrdersTable = new UITable(
                new String[] {
                        "Order ID",
                        "Customer",
                        "Order Date",
                        "Total",
                        "Paid",
                        "Balance",
                        "Payment Status"
                });

        return createTableSection(
                "Order Records",
                "Orders created within the selected period.",
                OrdersTable,
                280);
    }

    // CREATE PAYMENT RECORDS SECTION
    private JPanel createPaymentRecordsSection() {

        PaymentsTable = new UITable(
                new String[] {
                        "Payment ID",
                        "Order ID",
                        "Customer",
                        "Payment Date",
                        "Method",
                        "Amount",
                        "Status"
                });

        return createTableSection(
                "Completed Payment Records",
                "Actual payments collected within the selected period.",
                PaymentsTable,
                280);
    }

    // CREATE REUSABLE TABLE SECTION
    private JPanel createTableSection(
            String Title,
            String Description,
            UITable TransactionTable,
            int TableHeight) {

        JPanel SectionPanel = createCard();

        SectionPanel.setLayout(
                new BorderLayout(0, 12));

        JPanel HeaderPanel = new JPanel();

        HeaderPanel.setLayout(
                new BoxLayout(
                        HeaderPanel,
                        BoxLayout.Y_AXIS));

        HeaderPanel.setOpaque(false);

        JLabel DescriptionLabel =
                new JLabel(Description);

        DescriptionLabel.setFont(UITheme.BODY_FONT);
        DescriptionLabel.setForeground(UITheme.MUTED);

        HeaderPanel.add(createSectionTitle(Title));
        HeaderPanel.add(Box.createVerticalStrut(5));
        HeaderPanel.add(DescriptionLabel);

        TransactionTable.setPreferredSize(
                new Dimension(500, TableHeight));

        // ALLOW HORIZONTAL SCROLLING FOR WIDE TABLES
        TransactionTable.getTable().setAutoResizeMode(
                JTable.AUTO_RESIZE_OFF);

        for (int Column = 0;
                Column < TransactionTable.getTable()
                        .getColumnCount();
                Column++) {

            String ColumnName =
                    TransactionTable.getTable()
                            .getColumnName(Column);

            int ColumnWidth = 115;

            if ("Customer".equals(ColumnName)) {
                ColumnWidth = 160;

            } else if ("Payment Date".equals(ColumnName)) {
                ColumnWidth = 190;

            } else if ("Payment Status".equals(ColumnName)) {
                ColumnWidth = 135;

            } else if ("Date".equals(ColumnName)
                    || "Order Date".equals(ColumnName)) {
                ColumnWidth = 130;

            } else if ("Orders".equals(ColumnName)
                    || "Payments".equals(ColumnName)) {
                ColumnWidth = 85;
            }

            TransactionTable.getTable()
                    .getColumnModel()
                    .getColumn(Column)
                    .setPreferredWidth(ColumnWidth);
        }

        SectionPanel.add(
                HeaderPanel,
                BorderLayout.NORTH);

        SectionPanel.add(
                TransactionTable,
                BorderLayout.CENTER);

        return SectionPanel;
    }

    // CREATE REPORT INFORMATION SECTION
    private JPanel createInformationSection() {

        JPanel InformationPanel = new JPanel(
                new BorderLayout(0, 8));

        InformationPanel.setBackground(
                UITheme.TABLE_HEADER);

        InformationPanel.setBorder(
                UITheme.createPadding(15));

        JLabel InformationTitle =
                createSectionTitle("Understanding This Report");

        JLabel ExplanationLabel = new JLabel(
                "<html>"
                + "<b>Total Sales:</b> Order charges based on creation dates."
                + "<br><br>"
                + "<b>Actual Revenue:</b> Completed payments based on payment dates."
                + "<br><br>"
                + "<b>Outstanding Balance:</b> Current remaining balances of "
                + "orders created within the selected period."
                + "<br><br>"
                + "Revenue may exceed sales when payments are collected "
                + "for orders created before the selected period."
                + "</html>");

        ExplanationLabel.setFont(UITheme.BODY_FONT);
        ExplanationLabel.setForeground(UITheme.TEXT);

        ReportInformationLabel = new JLabel(
                "Select a reporting period to view transactions.");

        ReportInformationLabel.setFont(UITheme.LABEL_FONT);
        ReportInformationLabel.setForeground(UITheme.PRIMARY);

        InformationPanel.add(
                InformationTitle,
                BorderLayout.NORTH);

        InformationPanel.add(
                ExplanationLabel,
                BorderLayout.CENTER);

        InformationPanel.add(
                ReportInformationLabel,
                BorderLayout.SOUTH);

        return InformationPanel;
    }

    // CREATE REUSABLE WHITE CARD
    private JPanel createCard() {

        JPanel CardPanel = new JPanel();

        CardPanel.setBackground(UITheme.SURFACE);

        CardPanel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                UITheme.BORDER),
                        UITheme.createPadding(15)));

        return CardPanel;
    }

    // CREATE SECTION TITLE
    private JLabel createSectionTitle(String Title) {

        JLabel SectionTitle = new JLabel(Title);

        SectionTitle.setFont(
                new Font("SansSerif", Font.BOLD, 16));

        SectionTitle.setForeground(UITheme.NAVY);

        return SectionTitle;
    }

    // REFRESH SALES AND REVENUE REPORT
    public void refreshReport() {

        try {

            // RETRIEVE SELECTED DATES
            LocalDate StartDate =
                    getSelectedDate(StartDateSpinner);

            LocalDate EndDate =
                    getSelectedDate(EndDateSpinner);

            // VALIDATE DATE RANGE
            if (StartDate.isAfter(EndDate)) {

                UIDialog.showWarning(
                        this,
                        "Start date cannot be after end date.");

                return;
            }

            // PREVENT EXCESSIVELY LARGE REPORTS
            if (EndDate.isAfter(StartDate.plusYears(5))) {

                UIDialog.showWarning(
                        this,
                        "Please select a reporting period "
                                + "of five years or less.");

                return;
            }

            // GENERATE REPORT
            SalesRevenueReport Report =
                    RevenueController.generateReport(
                            StartDate,
                            EndDate);

            // UPDATE REPORT COMPONENTS
            updateFinancialSummary(Report);
            updatePaymentStatuses(Report);
            updateSummaryTable(Report);
            updateOrdersTable(Report);
            updatePaymentsTable(Report);

            RevenueChart.setSummaryRows(
                    Report.getSummaryRows());

            // UPDATE REPORT PERIOD
            ReportPeriodLabel.setText(
                    "Reporting period: "
                            + StartDate.format(DATE_FORMAT)
                            + " to "
                            + EndDate.format(DATE_FORMAT));

            LastUpdatedLabel.setText(
                    "Last updated: "
                            + java.time.LocalDateTime.now()
                                    .format(PAYMENT_DATE_FORMAT));

            // UPDATE REPORT INFORMATION
            if (Report.isEmpty()) {

                ReportInformationLabel.setText(
                        "No transactions found for this period.");

            } else {

                ReportInformationLabel.setText(
                        Report.getTotalOrders()
                                + " order(s) and "
                                + Report.getPaymentTransactions()
                                + " completed payment(s) found.");
            }

            revalidate();
            repaint();

        } catch (ParseException Exception) {

            UIDialog.showWarning(
                    this,
                    "Please enter valid dates using yyyy-MM-dd.");

        } catch (IllegalArgumentException Exception) {

            UIDialog.showWarning(
                    this,
                    Exception.getMessage());

        } catch (Exception Exception) {

            UIDialog.showError(
                    this,
                    "Unable to generate the report: "
                            + Exception.getMessage());
        }
    }

    // UPDATE FINANCIAL SUMMARY
    private void updateFinancialSummary(
            SalesRevenueReport Report) {

        TotalSalesLabel.setText(
                formatMoney(Report.getTotalSales()));

        ActualRevenueLabel.setText(
                formatMoney(Report.getActualRevenue()));

        TotalOrdersLabel.setText(
                String.valueOf(Report.getTotalOrders()));

        OutstandingBalanceLabel.setText(
                formatMoney(
                        Report.getOutstandingBalance()));

        AverageOrderLabel.setText(
                formatMoney(
                        Report.getAverageOrderValue()));

        AveragePaymentLabel.setText(
                formatMoney(
                        Report.getAveragePaymentAmount()));

        PaymentTransactionsLabel.setText(
                String.valueOf(
                        Report.getPaymentTransactions()));
    }

    // UPDATE PAYMENT STATUS BREAKDOWN
    private void updatePaymentStatuses(
            SalesRevenueReport Report) {

        int TotalOrders = Report.getTotalOrders();

        updateStatus(
                PaidOrdersLabel,
                PaidProgress,
                Report.getPaidOrders(),
                TotalOrders);

        updateStatus(
                PartiallyPaidOrdersLabel,
                PartiallyPaidProgress,
                Report.getPartiallyPaidOrders(),
                TotalOrders);

        updateStatus(
                UnpaidOrdersLabel,
                UnpaidProgress,
                Report.getUnpaidOrders(),
                TotalOrders);
    }

    // UPDATE INDIVIDUAL PAYMENT STATUS
    private void updateStatus(
            JLabel CountLabel,
            JProgressBar ProgressBar,
            int StatusCount,
            int TotalOrders) {

        int Percentage = 0;

        if (TotalOrders > 0) {

            Percentage = (int) Math.round(
                    StatusCount * 100.00 / TotalOrders);
        }

        CountLabel.setText(
                StatusCount
                        + " order(s) - "
                        + Percentage
                        + "%");

        ProgressBar.setValue(Percentage);
    }

    // UPDATE DAILY FINANCIAL BREAKDOWN
    private void updateSummaryTable(
            SalesRevenueReport Report) {

        SummaryTable.clearRows();

        for (RevenueSummaryRow Row :
                Report.getSummaryRows()) {

            SummaryTable.addRow(
                    new Object[] {
                            Row.getReportDate()
                                    .format(DATE_FORMAT),

                            Row.getTotalOrders(),

                            formatMoney(
                                    Row.getTotalSales()),

                            formatMoney(
                                    Row.getActualRevenue()),

                            formatMoney(
                                    Row.getOutstandingBalance()),

                            Row.getPaymentTransactions()
                    });
        }
    }

    // UPDATE ORDER RECORDS TABLE
    private void updateOrdersTable(
            SalesRevenueReport Report) {

        OrdersTable.clearRows();

        for (LaundryOrder Order :
                Report.getReportOrders()) {

            int OrderId = Order.getOrderId();

            OrdersTable.addRow(
                    new Object[] {
                            OrderId,

                            Order.getCustomer().getName(),

                            Order.getOrderDate()
                                    .format(DATE_FORMAT),

                            formatMoney(
                                    Order.getTotalAmount()),

                            formatMoney(
                                    RevenueController
                                            .getTotalPaid(OrderId)),

                            formatMoney(
                                    RevenueController
                                            .getOutstandingBalance(
                                                    OrderId)),

                            RevenueController
                                    .getPaymentStatus(OrderId)
                    });
        }
    }

    // UPDATE PAYMENT RECORDS TABLE
    private void updatePaymentsTable(
            SalesRevenueReport Report) {

        PaymentsTable.clearRows();

        for (Payment PaymentRecord :
                Report.getReportPayments()) {

            LaundryOrder AssociatedOrder =
                    RevenueController.findOrderById(
                            PaymentRecord.getOrderId());

            String CustomerName = "Unavailable";

            if (AssociatedOrder != null) {

                CustomerName =
                        AssociatedOrder.getCustomer()
                                .getName();
            }

            PaymentsTable.addRow(
                    new Object[] {
                            PaymentRecord.getPaymentId(),

                            PaymentRecord.getOrderId(),

                            CustomerName,

                            PaymentRecord.getPaymentDate()
                                    .format(PAYMENT_DATE_FORMAT),

                            PaymentRecord.getPaymentMethod(),

                            formatMoney(
                                    PaymentRecord.getAmount()),

                            PaymentRecord.getPaymentStatus()
                    });
        }
    }

    // FORMAT FINANCIAL AMOUNT
    private String formatMoney(double Amount) {

        return String.format(
                Locale.US,
                "\u20B1%,.2f",
                Amount);
    }

    // CUSTOM SALES AND REVENUE CHART
    private static class RevenueChartPanel extends JPanel {

        // ATTRIBUTES
        private List<RevenueSummaryRow> SummaryRows;

        // CONSTRUCTOR
        public RevenueChartPanel() {

            this.SummaryRows = new ArrayList<>();

            setBackground(UITheme.SURFACE);

            setPreferredSize(
                    new Dimension(600, 260));
        }

        // UPDATE CHART DATA
        public void setSummaryRows(
                List<RevenueSummaryRow> SummaryRows) {

            this.SummaryRows =
                    new ArrayList<>(SummaryRows);

            repaint();
        }

        // DRAW SALES AND REVENUE CHART
        @Override
        protected void paintComponent(Graphics GraphicsObject) {

            super.paintComponent(GraphicsObject);

            Graphics2D Graphics2DObject =
                    (Graphics2D) GraphicsObject.create();

            try {

                Graphics2DObject.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                // CHECK AVAILABLE DATA
                if (SummaryRows.isEmpty()) {

                    drawEmptyMessage(Graphics2DObject);
                    return;
                }

                // GROUP DATES FOR CHART READABILITY
                int GroupSize = Math.max(
                        1,
                        (int) Math.ceil(
                                SummaryRows.size() / 7.00));

                List<Double> SalesValues =
                        new ArrayList<>();

                List<Double> RevenueValues =
                        new ArrayList<>();

                List<String> DateLabels =
                        new ArrayList<>();

                DateTimeFormatter ShortDateFormat =
                        DateTimeFormatter.ofPattern("MMM d");

                double MaximumAmount = 0.00;

                // AGGREGATE CONSECUTIVE REPORTING DATES
                for (int Start = 0;
                        Start < SummaryRows.size();
                        Start += GroupSize) {

                    int End = Math.min(
                            Start + GroupSize,
                            SummaryRows.size());

                    double GroupSales = 0.00;
                    double GroupRevenue = 0.00;

                    for (int Index = Start;
                            Index < End;
                            Index++) {

                        RevenueSummaryRow Row =
                                SummaryRows.get(Index);

                        GroupSales += Row.getTotalSales();
                        GroupRevenue += Row.getActualRevenue();
                    }

                    SalesValues.add(GroupSales);
                    RevenueValues.add(GroupRevenue);

                    LocalDate FirstDate =
                            SummaryRows.get(Start)
                                    .getReportDate();

                    LocalDate LastDate =
                            SummaryRows.get(End - 1)
                                    .getReportDate();

                    String DateLabel =
                            FirstDate.format(ShortDateFormat);

                    if (!FirstDate.equals(LastDate)) {

                        DateLabel += "-"
                                + LastDate.format(
                                        ShortDateFormat);
                    }

                    DateLabels.add(DateLabel);

                    MaximumAmount = Math.max(
                            MaximumAmount,
                            Math.max(
                                    GroupSales,
                                    GroupRevenue));
                }

                if (MaximumAmount <= 0) {

                    drawEmptyMessage(Graphics2DObject);
                    return;
                }

                // CHART DIMENSIONS
                int LeftPadding = 85;
                int RightPadding = 15;
                int TopPadding = 20;
                int BottomPadding = 55;

                int ChartWidth =
                        getWidth()
                                - LeftPadding
                                - RightPadding;

                int ChartHeight =
                        getHeight()
                                - TopPadding
                                - BottomPadding;

                if (ChartWidth <= 0 || ChartHeight <= 0) {
                    return;
                }

                int Baseline =
                        TopPadding + ChartHeight;

                double ScaleMaximum =
                        MaximumAmount * 1.15;

                // DRAW GRID LINES AND AXIS LABELS
                Graphics2DObject.setFont(
                        new Font(
                                "SansSerif",
                                Font.PLAIN,
                                10));

                for (int Line = 0; Line <= 4; Line++) {

                    int PositionY =
                            Baseline
                                    - Line * ChartHeight / 4;

                    double AxisAmount =
                            ScaleMaximum * Line / 4;

                    Graphics2DObject.setColor(
                            UITheme.BORDER);

                    Graphics2DObject.drawLine(
                            LeftPadding,
                            PositionY,
                            LeftPadding + ChartWidth,
                            PositionY);

                    Graphics2DObject.setColor(
                            UITheme.MUTED);

                    String AxisLabel =
                            String.format(
                                    Locale.US,
                                    "\u20B1%,.0f",
                                    AxisAmount);

                    int LabelWidth =
                            Graphics2DObject
                                    .getFontMetrics()
                                    .stringWidth(AxisLabel);

                    Graphics2DObject.drawString(
                            AxisLabel,
                            Math.max(
                                    2,
                                    LeftPadding
                                            - LabelWidth
                                            - 8),
                            PositionY + 4);
                }

                // DRAW GROUPED SALES AND REVENUE BARS
                double GroupWidth =
                        (double) ChartWidth
                                / SalesValues.size();

                int BarWidth = Math.max(
                        3,
                        Math.min(
                                30,
                                (int) (GroupWidth * 0.28)));

                for (int Index = 0;
                        Index < SalesValues.size();
                        Index++) {

                    int CenterX =
                            LeftPadding
                                    + (int) (
                                            Index * GroupWidth
                                            + GroupWidth / 2);

                    int SalesHeight =
                            (int) (
                                    SalesValues.get(Index)
                                            / ScaleMaximum
                                            * ChartHeight);

                    int RevenueHeight =
                            (int) (
                                    RevenueValues.get(Index)
                                            / ScaleMaximum
                                            * ChartHeight);

                    // SALES BAR
                    Graphics2DObject.setColor(
                            UITheme.PRIMARY);

                    Graphics2DObject.fillRoundRect(
                            CenterX - BarWidth - 2,
                            Baseline - SalesHeight,
                            BarWidth,
                            SalesHeight,
                            6,
                            6);

                    // REVENUE BAR
                    Graphics2DObject.setColor(
                            UITheme.SUCCESS);

                    Graphics2DObject.fillRoundRect(
                            CenterX + 2,
                            Baseline - RevenueHeight,
                            BarWidth,
                            RevenueHeight,
                            6,
                            6);

                    // DATE LABEL
                    Graphics2DObject.setColor(
                            UITheme.MUTED);

                    String DateLabel =
                            DateLabels.get(Index);

                    int AvailableWidth =
                            (int) GroupWidth - 4;

                    // SHORTEN LONG DATE LABELS
                    if (Graphics2DObject.getFontMetrics()
                            .stringWidth(DateLabel)
                            > AvailableWidth) {

                        DateLabel =
                                SummaryRows.get(
                                        Index * GroupSize)
                                        .getReportDate()
                                        .format(ShortDateFormat);
                    }

                    int LabelWidth =
                            Graphics2DObject
                                    .getFontMetrics()
                                    .stringWidth(DateLabel);

                    Graphics2DObject.drawString(
                            DateLabel,
                            CenterX - LabelWidth / 2,
                            Baseline + 20);
                }

                // DRAW CHART GROUPING INFORMATION
                Graphics2DObject.setColor(UITheme.MUTED);

                String GroupingLabel =
                        GroupSize == 1
                                ? "Daily financial activity"
                                : "Grouped by up to "
                                        + GroupSize
                                        + " consecutive days";

                Graphics2DObject.drawString(
                        GroupingLabel,
                        LeftPadding,
                        getHeight() - 8);

            } finally {

                Graphics2DObject.dispose();
            }
        }

        // DRAW EMPTY CHART MESSAGE
        private void drawEmptyMessage(
                Graphics2D GraphicsObject) {

            GraphicsObject.setColor(UITheme.MUTED);

            GraphicsObject.setFont(UITheme.BODY_FONT);

            String Message =
                    "No financial activity for this period.";

            int MessageWidth =
                    GraphicsObject.getFontMetrics()
                            .stringWidth(Message);

            GraphicsObject.drawString(
                    Message,
                    Math.max(
                            5,
                            (getWidth() - MessageWidth) / 2),
                    getHeight() / 2);
        }
    }
}