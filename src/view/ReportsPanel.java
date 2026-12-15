package view;

import manager.OrderManager;

import view.components.UITheme;

import javax.swing.*;
import java.awt.*;

public class ReportsPanel extends JPanel {

    // ATTRIBUTES
    private final DailySummaryPanel DailySummaryScreen;
    private final SalesRevenuePanel SalesRevenueScreen;

    private final JTabbedPane ReportsTabs;

    // CONSTRUCTOR
    public ReportsPanel(OrderManager OrderController) {

        if (OrderController == null) {
            throw new IllegalArgumentException(
                    "Order manager cannot be null.");
        }

        // INITIALIZE PANEL
        setLayout(new BorderLayout());
        setBackground(UITheme.BACKGROUND);

        // INITIALIZE REPORTING MODULES
        DailySummaryScreen =
                new DailySummaryPanel(OrderController);

        SalesRevenueScreen =
                new SalesRevenuePanel(OrderController);

        // INITIALIZE REPORTING TABS
        ReportsTabs = new JTabbedPane(
                JTabbedPane.TOP);

        initializeTabs();

        // ADD REPORTING TABS
        add(ReportsTabs, BorderLayout.CENTER);
    }

    // INITIALIZE REPORTING TABS
    private void initializeTabs() {

        ReportsTabs.setFont(
                UITheme.LABEL_FONT);

        ReportsTabs.setBackground(
                UITheme.BACKGROUND);

        ReportsTabs.setForeground(
                UITheme.NAVY);

        ReportsTabs.setBorder(
                BorderFactory.createEmptyBorder(
                        15, 20, 0, 20));

        ReportsTabs.setTabLayoutPolicy(
                JTabbedPane.SCROLL_TAB_LAYOUT);

        // ADD DAILY TRANSACTION SUMMARY
        ReportsTabs.addTab(
                "Daily Summary",
                DailySummaryScreen);

        ReportsTabs.setToolTipTextAt(
                0,
                "View daily laundry transactions.");

        // ADD SALES AND REVENUE REPORTING
        ReportsTabs.addTab(
                "Sales & Revenue",
                SalesRevenueScreen);

        ReportsTabs.setToolTipTextAt(
                1,
                "Review financial performance over a selected period.");

        // SET DEFAULT REPORTING TAB
        ReportsTabs.setSelectedIndex(0);
    }

    // DISPLAY DAILY TRANSACTION SUMMARY
    public void showDailySummary() {

        ReportsTabs.setSelectedIndex(0);
    }

    // DISPLAY SALES AND REVENUE REPORT
    public void showSalesRevenue() {

        ReportsTabs.setSelectedIndex(1);
    }

    // REFRESH CURRENT REPORT
    public void refreshReports() {

        if (ReportsTabs.getSelectedIndex() == 0) {

            DailySummaryScreen.refreshSummary();

        } else {

            SalesRevenueScreen.refreshReport();
        }
    }

    // GET CURRENT REPORT NAME
    public String getCurrentReport() {

        return ReportsTabs.getTitleAt(
                ReportsTabs.getSelectedIndex());
    }

    // GET DAILY SUMMARY PANEL
    public DailySummaryPanel getDailySummaryPanel() {

        return this.DailySummaryScreen;
    }

    // GET SALES AND REVENUE PANEL
    public SalesRevenuePanel getSalesRevenuePanel() {

        return this.SalesRevenueScreen;
    }
}