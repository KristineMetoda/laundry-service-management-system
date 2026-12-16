# Implemented System Architecture and Design

## 1. Architecture

This document supplements the original [SYSTEM_ARCHITECTURE.md](SYSTEM_ARCHITECTURE.md) and [UML_CLASS_DIAGRAM.md](UML_CLASS_DIAGRAM.md) without replacing them. It describes the source in the technical-documentation-user-guide branch archive. The application retains the proposed presentation, business logic and model layers, with an application entry point and separate test package. Main starts MainFrame on the Swing event dispatch thread. MainFrame creates shared customer, service, order and receipt managers and registers seven screens with ScreenManager (CardLayout). Report and history managers query the same order manager. Models LaundryOrder and Payment also hold an OrderManager reference for managed transaction validation; thus the layers are not strictly one-directional.

```mermaid
flowchart TD
 A[app.Main] --> F[MainFrame]
 F --> N[NavigationPanel]
 F --> S[ScreenManager]
 S --> P[Seven registered screens]
 P --> M[Business managers]
 F --> M
 M --> D[Model objects and in-memory collections]
 D -. Managed order and payment validation .-> M
 P --> C[Reusable Swing components]
```

## 2. Package structure

| Package | Files | Purpose |
|---|---:|---|
| app | 1 | Startup |
| model | 9 | Entities and report results |
| manager | 7 | Record management and business rules |
| view | 15 | Windows, screens and dialogs |
| view.components | 6 | Reusable interface components |
| test | 11 | Verification, not runtime layer |

## 3. Core domain UML

Selected attributes and operations are shown; constructors, routine accessors and private helpers are omitted for readability. Multiplicities describe registered records unless otherwise noted.

```mermaid
classDiagram
 class Customer {
 -int customerId
 -String name
 -String phoneNumber
 -String address
 +getCustomerId() int
 }
 class LaundryService {
 -int serviceId
 -String serviceName
 -double rate
 -String description
 -Category category
 -PricingType pricingType
 -boolean active
 +getRate() double
 +isActive() boolean
 }
 class LaundryOrder {
 -int orderId
 -Customer customer
 -LaundryService service
 -List~LaundryItem~ items
 -double savedRate
 -LocalDate orderDate
 -LocalDate expectedCompletionDate
 -String status
 +getTotalAmount() double
 +addItem(LaundryItem)
 +lockItems()
 }
 class LaundryItem {
 -String itemDescription
 -int quantity
 -double weight
 -LaundryService service
 -double savedRate
 +calculateCharge() double
 +lock()
 }
 class Payment {
 -int paymentId
 -int orderId
 -double amount
 -String paymentMethod
 -String paymentStatus
 -LocalDateTime paymentDate
 +setPaymentStatus(String)
 }
 class Receipt {
 -String ReceiptId
 -int OrderId
 -List~String~ ServiceDetails
 -List~String~ PaymentDetails
 -double TotalAmount
 -double AmountPaid
 -double RemainingBalance
 +getReceiptId() String
 }
 Customer "1" <-- "0..*" LaundryOrder : customer reference
 LaundryOrder "1" --> "0..*" LaundryItem : item list
 LaundryService "1" <-- "0..*" LaundryItem : service reference
 LaundryService "1" <-- "0..*" LaundryOrder : primary service
 LaundryOrder "1" .. "0..*" Payment : orderId link
 LaundryOrder "1" .. "0..*" Receipt : OrderId snapshot link
```

The item-list creation path requires at least one item, but the legacy weight-based order constructor permits an empty list. Payment links use integer order IDs rather than object references. Receipts store snapshot values and strings, not live order/payment references. The service reference on a multi-item order represents the first item's service. Category and PricingType are nested LaundryService enums.

## 4. Manager and report UML

