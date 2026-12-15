# System Features and Laundry Business Rules

## 1. System Users

### Laundry Staff
- Register and manage customers.
- Create and process laundry orders.
- Update order status.
- Record customer payments.
- Generate customer receipts.

### Administrator
- Manage laundry services and rates.
- Monitor laundry transactions.
- View daily reports and revenue.
- Manage system records.

## 2. Customer Management
- Each customer must have a unique customer ID.
- Customer name and contact number are required.
- Customer records can be added, viewed, updated, and searched.
- Customers with existing orders must not be deleted if this creates invalid records.

## 3. Laundry Services and Items
- Each service must have a unique service ID.
- Each service must have a name and a positive rate.
- Laundry services may be charged per kilogram or per item.
- Laundry weight and item quantity must be greater than zero.

## 4. Laundry Order Management
- Each order must have a unique order ID.
- Every order must belong to a registered customer.
- Every order must contain at least one valid laundry service.
- The system automatically calculates the total laundry charge.

## 5. Automatic Charge Calculation

Total Charge = Weight or Quantity x Service Rate

For multiple services, the total charge is the sum of all individual service charges.

Example:
- Laundry weight: 5 kg
- Service rate: PHP 30 per kg
- Total charge: PHP 150

## 6. Order Status Workflow

Received -> Washing -> Ready for Pickup -> Released

- Received: Laundry has been accepted.
- Washing: Laundry is being processed.
- Ready for Pickup: Laundry is ready for collection.
- Released: Laundry has been collected.

Invalid status transitions must be prevented.

## 7. Payment Management
- Payments must be associated with existing orders.
- Payment status must be separate from order status.
- Payment status can be Paid or Unpaid.
- Invalid and duplicate payments must be prevented.
- Orders must be fully paid before release.

## 8. Receipts and Transaction History

Receipts must contain:
- Receipt number
- Order ID
- Customer name
- Selected laundry services
- Weight or quantity
- Total charge
- Payment amount
- Payment status
- Transaction date

Transaction history must retain order and payment records.

## 9. Daily Reports
- Total laundry orders
- Completed and pending orders
- Paid and unpaid transactions
- Total collected revenue
- Outstanding balances

## 10. System Workflow
1. Register or select a customer.
2. Select laundry services.
3. Enter laundry weight or quantity.
4. Calculate the total charge.
5. Create the laundry order.
6. Process the laundry.
7. Update the order status.
8. Record and verify payment.
9. Generate the receipt.
10. Release the completed laundry.
11. Generate daily transaction reports.

## 11. Laundry System Workflow Diagram

```mermaid
flowchart TD
A([Start]) --> B[Register or Select Customer]
B --> C[Select Laundry Services]
C --> D[Enter Weight or Quantity]
D --> E[Calculate Total Charge]
E --> F[Create Laundry Order]
F --> G[Received]
G --> H[Washing]
H --> I[Ready for Pickup]
I --> J{Fully Paid?}
J -->|No| K[Record Payment]
K --> J
J -->|Yes| L[Generate Receipt]
L --> M[Release Laundry]
M --> N[Update Transaction Records]
N --> O[Generate Daily Reports]
O --> P([End])
```

