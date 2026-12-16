# Laundry Service Management System — Technical Documentation

## 1. Introduction and overview

Laundry Care is a Java Swing desktop application designed to simplify daily operations of a small laundry service business. It centralizes customer records, services, orders, payments, receipts, history and reporting to reduce manual record-keeping and calculation errors. The application demonstrates object-oriented programming through separate model, manager and presentation packages.

## 2. Objectives and intended users

The general objective is to develop a functional and user-friendly Laundry Service Management System using Java and Object-Oriented Programming principles that improves the management of customer records, laundry transactions, payments, and daily business operations.

Specific objectives are to organize customer information; manage service categories, rates and availability; calculate charges by weight or quantity; track order progress; record partial and full payments; generate receipts and reports; validate transactions; and demonstrate structured OOP implementation.

Laundry staff register customers, create orders, update statuses, record payments and generate receipts. Owners or managers maintain service offerings and review operational and financial results. Both use the same interface; separate authentication and permissions are not implemented. The original [project scope](PROJECT_SCOPE.md) remains the historical requirements reference.

## 3. Scope and implemented modules

| Module | Inputs | Processing and outputs |
|---|---|---|
| Dashboard | Current records | Total, pending and released orders, today's completed-payment revenue, five recent orders. |
| Customers | Name, contact, address, keyword | Register, view, search, edit and delete eligible customers; assign IDs. |
| Laundry Services | Name, rate, description, category, pricing type, availability | Add, edit, search and filter services; activate/deactivate; supply order choices. |
| Orders | Customer, service, description, quantity, weight | Add/remove unsaved items, calculate charges, save orders, search/filter, inspect details and advance status. |
| Payments | Order ID, amount, method | Load order, validate and record installments, update balance/status, generate receipt. |
| Receipts (integrated) | Order ID | Create a uniquely identified snapshot of customer, order, service, payment and balance details; preview and print option. |
| History | Keyword, payment status, dates, selected order | Retrieve and filter orders, show associated payments, totals, details and receipts. |
| Daily Summary (Reports) | Selected date | Order counts/value, collected revenue, outstanding balances, status breakdowns and transaction tables. |
| Sales & Revenue (Reports) | Inclusive date range or preset | Aggregate sales, revenue, balances, payment counts, daily rows, charts and transaction tables. |

The seven navigation screens share transaction data. Receipt generation is not a separate navigation screen. See the [user guide](USER_GUIDE.md) for operational instructions.

![Populated dashboard](screenshots/16-dashboard-final.png)

## 4. Architecture and package organization

The application retains the presentation, business logic and model layers of the original design. `app.Main` starts `MainFrame` using `SwingUtilities.invokeLater`. MainFrame constructs shared customer, service, order and receipt managers; ScreenManager switches registered panels using CardLayout. History and report managers read the shared OrderManager. LaundryOrder and Payment also reference OrderManager for managed validation, so layer dependencies are not strictly one-directional.

| Package | Java files | Role |
|---|---:|---|
| app | 1 | Entry point |
| model | 9 | Entities and report results |
| manager | 7 | Business logic and in-memory record collections |
| view | 15 | Screens, navigation, dialogs |
| view.components | 6 | Reusable Swing components |
| test | 11 | Verification, including one interactive test |
| Total | 49 | |

See [implemented system design](IMPLEMENTED_SYSTEM_DESIGN.md) for the updated domain UML, manager UML, architecture, presentation dependencies, lifecycle and payment sequence diagrams. The original [architecture](SYSTEM_ARCHITECTURE.md) and [UML](UML_CLASS_DIAGRAM.md) are preserved as design history, not authoritative descriptions of the final source.

## 5. Class responsibilities and relationships

| Model | Responsibility |
|---|---|
| Customer | Identification and contact details |
| LaundryService | Category, pricing type, rate, description and availability |
| LaundryOrder | Customer, primary service, items, dates, charges and workflow status |
| LaundryItem | Description, quantity, weight, service and saved pricing |
| Payment | Order ID, amount, method, status and timestamp |
| Receipt | Immutable transaction snapshot |
| DailySummary | Daily operational and financial results |
| SalesRevenueReport | Date-range financial results and detail lists |
| RevenueSummaryRow | One day's financial summary |

| Manager | Responsibility |
|---|---|
| CustomerManager | Customer CRUD, search and identifiers |
| ServiceManager | Service creation, editing, search and availability |
| OrderManager | Orders, payments, balances, workflow and status history |
| ReceiptManager | Receipt snapshot generation and retrieval |
| HistoryManager | Transaction queries, filtering and summaries |
| DailySummaryManager | Daily reporting |
| SalesRevenueManager | Date-range reporting |

