
# Order and Payment History

## 1. Overview

The Order and Payment History module allows staff to review
previously recorded laundry orders and their associated
payment transactions within the Laundry Service Management
System.

The module provides a centralized interface for retrieving
customer transactions, monitoring payment statuses, reviewing
outstanding balances, and accessing detailed order information.

Order and payment records are retrieved from the existing
OrderManager to maintain consistency across the application
and avoid unnecessary duplication of transaction data.

## 2. Objectives

- Provide access to previously recorded laundry orders.
- Display customer information and order details.
- Retrieve payment transactions associated with each order.
- Support multiple payment transactions for a single order.
- Display accurate payment statuses and outstanding balances.
- Provide search and filtering functionality.
- Allow staff to review detailed transactions and receipts.
- Maintain consistency between order and payment records.

## 3. Implemented Features

### 3.1 Order History

The order history table displays the following information:

- Order ID
- Customer Name
- Order Date
- Order Status
- Total Charges
- Amount Paid
- Remaining Balance
- Payment Status

Orders are initially arranged from the most recent to the
oldest transaction.

### 3.2 Payment History

The payment history table displays transactions associated
with the selected laundry order.

Each payment record contains:

- Payment ID
- Payment Date
- Payment Amount
- Payment Method
- Transaction Status

Multiple payments belonging to the same order are displayed
as separate transaction records.

### 3.3 Search Functionality

Staff can locate previous transactions using:

- Order ID
- Customer ID
- Customer Name
- Phone Number
- Customer Address
- Order Date

The search functionality supports partial matches and
case-insensitive text comparisons.

### 3.4 Filtering Functionality

Order records can be filtered according to payment status:

- All Statuses
- Unpaid
- Partially Paid
- Paid

Staff can also specify a starting date and ending date to
retrieve orders within a particular period.

Search and filtering conditions can be combined.

### 3.5 Transaction Summary

The interface provides three summary indicators:

- Total Orders
- Total Collected Payments
- Total Outstanding Balance

These indicators represent overall transaction records
rather than only the currently filtered results.

### 3.6 Detailed Order Information

Staff can select an order and open the Order Details dialog.

The dialog displays:

- Order Information
- Customer Information
- Laundry Service Details
- Associated Payment Records
- Financial Summary

The dialog can be accessed through the View Order Details
button or by double-clicking an order record.

### 3.7 Receipt Integration

The History module integrates with the existing receipt
generation functionality.

Staff can generate and preview a receipt for a selected
laundry order using its current transaction information.

The existing receipt dialog also provides printing
functionality.

### 3.8 Automatic Refresh

The History interface refreshes its transaction records
when the screen becomes visible.

Staff can also manually refresh the displayed records using
the Refresh History button.

## 4. Class Descriptions

### 4.1 HistoryManager.java

Location: src/manager/HistoryManager.java

The HistoryManager handles the retrieval, organization,
searching, and filtering of transaction records.

Responsibilities:

- Retrieve existing laundry orders.
- Retrieve associated payment transactions.
- Search and filter transaction records.
- Sort order and payment history.
- Retrieve customer-specific order history.
- Calculate overall transaction summaries.
- Validate order IDs and date ranges.

The class uses the existing OrderManager rather than
maintaining a separate transaction collection.

### 4.2 HistoryPanel.java

Location: src/view/HistoryPanel.java

The HistoryPanel provides the graphical user interface
for reviewing order and payment history.

Responsibilities:

- Display transaction summary indicators.
- Provide search and filtering controls.
- Display order and payment history tables.
- Update associated payments when an order is selected.
- Open the detailed order information dialog.
- Integrate receipt generation and preview functionality.
- Refresh transaction records.

### 4.3 OrderDetailsDialog.java

Location: src/view/OrderDetailsDialog.java

The OrderDetailsDialog provides a detailed, read-only
representation of a selected laundry transaction.

Responsibilities:

- Display customer and order information.
- Present laundry service details and charges.
- Display associated payment records.
- Present the financial summary.
- Provide access to receipt generation.

### 4.4 NavigationPanel.java

Location: src/view/NavigationPanel.java

The NavigationPanel was updated to include the History
navigation button while maintaining the existing sidebar
design and navigation behavior.

### 4.5 MainFrame.java

Location: src/view/MainFrame.java

The MainFrame was updated to register the HistoryPanel
within the application.

The HistoryPanel and PaymentsPanel receive the same
OrderManager instance to ensure that both modules access
the same transaction records.

### 4.6 HistoryTest.java

Location: src/test/HistoryTest.java

The HistoryTest class provides automated testing for
transaction retrieval, searching, filtering, calculations,
payment consistency, and input validation.

It also provides a separate graphical testing environment
containing fictitious transaction records.

## 5. System Workflow

