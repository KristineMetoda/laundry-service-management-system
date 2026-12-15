# System Architecture and Class Design

## 1. Project Overview

The Laundry Service Management System is a Java-based desktop
application designed to manage customer records, laundry services,
orders, payments, receipts, and daily reports.

The system follows object-oriented programming principles to
maintain organized, reusable, and manageable code.

## 2. Proposed System Architecture

The application is divided into three layers:

### 2.1 Presentation Layer
Handles the graphical user interface using Java Swing.
It allows users to interact with the system.

### 2.2 Business Logic Layer
Handles customer management, service management, order processing,
payment processing, and report generation.

### 2.3 Model Layer
Contains the classes representing the system's main entities,
including Customer, LaundryService, LaundryOrder, LaundryItem,
Payment, Receipt, and DailyReport.

## 3. Proposed Java Classes

### 3.1 Customer
Responsibility: Stores customer information.

Attributes:
- customerId: String
- name: String
- phoneNumber: String
- address: String

Methods:
- getName()
- setName()
- getPhoneNumber()
- setPhoneNumber()
- getAddress()
- setAddress()

### 3.2 LaundryService
Responsibility: Stores available laundry services and their rates.

Attributes:
- serviceId: String
- serviceName: String
- description: String
- pricePerUnit: BigDecimal
- pricingUnit: PricingUnit
- available: boolean

Methods:
- calculateCharge()
- getPricePerUnit()
- setPricePerUnit()
- setAvailable()

### 3.3 LaundryOrder
Responsibility: Represents a customer's laundry transaction.

Attributes:
- orderId: String
- customer: Customer
- items: ArrayList<LaundryItem>
- dateReceived: LocalDate
- estimatedCompletionDate: LocalDate
- status: OrderStatus

Methods:
- addItem()
- removeItem()
- getItems()
- calculateTotal()
- updateStatus()

### 3.4 LaundryItem
Responsibility: Represents a laundry service included in an order.

Attributes:
- service: LaundryService
- quantity: BigDecimal
- unitPriceAtOrder: BigDecimal

Methods:
- calculateSubtotal()
- getService()
- getQuantity()

### 3.5 Payment
Responsibility: Records payment information for a laundry order.

Attributes:
- paymentId: String
- amount: BigDecimal
- paymentDate: LocalDateTime
- paymentMethod: String
- status: PaymentStatus

Methods:
- processPayment()
- updatePaymentStatus()
- getAmount()
- getStatus()

### 3.6 Receipt
Responsibility: Stores the information needed to generate a receipt.

Attributes:
- receiptId: String
- order: LaundryOrder
- payment: Payment
- dateIssued: LocalDateTime

Methods:
- generateReceipt()
- getOrder()
- getPayment()

### 3.7 DailyReport
Responsibility: Represents daily transaction and revenue summaries.

Attributes:
- reportDate: LocalDate
- totalOrders: int
- completedOrders: int
- paidOrders: int
- unpaidOrders: int
- totalRevenue: BigDecimal

Methods:
- getTotalOrders()
- getCompletedOrders()
- getTotalRevenue()

## 4. Manager Classes

| Class | Responsibility |
|---|---|
| CustomerManager | Manages customer records. |
| ServiceManager | Manages laundry services. |
| OrderManager | Handles laundry orders and calculations. |
| PaymentManager | Handles payment records and processing. |
| ReportManager | Generates daily reports. |

## 5. Class Relationships

- One Customer can have multiple LaundryOrders.
- One LaundryOrder contains one or more LaundryItems.
- Each LaundryItem references one LaundryService.
- Each LaundryOrder has one Payment record in the proposed initial design.
- A Receipt references its corresponding LaundryOrder and Payment.
- ReportManager uses order and payment records to generate DailyReports.

## 6. Application of OOP Principles

### Encapsulation
All class attributes will be private and accessed through
appropriate public methods.

### Abstraction
Classes expose only the operations necessary for other
parts of the application.

### Inheritance
Inheritance will only be introduced when a meaningful
parent-child relationship is identified.

### Polymorphism
Interfaces may be used for interchangeable operations,
such as different report export formats, if implemented.

## 7. Data Management

ArrayList will be used to manage dynamic collections of records.

- ArrayList<Customer> for customer records.
- ArrayList<LaundryService> for laundry services.
- ArrayList<LaundryOrder> for laundry orders.
- ArrayList<LaundryItem> for items within an order.

ArrayList allows the application to add, retrieve, update,
and remove records dynamically.

## 8. Design Considerations

- Use BigDecimal for monetary calculations.
- Use LocalDate and LocalDateTime for dates.
- Use enums for order, payment, and pricing statuses.
- Keep order status independent from payment status.
- Preserve historical service prices for existing orders.
- Apply input validation and exception handling.
- Separate graphical interface operations from business logic.

## 9. Conclusion

The proposed architecture establishes an organized
object-oriented structure for the Laundry Service Management
System. It provides a foundation for implementing the
application using Java while maintaining clear class
responsibilities and relationships.