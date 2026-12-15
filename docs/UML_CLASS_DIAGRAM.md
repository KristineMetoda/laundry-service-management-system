
classDiagram
    class Customer {
        -String customerId
        -String name
        -String phoneNumber
        -String address
        +getName() String
        +setName(String) void
        +getPhoneNumber() String
        +setPhoneNumber(String) void
    }

    class LaundryService {
        -String serviceId
        -String serviceName
        -String description
        -BigDecimal pricePerUnit
        -PricingUnit pricingUnit
        -boolean available
        +calculateCharge(BigDecimal) BigDecimal
        +setPricePerUnit(BigDecimal) void
    }

    class LaundryOrder {
        -String orderId
        -Customer customer
        -ArrayList~LaundryItem~ items
        -LocalDate dateReceived
        -LocalDate estimatedCompletionDate
        -OrderStatus status
        +addItem(LaundryItem) void
        +removeItem(LaundryItem) void
        +calculateTotal() BigDecimal
        +updateStatus(OrderStatus) void
    }

    class LaundryItem {
        -LaundryService service
        -BigDecimal quantity
        -BigDecimal unitPriceAtOrder
        +calculateSubtotal() BigDecimal
    }

    class Payment {
        -String paymentId
        -BigDecimal amount
        -LocalDateTime paymentDate
        -String paymentMethod
        -PaymentStatus status
        +processPayment() void
        +updatePaymentStatus(PaymentStatus) void
    }

    class Receipt {
        -String receiptId
        -LaundryOrder order
        -Payment payment
        -LocalDateTime dateIssued
        +generateReceipt() void
    }

    class DailyReport {
        -LocalDate reportDate
        -int totalOrders
        -int completedOrders
        -int paidOrders
        -int unpaidOrders
        -BigDecimal totalRevenue
    }

    class CustomerManager {
        -ArrayList~Customer~ customers
        +addCustomer(Customer) void
        +updateCustomer(Customer) void
        +deleteCustomer(String) void
        +findCustomer(String) Customer
    }

    class ServiceManager {
        -ArrayList~LaundryService~ services
        +addService(LaundryService) void
        +updateService(LaundryService) void
        +deleteService(String) void
    }

    class OrderManager {
        -ArrayList~LaundryOrder~ orders
        +createOrder(LaundryOrder) void
        +findOrder(String) LaundryOrder
        +updateOrderStatus(String, OrderStatus) void
    }

    class PaymentManager {
        +processPayment(LaundryOrder, Payment) void
        +findPayment(String) Payment
    }

    class ReportManager {
        +generateDailyReport(LocalDate) DailyReport
        +calculateDailyRevenue(LocalDate) BigDecimal
    }

    class OrderStatus {
        <<enumeration>>
        RECEIVED
        WASHING
        READY_FOR_PICKUP
        RELEASED
    }

    class PaymentStatus {
        <<enumeration>>
        UNPAID
        PAID
    }

    class PricingUnit {
        <<enumeration>>
        PER_KG
        PER_ITEM
    }

    Customer "1" --> "0..*" LaundryOrder : places
    LaundryOrder "1" *-- "1..*" LaundryItem : contains
    LaundryItem "*" --> "1" LaundryService : uses
    LaundryOrder "1" --> "1" Payment : payment
    Receipt --> LaundryOrder : references
    Receipt --> Payment : references

    LaundryOrder --> OrderStatus
    Payment --> PaymentStatus
    LaundryService --> PricingUnit

    CustomerManager ..> Customer : manages
    ServiceManager ..> LaundryService : manages
    OrderManager ..> LaundryOrder : manages
    PaymentManager ..> Payment : manages
    ReportManager ..> DailyReport : generates
    ReportManager ..> LaundryOrder : analyzes
    ReportManager ..> Payment : analyzes