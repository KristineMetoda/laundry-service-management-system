# Sales and Revenue Reporting

## 1. Overview

The Sales and Revenue Reporting module allows laundry staff and administrators to review the financial performance of the laundry business within a selected reporting period. It summarizes order values, actual payment collections, outstanding balances, and payment statuses using existing transaction records.

The module is integrated into the Reports screen alongside the Daily Transaction Summary module.

## 2. Objectives

- Generate financial reports within a selected date range.
- Calculate the total value of laundry orders.
- Determine actual revenue from completed payments.
- Monitor outstanding customer balances.
- Categorize orders according to their payment statuses.
- Present financial information through organized tables and graphical summaries.
- Maintain consistency with existing order and payment management modules.

## 3. Implemented Features

### 3.1 Date Range Selection

Users can specify starting and ending dates to generate financial reports. Both dates are included in the reporting period.

The following quick reporting options are also available:

- Today
- This Week
- This Month
- This Year

### 3.2 Financial Summary

The module displays four primary financial indicators:

- **Total Sales:** Total value of orders created within the selected period.
- **Actual Revenue:** Total amount of completed payments collected within the selected period.
- **Total Orders:** Number of laundry orders created within the selected period.
- **Outstanding Balance:** Current remaining balances of orders created within the selected period.

### 3.3 Additional Financial Indicators

The module provides average order value, average payment amount, and the total number of completed payment transactions.

### 3.4 Payment Status Breakdown

Laundry orders are categorized into Paid, Partially Paid, and Unpaid statuses. Each category displays its corresponding order count and percentage.

### 3.5 Sales and Revenue Visualization

A custom Java Swing bar chart presents sales and actual revenue throughout the selected reporting period. Longer reporting periods are grouped into consecutive date intervals to maintain readability.

### 3.6 Transaction Records

The module provides three organized tables:

- Daily Financial Breakdown
- Order Records
- Completed Payment Records

These tables allow users to review the transactions contributing to the generated report.

### 3.7 Automatic Report Refresh

The reporting interface automatically refreshes when it becomes visible. Users may also manually refresh the report to retrieve updated transaction information.

## 4. Financial Reporting Rules

Sales and actual revenue are calculated independently to maintain financial accuracy.

| Financial Indicator | Calculation Basis |
|---|---|
| Total Sales | Sum of order charges based on order creation dates |
| Actual Revenue | Sum of completed payments based on payment dates |
| Total Orders | Number of orders created within the selected period |
| Outstanding Balance | Sum of current remaining balances of included orders |
| Average Order Value | Total sales divided by total orders |
| Average Payment Amount | Actual revenue divided by completed payment transactions |

Unpaid balances and incomplete payments are not counted as actual revenue.

Payments associated with orders created before the selected reporting period are included in actual revenue when their payment dates fall within the selected period.

Actual revenue may exceed total sales when payments from previously created orders are collected within the selected period.

## 5. Class Responsibilities

| Class | Responsibility |
|---|---|
| RevenueSummaryRow.java | Represents the financial activity of an individual reporting date. |
| SalesRevenueReport.java | Stores and validates the complete financial report. |
| SalesRevenueManager.java | Retrieves, filters, and calculates financial transaction information. |
| SalesRevenuePanel.java | Displays financial summaries, charts, filters, and transaction tables. |
| ReportsPanel.java | Integrates Daily Summary and Sales & Revenue into a single reporting interface. |
| MainFrame.java | Registers the combined Reports screen within the application. |
| SalesRevenueTest.java | Provides automated financial reporting tests and a separate GUI testing environment. |

## 6. System Workflow

1. The user opens the Reports screen.
2. The user selects the Sales & Revenue tab.
3. The user specifies a custom date range or selects a quick reporting period.
4. SalesRevenueManager retrieves relevant order and payment records.
5. Financial totals and daily summary rows are calculated.
6. SalesRevenueReport validates and stores the generated information.
7. SalesRevenuePanel displays the financial results, chart, and transaction tables.
8. The user may change the reporting period or refresh the report to retrieve updated information.

## 7. Input Validation and Error Handling

The module includes validation and handling for the following conditions:

