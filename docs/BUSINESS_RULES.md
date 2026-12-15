# System Features and Laundry Business Rules

## 1. System Users and Responsibilities

### 1.1 Laundry Staff

Laundry staff are responsible for handling daily laundry transactions and assisting customers.

- Register, search, and update customer records.
- Create and manage laundry orders.
- Record laundry weight or item quantity.
- Update laundry order statuses.
- Record and verify customer payments.
- Generate customer receipts.
- Release completed and fully paid laundry orders.

### 1.2 Administrator

The administrator is responsible for managing system records and overseeing laundry business operations.

- Manage laundry service types and rates.
- Monitor customer records and laundry transactions.
- Review order and payment statuses.
- View transaction history.
- Generate and review daily service reports.
- Maintain the accuracy and consistency of system records.

These roles represent operational responsibilities and do not require separate authentication accounts.

## 2. Customer Management

### Functional Features

- Register new customers.
- View and search existing customer records.
- Update customer information.
- Delete eligible customer records.

### Business Rules

- Each customer must have a unique customer ID.
- Customer name and contact number are required.
- Required fields must not be empty.
- Customer information must be validated before saving.
- Existing customer records must be searchable.
- Customers associated with existing laundry orders must not be deleted if deletion would invalidate transaction records.

## 3. Laundry Service and Item Management

### Functional Features

- Add new laundry service types.
- View available laundry services.
- Update service information and rates.
- Remove eligible laundry services.
- Record laundry weight or item quantity.

### Business Rules

- Each laundry service must have a unique service ID.
- Each service must have a valid name, rate, and charging unit.
- Service rates must be greater than zero.
- Services may be charged per kilogram or per item.
- Laundry weight must be greater than zero.
- Item quantity must be a positive whole number.
- Existing orders must retain their original service rates even when current service rates are updated.
- Services associated with existing transactions must not be deleted if deletion would invalidate historical records.

## 4. Laundry Order Management

### Functional Features

- Create new laundry orders.
- Add one or more laundry services to an order.
- Automatically calculate service charges.
- View and search existing orders.
- Update eligible laundry orders.
- Cancel eligible laundry orders.

### Business Rules

- Each laundry order must have a unique order ID.
- Every laundry order must belong to a registered customer.
- Every order must contain at least one valid laundry service.
- Each order must record its creation date and time.
- Newly created orders must have the Received status.
- Order details may only be modified while the order is in the Received status and no payment has been recorded.
- Cancellation is only permitted before laundry processing begins and before any payment has been recorded.
- Released orders must not be modified or deleted.
- Cancelled orders must be excluded from active processing and outstanding balance calculations while retaining an appropriate transaction record.

## 5. Automatic Charge Calculation

The system automatically calculates laundry charges according to the selected service, applicable rate, and recorded weight or quantity.

### 5.1 Weight-Based Calculation

Service Charge = Laundry Weight × Service Rate per Kilogram

Example:

- Laundry weight: 5 kilograms
- Service rate: PHP 30.00 per kilogram
- Service charge: PHP 150.00

### 5.2 Item-Based Calculation

Service Charge = Item Quantity × Service Rate per Item

Example:

- Item quantity: 2 pieces
- Service rate: PHP 50.00 per item
- Service charge: PHP 100.00

### 5.3 Multiple-Service Calculation

Total Order Charge = Sum of All Individual Service Charges

Example:

| Laundry Service | Weight or Quantity | Rate | Charge |
|---|---|---|---|
| Regular Wash | 5 kg | PHP 30.00/kg | PHP 150.00 |
| Blanket Wash | 2 pieces | PHP 50.00/item | PHP 100.00 |
| **Total** | | | **PHP 250.00** |

All monetary amounts must be calculated accurately and displayed using two decimal places.

## 6. Order Status Workflow

Order status represents the physical progress of a laundry order.

| Status | Description |
|---|---|
| Received | The laundry order has been accepted and recorded. |
| Washing | The laundry is currently being processed. |
| Ready for Pickup | Laundry processing has been completed and the items are ready for collection. |
| Released | The completed laundry has been collected by the customer. |

The standard order status workflow is:

Received → Washing → Ready for Pickup → Released

### Business Rules

- Newly created orders must begin with the Received status.
- Order statuses must follow the established sequence.
- Skipping or reversing order statuses is not permitted.
- An order must be fully paid before it can be released.
- Released orders are considered finalized transactions.
- Cancellation is treated as a separate termination of an eligible order rather than a regular processing stage.

## 7. Payment Management

### Functional Features

- Record payments associated with laundry orders.
- Calculate total payments received.
- Calculate outstanding balances.
- Monitor payment statuses.
- View payment transaction records.

### Payment Statuses

| Status | Description |
|---|---|
| Unpaid | No payment has been recorded. |
| Partially Paid | A payment has been recorded, but an outstanding balance remains. |
| Paid | The total laundry charge has been fully settled. |