MainFrame initializes shared managers; NavigationPanel and ScreenManager coordinate screen switching. DashboardPanel, CustomerPanel, ServicePanel, OrderPanel, PaymentsPanel, HistoryPanel and ReportsPanel implement the seven screens. ReportsPanel hosts DailySummaryPanel and SalesRevenuePanel. ReceiptDialog and OrderDetailsDialog display transaction details; PlaceholderPanel is retained but not registered. UIButton, UIForm, UISearchBar, UITable, UIDialog and UITheme provide reusable interface behavior and styling.

A LaundryOrder references a Customer and a primary LaundryService and contains a list of LaundryItem objects. Each item references its service. Payments and receipts link to orders through integer order IDs, not direct order references. Receipt identifiers are strings. Report lists contain record references; receipt values are snapshots. The item-based creation path requires at least one item, while the legacy weight-based path permits an empty item list.

## 6. OOP and data structures

**Encapsulation:** Payment protects its identity and monetary attributes with private fields and final modifiers. Models and managers expose controlled methods; registered order status changes are checked through OrderManager.

```java
private final int paymentId;
private final int orderId;
private final double amount;
private final String paymentMethod;
private String paymentStatus;
```

**Inheritance:** MainFrame extends JFrame, CustomerPanel extends JPanel and UIButton extends JButton. These specialize Swing behavior rather than introducing an artificial domain hierarchy.

**Polymorphism:** UITable overrides DefaultTableModel.isCellEditable to return false. OrderManager overloads createOrder for weight-based and item-list inputs. Overriding demonstrates runtime dispatch; overloading selects a signature at compile time.

**Abstraction:** Public manager methods hide search, validation and financial calculations from interface components. For example, getOutstandingBalance retrieves the order, subtracts completed payments using BigDecimal and clamps the result to zero. No custom abstract business class is required for this example.

| Structure or type | Purpose |
|---|---|
| ArrayList / List | Dynamic records and report lists |
| HashMap | Screen and navigation lookup |
| HashSet | Duplicate order/payment identifiers and summary dates in SalesRevenueReport |
| LinkedHashSet | Distinct service names in DashboardPanel |
| Arrays | Table columns and interface data |
| BigDecimal | Monetary calculations and precision checks |
| LocalDate / LocalDateTime | Dates, timestamps and reporting periods |
| enum | Service categories, pricing types and button types |

Actual OrderManager excerpt:

```java
private final List<LaundryOrder> orders = new ArrayList<>();
private final List<Payment> payments = new ArrayList<>();
private final List<StatusHistoryEntry> statusHistory = new ArrayList<>();
```

`getAllOrders()` returns `new ArrayList<>(orders)`, protecting the internal list structure but not cloning its contained objects.

## 7. Business rules and validation

| ID | Implemented rule |
|---|---|
| BR-01 | Registered identifiers are positive and unique within their record type. |
| BR-02 | Customers associated with orders cannot be deleted. |
| BR-03 | Inactive services cannot be selected for new item-based orders; service deletion deactivates records. |
| BR-04 | Item charges use saved rate multiplied by weight or quantity; valid charges are positive, rounded to cents and limited to PHP 1 trillion. |
| BR-05 | Saved item pricing is retained and saved items are locked. |
| BR-06 | Orders begin Received and advance through Washing, Ready for Pickup and Released without skipping or reversing. |
| BR-07 | Release requires full payment. |
| BR-08 | Payment amounts must be positive, finite, at most two decimal places and within available payment capacity. |
| BR-09 | Multiple payments are allowed; pending registered amounts reserve capacity. |
| BR-10 | Receipt generation does not record additional payments. |
| BR-11 | Only completed payments count toward collected revenue. |
| BR-12 | Backend deletion and completion-date modification are restricted to eligible Received orders without payments; dedicated GUI controls are absent. |
| BR-13 | Reporting dates must be valid; custom GUI ranges are limited to five years. |
| BR-14 | Records exist in memory during the application session. |

Interface checks cover required fields, numeric input and selections. Models validate contact details, rates, quantities, weights and payment values. Managers enforce record integrity and transaction restrictions. IllegalArgumentException and numeric parsing errors are handled through interface feedback. Monetary operations use BigDecimal for calculations while model attributes and public return values still use double.

## 8. Transaction workflow and integration

