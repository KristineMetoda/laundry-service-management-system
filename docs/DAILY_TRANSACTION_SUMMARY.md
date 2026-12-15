# Daily Transaction Summary

## 1. Overview

The Daily Transaction Summary module allows staff to monitor
laundry operations and financial transactions for a selected
date. It provides an organized summary of laundry orders,
order statuses, payment statuses, actual collections, and
outstanding balances.

This module is implemented as part of Issue #20 of the
Laundry Service Management System.

## 2. Objectives

- Retrieve laundry orders recorded on a selected date.
- Calculate the total number and value of daily orders.
- Determine the number of orders under each order status.
- Determine the number of paid, partially paid, and unpaid orders.
- Calculate actual payments collected on the selected date.
- Display detailed daily order and payment records.
- Provide an organized and user-friendly reporting interface.
- Maintain consistency with existing transaction records.

## 3. Implemented Features

### Date Selection

Staff can select a transaction date using the date spinner,
Previous and Next buttons, or the Today button.

The View Summary and Refresh Summary buttons retrieve
updated transaction information for the selected date.

The summary also refreshes automatically whenever the
Reports screen becomes visible.

### Financial Summary

The interface displays four primary summary cards:

- Total Orders
- Total Order Value
- Actual Collections
- Outstanding Balance

### Order Status Breakdown

Orders are categorized according to their current status:

- Received
- Washing
- Ready for Pickup
- Released
- Other

Progress bars represent the proportion of orders belonging
to each status.

### Payment Status Breakdown

Orders are categorized according to their current
payment status:

- Paid
- Partially Paid
- Unpaid

Color-coded indicators distinguish the different payment
statuses for improved readability.

### Daily Order Records

The order table displays:

- Order ID
- Customer Name
- Order Status
- Total Amount
- Amount Paid
- Outstanding Balance
- Payment Status

### Daily Payment Collections

The payment table displays:

- Payment ID
- Order ID
- Customer Name
- Payment Date and Time
- Payment Method
- Payment Amount
- Payment Status

Only completed payments recorded on the selected date
are included in actual collections.

### Input Validation and Error Handling

The module validates selected dates and displays appropriate
warning or error messages when invalid inputs or transaction
retrieval problems occur.

Dates without transactions display zero financial totals,
zero status counts, and empty transaction tables.

## 4. Class Responsibilities

### DailySummary.java

Package: model

Stores the calculated daily transaction summary, including
financial totals, status counts, and transaction records.

The class applies encapsulation, constructor validation,
private final fields, public getters, and defensive
collection copies.

### DailySummaryManager.java

Package: manager

Handles the business logic of the Daily Transaction
Summary module.

Its responsibilities include:

- Filtering orders by order creation date.
- Filtering completed payments by payment date.
- Calculating financial totals.
- Counting order and payment statuses.
- Retrieving associated transaction information.
- Rounding financial amounts to two decimal places.
- Generating DailySummary objects.

### DailySummaryPanel.java

Package: view

Provides the graphical interface for displaying daily
transaction information.

The panel uses Java Swing and existing reusable GUI
components to maintain consistency with the Laundry Care
application design.

Its responsibilities include:

- Providing transaction date selection.
- Displaying financial summary cards.
- Displaying order and payment status breakdowns.
- Populating daily transaction tables.
- Refreshing displayed transaction information.
- Handling invalid inputs and reporting errors.

### MainFrame.java

Package: view

Integrates DailySummaryPanel into the existing Reports
navigation screen.

The Reports, Payments, and History modules use the same
shared OrderManager instance to maintain consistency
across transaction-related operations.

The integration retains the existing navigation structure,
Receipt Generation module, and Transaction History module.

### DailySummaryTest.java

Package: test

Provides automated tests and a separate GUI testing
environment using controlled sample transactions.

Test-specific subclasses allow different order and payment
dates to be simulated without modifying production models.

The testing environment operates independently from the
production application.

## 5. Business Rules

1. Daily orders are determined using their creation dates.

2. Actual collections are determined using payment dates.

3. Only completed payments contribute to actual collections.

4. Payments for orders created on previous dates are included
   when their payment dates match the selected report date.

5. Unpaid order charges are not considered collected revenue.

6. Outstanding balances represent the current remaining
   balances of orders created on the selected date.

7. Order and payment status counts reflect the current
   condition of orders created on the selected date.

8. Dates without transactions display zero totals and
   empty transaction tables.

9. A date may contain payment collections even when no
   new laundry orders were created.

10. Financial totals are rounded to two decimal places.

11. Multiple completed payments associated with the same
    order are counted as separate payment transactions.

12. Actual daily collections may exceed the total value
    of orders created on the selected date.

## 6. Sample Calculation

Assume the following orders were created today:

| Order | Total Amount | Amount Paid | Balance |
|-------|--------------|-------------|---------|
| 1 | PHP 250.00 | PHP 250.00 | PHP 0.00 |
| 2 | PHP 350.00 | PHP 100.00 | PHP 250.00 |
| 3 | PHP 150.00 | PHP 0.00 | PHP 150.00 |

An additional payment of PHP 200.00 was collected today
for an order created yesterday.

