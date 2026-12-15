# Receipt Generation

## 1. Overview

The Receipt Generation module provides customers with a readable record of their laundry orders and payment transactions. It retrieves existing order, customer, service, and payment information to generate receipts that accurately reflect total charges, recorded payments, remaining balances, and payment status.

## 2. Implemented Features

- Automatic receipt generation after successful payment transactions.
- Unique receipt identifiers.
- Retrieval of customer and laundry order information.
- Display of laundry services, quantities, rates, and charges.
- Display of recorded payment transactions.
- Accurate representation of total charges, amount paid, and remaining balance.
- Support for Unpaid, Partially Paid, and Paid payment statuses.
- Receipt preview and printing functionality.
- In-memory receipt history.
- Input validation and exception handling.
- Integration with the Payment Management module.

## 3. Class Responsibilities

| Class | Responsibility |
|---|---|
| Receipt.java | Stores and protects generated receipt information through encapsulation and immutable attributes. |
| ReceiptManager.java | Retrieves existing transaction records, generates receipts, and manages receipt history. |
| ReceiptDialog.java | Provides a formatted receipt preview and printing functionality. |
| PaymentsPanel.java | Handles payment transactions and connects successful payments to receipt generation. |
| MainFrame.java | Integrates the Payments module into the main application using a shared OrderManager instance. |
| ReceiptTest.java | Provides automated receipt testing and an interactive GUI testing environment. |

## 4. Receipt Information

Each generated receipt contains the following information:

- Receipt identifier
- Receipt generation date and time
- Order identifier
- Customer name
- Order date
- Order status
- Laundry service details
- Recorded payment details
- Total charges
- Amount paid
- Remaining balance
- Payment status

## 5. Receipt Generation Workflow

1. The user enters an existing laundry order ID.
2. The system retrieves the associated order and customer information.
3. The user enters and confirms a payment transaction.
4. The system validates and records the payment.
5. The ReceiptManager retrieves the updated transaction information.
6. A receipt is generated using the actual recorded payment details.
7. The receipt is displayed through the ReceiptDialog.
8. The user may view, print, or close the receipt.

Receipts may also be generated independently through the View Receipt button.

## 6. Business Rules

- Receipts must reference an existing laundry order.
- Only completed payments are included in the recorded payment total.
- The remaining balance must correspond to the actual outstanding order balance.
- Partial payments must not automatically mark an order as fully paid.
- Generated receipts preserve transaction information at the time of generation.
- Receipt generation must not modify existing payment records.
- Printing or closing a receipt must not affect the associated transaction.
- A receipt generation failure after a successful payment must not require the payment to be recorded again.

## 7. Testing

The ReceiptTest class provides automated and interactive testing for the following scenarios:

| Scenario | Expected Total | Expected Paid | Expected Balance | Expected Status |
|---|---:|---:|---:|---|
| Unpaid order | PHP 250.00 | PHP 0.00 | PHP 250.00 | Unpaid |
| Partial payment | PHP 250.00 | PHP 100.00 | PHP 150.00 | Partially Paid |
| Multiple payments | PHP 250.00 | PHP 175.00 | PHP 75.00 | Partially Paid |
| Full payment | PHP 250.00 | PHP 250.00 | PHP 0.00 | Paid |

Additional test cases cover invalid order identifiers, unique receipt identifiers, receipt history, information accuracy, and receipt immutability.

The receipt implementation and payment interface integration were compiled successfully during development. Complete automated and manual test results remain subject to final verification.

## 8. Limitations

- Receipt history is maintained in memory during application execution.
- Printing depends on the available operating system printing services.
- Viewing an updated receipt generates a new transaction snapshot.
- Complete end-to-end integration depends on the availability of the Customer and Order Management modules.
- Historical service names depend on the existing backend implementation.

## 9. Conclusion

The Receipt Generation module establishes a structured mechanism for producing customer receipts based on existing laundry orders and recorded payments. Its implementation separates receipt data, transaction retrieval, and graphical presentation while maintaining consistency with the Laundry Service Management System's architecture and interface design.