CustomerManager and ServiceManager provide order selections. OrderManager registers orders and payments and exposes current balances. ReceiptManager generates snapshots from these records; HistoryManager and report managers query the same data. The dashboard refreshes operational figures. Payment recording is synchronized; the interface also prevents repeated clicks during processing. These are not persistent transaction or payment gateway guarantees.

```mermaid
flowchart TD
 C[Customers] --> O[Orders]
 S[Services] --> O
 O --> M[OrderManager]
 P[Payments] <--> M
 M --> R[Receipts]
 M --> H[History]
 M --> D[Dashboard]
 M --> DS[Daily Summary]
 M --> SR[Sales and Revenue]
```

Sales and order counts use order creation dates. Revenue and payment counts use completed payment dates. Outstanding balances are current balances of orders created in the selected period, not historical as-of balances.

## 9. Demonstration and visual evidence

The Step 8 demonstration uses fictitious customers Maria Santos and James Reyes. Maria's 5 kg Premium Wash and Dry order costs PHP 500; James's 10-piece Express Ironing order costs PHP 300. Maria pays PHP 200 Cash and PHP 300 GCash, then her order is released. James remains Received and unpaid. The resulting two orders total PHP 800 in sales, PHP 500 collected, PHP 300 outstanding and two completed payments.

![Order creation](screenshots/04-create-order.png)

![Transaction history](screenshots/12-history.png)

![Sales and revenue](screenshots/15-sales-revenue.png)

See [all 18 actual screenshots](SCREENSHOT_INDEX.md). Capture used a virtual Linux display and a mixture of GUI actions and manager APIs, not a complete manual Windows walkthrough.

## 10. Installation and verification

Use JDK 17 or newer and a graphical desktop. No external Java libraries or database are required. Open the project root in VS Code with Extension Pack for Java, then run `src/app/Main.java`, or follow the PowerShell commands in the [user guide](USER_GUIDE.md).

The final documentation review compiled the uploaded source with `javac --release 17 -encoding UTF-8` and reran all ten automated suites in a Linux graphical environment.

| Suite | Passed | Failed |
|---|---:|---:|
| CustomerManagementTest | 14 | 0 |
| ServiceManagementTest | 22 | 0 |
| LaundryItemManagementTest | 17 | 0 |
| ReceiptTest | 37 | 0 |
| HistoryTest | 66 | 0 |
| DailySummaryTest | 72 | 0 |
| SalesRevenueTest | 123 | 0 |
| CoreIntegrationTest | 74 | 0 |
| TransactionIntegrationTest | 62 | 0 |
| SystemRegressionTest | 56 | 0 |
| Total | 543 | 0 |

All ten processes exited successfully. UIComponentTest is interactive and excluded. The earlier [testing report](SYSTEM_TESTING_AND_BUG_FIXING_REPORT.md) records the 12 corrected defects and separate Windows regression verification. A Swing row sorter warning remains reproducible and is not resolved by this documentation issue.

## 11. Limitations and future improvements

The desktop application is intended for small-scale operations. Data is lost on exit; there is no persistent database, login, role-based access, online booking, mobile access, payment gateway, pickup/delivery tracking, automated notifications, payroll or inventory system. Order statuses are manually updated. Permanent deletion of eligible orders does not retain cancellation history; refund and pending-payment cancellation workflows are absent. Historical rates are saved, but shared customer/service references are not complete immutable historical records. Physical printing remains unverified. The History layout uses scrolling and fixed preferred content heights, and the row sorter warning warrants investigation.

Future work may include durable storage and recovery, authentication, immutable transaction history, cancellation/refund workflows, improved adaptive layouts and accessibility, printer verification, and investigation of table sorter refresh behavior. These are proposals, not implemented features.

## 12. Supporting references

- [Original scope](PROJECT_SCOPE.md) and [business rules](BUSINESS_RULES.md)
- [Implemented design and UML](IMPLEMENTED_SYSTEM_DESIGN.md)
- [User guide](USER_GUIDE.md) and [visual documentation](SCREENSHOT_INDEX.md)
- [Core integration](CORE_MODULE_INTEGRATION.md) and [transaction integration](TRANSACTION_MODULE_INTEGRATION.md)
- [System testing and bug fixing](SYSTEM_TESTING_AND_BUG_FIXING_REPORT.md)
- [Final project review](FINAL_PROJECT_REVIEW_REPORT.md) and [demonstration report](FINAL_SYSTEM_DEMONSTRATION_REPORT.md)

This documentation supplements the original teammate-authored development records. The final implementation is the authoritative reference where historical plans differ from the source.