The resulting daily summary is:

| Information | Result |
|-------------|--------|
| Total Orders | 3 |
| Total Order Value | PHP 750.00 |
| Actual Collections | PHP 550.00 |
| Outstanding Balance | PHP 400.00 |
| Paid Orders | 1 |
| Partially Paid Orders | 1 |
| Unpaid Orders | 1 |
| Completed Payment Transactions | 3 |

The additional PHP 200.00 payment contributes to today's
actual collections but does not increase today's total
order value.

This distinction ensures that collected revenue is based
on actual completed payments rather than the total charges
of newly created orders.

## 7. System Workflow

1. Staff opens the Reports screen.
2. Staff selects a transaction date.
3. DailySummaryPanel requests a daily summary.
4. DailySummaryManager retrieves existing transaction records
   through the shared OrderManager.
5. Orders and payments are filtered independently.
6. Financial totals and status counts are calculated.
7. A DailySummary object is generated.
8. The graphical interface displays the calculated results.
9. Staff may select another date or refresh the summary
   to retrieve updated transaction information.

## 8. Testing and Verification

The automated testing class covers the following scenarios:

- Current-date transaction summaries.
- Previous-date transaction summaries.
- Dates without transactions.
- Order status breakdown accuracy.
- Payment status breakdown accuracy.
- Independent order and payment date filtering.
- Payments associated with previous-day orders.
- Exclusion of pending payments from actual collections.
- Multiple payments associated with one order.
- Invalid date and manager inputs.
- Defensive collection protection.
- Live payment and order status updates.
- Payment collections on dates without new orders.

### Compilation

```powershell
javac --release 17 -d bin (Get-ChildItem -Path src -Recurse -Filter *.java).FullName
```

### Automated Testing

```powershell
java -cp bin test.DailySummaryTest
```

### GUI Testing

```powershell
java -cp bin test.DailySummaryTest gui
```

### Application Execution

```powershell
java -cp bin app.Main
```

### Expected GUI Test Results

| Information | Yesterday | Today | Tomorrow |
|-------------|-----------|-------|----------|
| Total Orders | 1 | 3 | 0 |
| Total Order Value | PHP 500.00 | PHP 750.00 | PHP 0.00 |
| Actual Collections | PHP 0.00 | PHP 550.00 | PHP 0.00 |
| Outstanding Balance | PHP 300.00 | PHP 400.00 | PHP 0.00 |
| Payment Transactions | 0 | 3 | 0 |

### Test Results

The MainFrame integration and DailySummaryTest testing
procedures have been completed by the developer.

The testing procedures cover transaction retrieval,
financial calculations, date filtering, status counting,
live transaction updates, and graphical presentation.

The automated test output and manual GUI verification
results should be retained as supporting evidence of
successful implementation.

## 9. Object-Oriented Programming Concepts

### Encapsulation

Private fields and public methods provide controlled
access to summary information and transaction records.

Constructor validation prevents invalid summary data
from being accepted.

### Abstraction

DailySummaryManager separates transaction calculations
from graphical interface operations.

DailySummaryPanel retrieves calculated information without
directly implementing the financial reporting logic.

### Inheritance

DailySummaryPanel extends JPanel to implement a customized
Java Swing interface.

Test-specific classes extend LaundryOrder and Payment
to simulate controlled transaction dates.

### Polymorphism

Test-specific subclasses override date retrieval methods,
allowing different transaction dates to be tested using
the existing model interfaces.

### Composition

DailySummaryPanel contains a DailySummaryManager and
reusable GUI components.

DailySummaryManager uses the shared OrderManager to
retrieve existing transaction records.

MainFrame combines the different application modules
within a centralized graphical interface.

## 10. Files Added and Modified

| File | Action |
|------|--------|
| src/model/DailySummary.java | Added |
| src/manager/DailySummaryManager.java | Added |
| src/view/DailySummaryPanel.java | Added |
| src/view/MainFrame.java | Modified |
| src/test/DailySummaryTest.java | Added |
| docs/DAILY_TRANSACTION_SUMMARY.md | Added |

## 11. Current Limitations

- Transaction summaries depend on records available
  through the existing OrderManager.

- Historical summaries reflect current order statuses,
  payment statuses, and outstanding balances rather
  than reconstructing their condition on a past date.

- Permanently deleted orders cannot be recovered
  through the reporting module.

- Transaction persistence depends on the existing
  backend storage implementation.

- Defensive collection copies protect list structures
  but do not make individual transaction objects immutable.

## 12. Conclusion

The Daily Transaction Summary module provides an organized
and accessible approach to monitoring daily laundry
operations and financial collections.

By separating order creation dates from payment dates,
the module distinguishes total order charges from actual
collected revenue, ensuring that unpaid transactions
are not incorrectly treated as collected income.

Its integration with the existing backend managers,
Receipt Generation module, Transaction History module,
and graphical interface supports consistent transaction
reporting while maintaining the application's established
object-oriented structure.

The automated testing implementation and separate GUI
testing environment provide a means of verifying the
accuracy and functionality of the module across different
transaction dates and payment scenarios.