1. Staff open the History screen through the sidebar.
2. The HistoryManager retrieves existing laundry orders.
3. The interface displays order records and summary totals.
4. Staff may search or filter the displayed transactions.
5. Staff select a laundry order from the order history table.
6. The system retrieves payments associated with that order.
7. The interface displays payment records and balances.
8. Staff may open the detailed order information dialog.
9. Staff may generate and preview the selected order receipt.

## 6. Business Rules

- Each laundry order is identified by its unique order ID.
- Payment transactions are associated with an existing order.
- One order may contain multiple payment transactions.
- Order records and payment records remain separate entities.
- Payment status is determined by the existing payment rules.
- Outstanding balances are retrieved from the OrderManager.
- The History interface does not directly modify or delete
  transaction records.
- Invalid order IDs must be handled appropriately.
- Starting dates must not be later than ending dates.
- Receipt generation must use actual transaction information.

## 7. Object-Oriented Programming Concepts

### Encapsulation

Class fields are declared private, and transaction information
is accessed through defined methods.

### Abstraction

The HistoryManager provides methods for retrieving and
filtering transaction records without requiring the graphical
interface to manage the underlying transaction collections.

### Inheritance

HistoryPanel extends JPanel, while OrderDetailsDialog extends
JDialog to provide specialized graphical components.

### Polymorphism

The graphical interface uses inherited Swing components and
event-listener implementations to provide specialized
application behavior.

### Composition

The History module uses existing manager objects, model
objects, and reusable graphical components to implement its
functionality.

## 8. Testing

### 8.1 Sample Transaction Records

| Customer | Total | Paid | Balance | Status |
|---|---:|---:|---:|---|
| Maria Santos | 250.00 | 250.00 | 0.00 | Paid |
| Juan Reyes | 350.00 | 100.00 | 250.00 | Partially Paid |
| Ana Cruz | 150.00 | 0.00 | 150.00 | Unpaid |
| Maria Santos | 200.00 | 0.00 | 200.00 | Unpaid |
| Total | 950.00 | 350.00 | 600.00 | |

All sample records are fictitious and are used exclusively
for testing purposes.

### 8.2 Automated Test Results

| Testing Category | Checks | Result |
|---|---:|---|
| Order History Retrieval | 5 | Passed |
| Payment History Retrieval | 6 | Passed |
| Fully Paid Orders | 4 | Passed |
| Partially Paid Orders | 4 | Passed |
| Unpaid Orders | 4 | Passed |
| Summary Statistics | 5 | Passed |
| Search Functionality | 7 | Passed |
| Payment Status Filtering | 5 | Passed |
| Date Filtering | 3 | Passed |
| Customer History | 4 | Passed |
| Payment Record Accuracy | 6 | Passed |
| Invalid Input Handling | 2 | Passed |
| Live Transaction Consistency | 9 | Passed |
| Collection Protection | 2 | Passed |
| Total | 66 | Passed |

The automated tests were successfully executed during
development, as confirmed by the developer.

### 8.3 Running Automated Tests

Compile the Java source files using Java 17:

```powershell
javac --release 17 -d bin (Get-ChildItem -Path src -Recurse -Filter *.java).FullName
```

Execute the automated testing class:

```powershell
java -cp bin test.HistoryTest
```

### 8.4 Running GUI Tests

Execute the following command to launch the separate
graphical testing environment:

```powershell
java -cp bin test.HistoryTest gui
```

The testing environment contains multiple customers,
laundry orders, and payment transactions.

The History screen has been successfully integrated into
the main application. Comprehensive manual GUI and receipt
printing tests have not yet been confirmed.

## 9. Data Consistency

The History module retrieves records directly from the
shared OrderManager.

Newly recorded payments are reflected in the transaction
history when the interface is refreshed.

Previous payment transactions remain available when
additional payments are recorded.

Retrieved collections can be cleared without deleting
the original transaction collections.

However, collection protection does not make the individual
model objects immutable.

## 10. Current Limitations

- Transaction records are currently stored in memory.
- Records are not retained after application termination
  unless persistent storage is implemented.
- Customer and service information may reflect subsequent
  modifications to the original model objects.
- Complete historical preservation requires immutable
  transaction snapshots or equivalent backend mechanisms.
- Order deletion behavior depends on the existing
  OrderManager implementation.
- Receipt previews generate new snapshots rather than
  retrieving permanently stored receipt documents.
- Comprehensive manual interface testing remains pending.

## 11. Conclusion

The Order and Payment History module provides an organized
interface for reviewing existing laundry transactions and
their associated payment records.

Through transaction retrieval, searching, filtering,
financial summaries, and receipt integration, the module
supports efficient monitoring of customer transactions
while maintaining consistency with the existing backend.

The implemented functionality has passed automated testing.
Further improvements in historical data preservation and
persistent storage may be implemented through subsequent
backend enhancements.