- Missing or invalid reporting dates.
- Starting dates occurring after ending dates.
- Negative or invalid financial amounts.
- Duplicate order and payment records.
- Duplicate daily summary dates.
- Inconsistent financial totals and transaction counts.
- Incomplete payment records.
- Empty reporting periods.
- GUI reporting periods exceeding five years.

Appropriate feedback is displayed using the existing reusable dialog components.

## 8. Sample Financial Report

The following fictitious transactions demonstrate the expected financial calculations.

| Reporting Date | Orders | Sales | Revenue | Outstanding Balance |
|---|---:|---:|---:|---:|
| Day 1 | 1 | PHP 500.00 | PHP 500.00 | PHP 0.00 |
| Day 2 | 1 | PHP 750.00 | PHP 600.00 | PHP 450.00 |
| Day 3 | 1 | PHP 400.00 | PHP 300.00 | PHP 400.00 |
| Total | 3 | PHP 1,650.00 | PHP 1,400.00 | PHP 850.00 |

The actual revenue includes a payment associated with an order created before the selected reporting period.

### Additional Financial Results

| Financial Indicator | Result |
|---|---:|
| Average Order Value | PHP 550.00 |
| Average Payment Amount | PHP 466.67 |
| Completed Payment Transactions | 3 |
| Paid Orders | 1 |
| Partially Paid Orders | 1 |
| Unpaid Orders | 1 |

## 9. Testing Procedures and Results

The SalesRevenueTest class provides automated checks and a separate GUI testing environment using controlled sample transactions.

### 9.1 Automated Testing

Execute the following command after compiling the project:

```bash
java -cp bin test.SalesRevenueTest
```

### 9.2 Automated Testing Results

| Test Category | Result |
|---|---|
| Complete Report | Passed |
| Single Date Report | Passed |
| Date Range Filtering | Passed |
| Payment Status Counts | Passed |
| Daily Financial Breakdown | Passed |
| Earlier Order Payments | Passed |
| Empty Report | Passed |
| Financial Indicators | Passed |
| Individual Manager Methods | Passed |
| Quick Reporting Periods | Passed |
| Collection Protection | Passed |
| Invalid Date Ranges | Passed |
| Daily Summary Consistency | Passed |
| Live Transaction Updates | Passed |

**Overall Automated Testing Result: ALL TESTS PASSED**

All automated tests in SalesRevenueTest.java were successfully executed and passed without failures.

The results verified the accuracy of financial calculations, date-range filtering, payment status categorization, transaction consistency, input validation, and compatibility with the Daily Transaction Summary module.

### 9.3 GUI Testing

Execute the following command to launch the separate graphical testing environment:

```bash
java -cp bin test.SalesRevenueTest gui
```

The GUI testing environment provides fictitious customer, order, and payment records without modifying production data.

It allows developers to verify the reporting interface, financial summary cards, date filters, graphical visualization, transaction tables, and navigation between reporting tabs.

### 9.4 Testing Status

Automated testing has been successfully completed with no reported failures. Comprehensive manual GUI verification remains pending.

## 10. Integration

The Sales and Revenue Reporting module shares the existing OrderManager instance with the Daily Transaction Summary, Payment Management, and Transaction History modules.

The ReportsPanel combines both reporting interfaces without requiring additional navigation buttons or modifications to existing transaction backend classes.

The module follows the established Laundry Care color palette, capitalization conventions, and reusable Java Swing components.

Existing module registrations and shared backend managers are preserved during the reporting integration.

## 11. Current Limitations

- Reports depend on transaction records currently available in the backend.
- Outstanding balances and payment statuses reflect current transaction information rather than historical end-of-day snapshots.
- Permanently deleted transactions cannot be reconstructed by the reporting module.
- Reporting periods selected through the graphical interface are limited to five years.
- Persistent transaction storage depends on the existing backend implementation.
- Comprehensive manual GUI verification remains pending.

## 12. Conclusion

The Sales and Revenue Reporting module provides an organized approach to monitoring laundry business financial performance. By distinguishing total order values from actual payment collections, the module supports accurate financial monitoring while maintaining consistency with existing transaction management features.

Successful automated testing confirms that the implemented reporting logic satisfies the tested financial calculations, transaction filtering, validation, and integration requirements.