### Business Rules

- Each payment must have a unique payment ID.
- Every payment must be associated with an existing laundry order.
- Payment amounts must be greater than zero.
- Recorded payments must not exceed the remaining balance.
- Duplicate payment identifiers must not be accepted.
- Multiple payments may be recorded until the total charge is fully settled.
- Payment status must be determined automatically based on the total charge and total recorded payments.
- Payment status must remain independent of order status.
- Payments may be recorded before or during laundry processing.
- An order must be fully paid before release.
- Payments must be recorded with their corresponding transaction date and time.

### Balance Calculation

Outstanding Balance = Total Order Charge − Total Payments Received

Example:

- Total order charge: PHP 250.00
- Initial payment: PHP 100.00
- Outstanding balance: PHP 150.00
- Payment status: Partially Paid

Once the remaining PHP 150.00 is paid, the payment status becomes Paid.

## 8. Receipt Generation and Transaction History

### Receipt Information

Each customer receipt must contain the following information:

- Receipt number
- Order ID
- Customer name
- Transaction date and time
- Selected laundry services
- Laundry weight or item quantity
- Applicable service rates
- Individual service charges
- Total order charge
- Total payment received
- Outstanding balance
- Payment status
- Order status

### Transaction History Rules

- Laundry orders and their associated payment records must be maintained.
- Historical transactions must retain their original service charges.
- Completed transactions must not be modified in a manner that affects financial accuracy.
- Transaction records must be searchable using appropriate identifiers.
- Receipts may be viewed or generated again using existing transaction information.

## 9. Daily Service Reports

The system shall generate daily service summaries to assist the administrator in monitoring business operations.

### Report Information

- Reporting date
- Total laundry orders received
- Number of orders under each processing status
- Number of paid, partially paid, and unpaid orders
- Total collected revenue
- Total outstanding balances
- Completed and pending orders

### Business Rules

- Reports must be based on the selected reporting date.
- Daily order counts must be based on order creation dates.
- Daily collected revenue must be based on payments recorded during the selected date.
- Outstanding balances must be calculated from the orders included in the report.
- Cancelled orders must not be included in active order or outstanding balance totals.
- Report values must be calculated from actual system records.

## 10. General Validation Rules

- Required fields must not be empty.
- Invalid numeric values must not be accepted.
- Negative or zero values must not be accepted where positive values are required.
- Duplicate identifiers must be prevented.
- Orders must be associated with valid customers and services.
- Invalid order status transitions must be prevented.
- Invalid payments must be rejected.
- Record modifications and deletions must not invalidate existing transactions.
- Appropriate success, warning, and error messages must be displayed.

## 11. Overall System Workflow

1. The laundry staff registers a new customer or selects an existing customer.
2. The staff selects the required laundry services.
3. The staff enters the laundry weight or item quantity.
4. The system validates the entered information.
5. The system automatically calculates the total laundry charge.
6. The laundry order is created with the Received status.
7. Payments may be recorded before or during laundry processing.
8. The laundry order progresses from Received to Washing and then to Ready for Pickup.
9. The system verifies whether the order has been fully paid.
10. If an outstanding balance remains, the order stays Ready for Pickup until the balance is settled.
11. Once the order is fully paid, the completed laundry may be released.
12. The system generates the customer receipt and maintains the transaction records.
13. The administrator may review transaction history and generate daily service reports.

## 12. Workflow Diagram

The system workflow diagram illustrates customer registration, laundry order creation, charge calculation, laundry processing, payment verification, release, receipt generation, and reporting.

```mermaid
flowchart TD
    A([Start]) --> B[Register or Select Customer]
    B --> C[Select Laundry Services]
    C --> D[Enter Weight or Quantity]
    D --> E{Valid Input?}

    E -->|No| D
    E -->|Yes| F[Calculate Total Charge]
    F --> G[Create Laundry Order]

    G --> H[Received]
    H --> I[Washing]
    I --> J[Ready for Pickup]

    H -. Optional Payment .-> K[Record Payment]
    I -. Optional Payment .-> K
    K -. Retain Current Order Status .-> L[Update Payment Status]

    J --> M{Fully Paid?}
    M -->|No| N[Record Remaining Payment]
    N --> O[Update Payment Status]
    O --> M

    M -->|Yes| P[Release Laundry]
    P --> Q[Generate Customer Receipt]
    Q --> R[Maintain Transaction Records]
    R --> S([Transaction Completed])

    R -. Records Available .-> T[Administrator Reviews Records]
    T --> U[Generate Daily Service Reports]
```

## 13. Scope Consistency

All functional features and business rules shall remain consistent with the approved project scope and the OOPROG21 final project requirements. Additional functionalities shall only be considered when they contribute directly to the system's objectives and remain achievable within the available development time.