```mermaid
classDiagram
 class CustomerManager {
 +createCustomer(String,String,String) Customer
 +findCustomerById(int)
 }
 class ServiceManager {
 +addService(String,double,String,Category) LaundryService
 +findServiceById(int)
 }
 class OrderManager {
 +createOrder(Customer,LaundryService,double) LaundryOrder
 +createOrder(Customer,List~LaundryItem~) LaundryOrder
 +updateOrderStatus(int,String) boolean
 +recordPayment(int,double,String) Payment
 +getOutstandingBalance(int) double
 }
 class ReceiptManager {
 +generateReceipt(int) Receipt
 }
 class HistoryManager {
 +getAllOrders() List~LaundryOrder~
 +getAllPayments() List~Payment~
 }
 class DailySummaryManager {
 +generateSummary(LocalDate) DailySummary
 }
 class SalesRevenueManager {
 +generateReport(LocalDate,LocalDate) SalesRevenueReport
 }
 CustomerManager --> Customer : stores
 ServiceManager --> LaundryService : stores
 OrderManager --> LaundryOrder : stores
 OrderManager --> Payment : stores
 OrderManager --> StatusHistoryEntry : stores
 LaundryOrder --> OrderManager : Owner
 Payment --> OrderManager : Owner
 ReceiptManager --> OrderManager
 ReceiptManager --> Receipt : stores
 HistoryManager --> OrderManager
 DailySummaryManager --> OrderManager
 SalesRevenueManager --> OrderManager
 DailySummaryManager ..> DailySummary : creates
 SalesRevenueManager ..> SalesRevenueReport : creates
 DailySummary --> LaundryOrder : list
 DailySummary --> Payment : list
 SalesRevenueReport --> LaundryOrder : list
 SalesRevenueReport --> Payment : list
 SalesRevenueReport --> RevenueSummaryRow : list
```

StatusHistoryEntry is nested in OrderManager. Report lists contain references to records, not independent persisted copies. No separate PaymentManager or ReportManager exists.

## 5. Presentation dependencies

```mermaid
flowchart LR
 F[MainFrame] --> S[ScreenManager]
 F --> N[NavigationPanel]
 S --> D[DashboardPanel]
 S --> C[CustomerPanel]
 S --> L[ServicePanel]
 S --> O[OrderPanel]
 S --> P[PaymentsPanel]
 S --> H[HistoryPanel]
 S --> R[ReportsPanel]
 R --> DS[DailySummaryPanel]
 R --> SR[SalesRevenuePanel]
 D --> OM[OrderManager]
 D --> DM[DailySummaryManager]
 C --> CM[CustomerManager]
 C --> OM
 L --> SM[ServiceManager]
 O --> CM
 O --> SM
 O --> OM
 O --> HM[HistoryManager]
 O --> RM[ReceiptManager]
 P --> OM
 P --> RM
 H --> HM
 H --> RM
 DS --> DM
 SR --> SAM[SalesRevenueManager]
 DM --> OM
 HM --> OM
 RM --> OM
 SAM --> OM
```

MainFrame extends JFrame; screen panels and navigation extend JPanel; OrderDetailsDialog and ReceiptDialog extend JDialog. PlaceholderPanel remains in the source but is not registered by MainFrame. UIButton extends JButton; UIForm, UISearchBar and UITable extend JPanel. UITheme and UIDialog provide shared utilities.

## 6. Order lifecycle

```mermaid
stateDiagram-v2
 [*] --> Received : manager registers order
 Received --> Washing
 Washing --> ReadyForPickup
 ReadyForPickup --> Released : fully paid
 Released --> [*]
 state "Ready for Pickup" as ReadyForPickup
```

OrderManager rejects skipped or backward transitions and requires full payment before release. Payment status is calculated separately as Unpaid, Partially Paid or Paid. Eligible Received orders without registered payments may be deleted; deletion is not a cancellation state.

## 7. Payment and receipt interaction

```mermaid
sequenceDiagram
 actor Staff
 participant P as PaymentsPanel
 participant O as OrderManager
 participant R as ReceiptManager
 participant D as ReceiptDialog
 Staff->>P: Load order and enter amount and method
 P->>O: recordPayment(orderId, amount, method)
 O->>O: Validate and register payment
 alt Accepted
 O-->>P: Payment
 P->>O: Refresh financial details
 P->>R: generateReceipt(orderId)
 R->>O: Read order and payment records
 R-->>P: Receipt snapshot
 P->>D: Display receipt
 else Rejected
 O-->>P: Validation exception
 P-->>Staff: Error message
 end
```

Payment recording is independent of receipt generation; viewing a receipt does not register another payment. The diagrams describe normal paths, not every exception or UI event.

## 8. Design boundaries

The diagrams are editable Mermaid source intended for GitHub Markdown rendering. They summarize the implementation rather than listing every method, nested UI helper or Swing dependency. Original design documents remain unchanged. No source code changes are required.
