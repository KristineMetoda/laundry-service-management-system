# Core Module Integration

## 1. Overview

The Core Module Integration connects the primary functionalities of the Laundry Service Management System into a unified and functional application.

The integration ensures that customer management, laundry service management, item and weight recording, automatic charge calculation, order processing, and order status tracking operate using shared backend managers.

Existing payment management, receipt generation, transaction history, daily transaction summaries, and sales and revenue reporting functionalities are also connected to the integrated workflow.

## 2. Objectives

- Connect registered customers to laundry order creation.
- Integrate available laundry services and corresponding rates into order processing.
- Associate laundry items, quantities, and weights with their respective orders.
- Ensure accurate automatic charge calculation.
- Integrate order management and sequential status tracking.
- Enforce established laundry business rules.
- Synchronize information across related application modules.
- Connect dashboard statistics to actual transaction records.
- Preserve existing functionalities and class responsibilities.
- Verify the complete transaction workflow through automated integration testing.

## 3. Implemented Features

### 3.1 Customer Management Integration

Registered customer records are retrieved from the shared CustomerManager and made available during laundry order creation.

Orders are associated with their corresponding customer records, allowing customer information to be accessed by related transaction modules.

### 3.2 Laundry Service Integration

Available laundry services and their corresponding rates are retrieved from the shared ServiceManager.

Inactive services are excluded from available service selections. Previously recorded laundry charges retain their saved rates when current service rates are modified.

### 3.3 Item and Weight Management Integration

Laundry orders support the recording of multiple laundry items, including their selected services, quantities, weights, and corresponding charges.

Item information is associated with the appropriate laundry order to maintain accurate transaction records.

### 3.4 Automatic Charge Calculation

Laundry charges are automatically calculated according to the selected service pricing type.

Per-kilogram pricing:

Total Charge = Weight × Service Rate

Per-item pricing:

Total Charge = Quantity × Service Rate

The total order amount is calculated by combining the charges of all recorded laundry items.

### 3.5 Order Management Integration

The Orders screen contains two functional sections:

- **Create Order:** Allows users to select customers, select laundry services, record laundry items, calculate charges, and save orders.
- **Manage Orders:** Allows users to review saved orders, search transaction records, filter order statuses, view order details, and manage status transitions.

The existing order creation interface and reusable application components are preserved.

### 3.6 Order Status Tracking

Order status tracking is connected directly to the Order Management interface.

The established order workflow is:

Received → Washing → Ready for Pickup → Released

The system prevents invalid status transitions and requires full payment before an order can be released.

### 3.7 Live Dashboard Integration

The dashboard retrieves actual transaction information instead of displaying hardcoded sample records.

| Dashboard Component | Data Source |
|---|---|
| Total Orders | All saved laundry orders |
| Pending Laundry | Received, Washing, and Ready for Pickup orders |
| Completed Orders | Released laundry orders |
| Daily Revenue | Completed payments collected during the current date |
| Recent Orders | Five most recent saved laundry orders |

The existing dashboard design, color palette, typography, and layout are preserved.

### 3.8 Cross-Module Refresh

Related application screens retrieve updated information from their shared backend managers when they become visible.

This allows customer records, available services, order statuses, payment information, dashboard statistics, transaction history, and financial reports to reflect relevant transaction changes.

### 3.9 Supporting Module Integration

Existing payment management, receipt generation, transaction history, daily transaction summaries, and sales and revenue reporting modules continue to operate using the shared order and payment records.

## 4. System Architecture

The application maintains the separation of model, manager, and view classes.

### Model Layer

The model layer represents customer records, laundry services, laundry items, orders, payments, receipts, and financial reporting information.

### Manager Layer

The manager layer handles record management, business rules, transaction processing, validation, and financial calculations.

### View Layer

The view layer provides the Java Swing graphical interfaces used to interact with the application.

MainFrame initializes and distributes shared manager instances to the appropriate application modules.

This approach prevents unnecessary duplication of transaction records and maintains consistency between related functionalities.

## 5. Class Responsibilities

| Class | Responsibility |
|---|---|
| MainFrame.java | Initializes shared managers and connects application screens. |
| CustomerManager.java | Manages customer records and retrieval. |
| ServiceManager.java | Manages laundry services, rates, and availability. |
| OrderManager.java | Manages laundry orders, payments, status transitions, and business rules. |
| LaundryItem.java | Represents individual laundry items and calculates item charges. |
| LaundryOrder.java | Represents laundry orders and calculates total charges. |
| CustomerPanel.java | Displays and refreshes customer records. |
| ServicePanel.java | Displays and refreshes laundry services and rates. |
| OrderPanel.java | Handles order creation, saved-order management, and status tracking. |
| DashboardPanel.java | Displays live transaction statistics and recent orders. |
| PaymentsPanel.java | Handles payment recording and refreshes payment information. |
| ReceiptManager.java | Generates receipt records from existing transactions. |
| HistoryManager.java | Retrieves order and payment history. |
| DailySummaryManager.java | Calculates daily transaction summaries. |
| SalesRevenueManager.java | Calculates financial reports within selected reporting periods. |
| CoreIntegrationTest.java | Verifies the integrated transaction workflow through automated testing. |

## 6. Integrated System Workflow

1. The user registers a customer through Customer Management.
2. The user creates or selects an available laundry service.
3. The user opens Order Management.
4. The registered customer is selected.
5. Laundry services, items, quantities, and weights are recorded.
6. The system automatically calculates the corresponding laundry charges.
7. The laundry order is saved with an initial Received status.
8. The order progresses to Washing and Ready for Pickup.
9. Customer payments are recorded through Payment Management.
10. The system verifies that the outstanding balance has been fully settled before allowing order release.
11. Receipts and transaction history reflect the corresponding order and payment information.
12. Dashboard statistics and financial reports retrieve updated transaction records.

## 7. Business Rules and Validation

The integration preserves existing validation mechanisms and strengthens order release requirements.

### 7.1 Order Status Rules

| Status Transition | Result |
|---|---|
| Received to Washing | Allowed |
| Washing to Ready for Pickup | Allowed |
| Ready for Pickup to Released with full payment | Allowed |
| Ready for Pickup to Released without payment | Rejected |
| Ready for Pickup to Released with partial payment | Rejected |
| Skipping order statuses | Rejected |
| Reversing order statuses | Rejected |
| Reversing a Released order | Rejected |

Invalid status transitions do not modify the existing order status history.

### 7.2 Transaction Validation

The integrated system maintains validation for:

- Invalid customer and service information.
- Invalid laundry item quantities and weights.
- Unavailable laundry services.
- Invalid order creation.
- Invalid payment amounts.
- Payments exceeding outstanding balances.
- Deletion of orders with associated payment records.
- Deletion of referenced customers through the order-aware deletion method.
- Invalid order status transitions.

### 7.3 Financial Consistency

Order charges and actual payment collections are treated as separate financial values.

Unpaid and partially paid balances are not counted as collected revenue. Existing financial reporting modules retrieve completed payments when calculating actual revenue.

## 8. Sample Integrated Transaction

The following fictitious transaction illustrates the integrated laundry workflow.

### Customer Information

| Field | Information |
|---|---|
| Customer | Sample Customer |
| Transaction | Laundry Service Order |
| Initial Order Status | Received |

### Laundry Item Details

| Service | Quantity or Weight | Rate | Charge |
|---|---|---:|---:|
| Washing | 5 kilograms | PHP 50.00/kg | PHP 250.00 |
| Ironing | 3 items | PHP 30.00/item | PHP 90.00 |
| Total | | | PHP 340.00 |

### Payment Details

| Transaction | Amount |
|---|---:|
| Total Order Amount | PHP 340.00 |
| Initial Payment | PHP 100.00 |
| Remaining Balance | PHP 240.00 |
| Final Payment | PHP 240.00 |
| Total Amount Paid | PHP 340.00 |
| Final Outstanding Balance | PHP 0.00 |

The order cannot be released while the remaining balance is unpaid. After full payment and completion of the required status transitions, the order becomes eligible for release.

## 9. Modified and Added Files

| File | Modification |
|---|---|
| src/view/OrderPanel.java | Integrated saved-order management and status tracking. |
| src/view/DashboardPanel.java | Connected dashboard statistics to actual transaction records. |
| src/view/MainFrame.java | Connected the dashboard to the shared OrderManager. |
| src/manager/OrderManager.java | Enforced full payment before order release. |
| src/view/CustomerPanel.java | Added automatic customer record refresh. |
| src/view/ServicePanel.java | Added automatic service record refresh. |
| src/view/PaymentsPanel.java | Added automatic payment information refresh. |
| src/test/CoreIntegrationTest.java | Added automated end-to-end integration testing. |
| docs/CORE_MODULE_INTEGRATION.md | Added integration documentation. |

Existing class responsibilities, application designs, and unrelated module implementations are preserved.

## 10. Testing Procedures and Results

### 10.1 Compilation

The complete integrated project was successfully compiled using JDK 21 with Java 17 compatibility enabled.

The following PowerShell command can be used to compile the project:

```powershell
javac --release 17 -encoding UTF-8 -d bin (Get-ChildItem -Path src -Recurse -Filter *.java).FullName
```

### 10.2 Core Integration Testing

The CoreIntegrationTest class uses controlled fictitious transaction records to verify the integrated workflow without modifying production data.

Execute the following command after compilation:

```bash
java -cp bin test.CoreIntegrationTest
```

### 10.3 Integration Test Coverage

| Integration Scenario | Result |
|---|---|
| Customer registration and retrieval | Passed |
| Service registration and availability | Passed |
| Laundry item and weight recording | Passed |
| Per-kilogram and per-item charge calculation | Passed |
| Order creation and unique identification | Passed |
| Historical service rate preservation | Passed |
| Invalid order rejection | Passed |
| Sequential order status tracking | Passed |
| Unpaid order release prevention | Passed |
| Partially paid order release prevention | Passed |
| Fully paid order release | Passed |
| Invalid payment rejection | Passed |
| Receipt generation and snapshot preservation | Passed |
| Customer and payment history | Passed |
| Daily transaction summary consistency | Passed |
| Sales and revenue reporting consistency | Passed |
| Dashboard statistics and recent orders | Passed |
| Financial updates across related modules | Passed |

**Core Integration Test Result: 74 passed, 0 failed.**

### 10.4 Regression Testing

Existing automated test suites were executed to verify that the integration changes did not introduce failures in previously tested functionalities.

| Test Suite | Passed | Failed |
|---|---:|---:|
| CustomerManagementTest | 14 | 0 |
| ServiceManagementTest | 22 | 0 |
| LaundryItemManagementTest | 17 | 0 |
| ReceiptTest | 37 | 0 |
| HistoryTest | 66 | 0 |
| DailySummaryTest | 72 | 0 |
| SalesRevenueTest | 123 | 0 |
| CoreIntegrationTest | 74 | 0 |
| **Total** | **425** | **0** |

**Overall Automated Testing Result: ALL TESTS PASSED**

**Automated Test Success Rate: 100%**

All eight automated test suites passed against the uploaded development repository combined with the updated integration files.

### 10.5 Manual GUI Testing

The following scenarios are recommended for comprehensive manual verification:

- Registering customers through the graphical interface.
- Creating and updating laundry services.
- Selecting newly registered customers and services during order creation.
- Recording multiple laundry items.
- Verifying automatically calculated charges.
- Searching and filtering saved orders.
- Updating order statuses through the interface.
- Recording partial and full payments.
- Attempting to release unpaid orders.
- Reviewing generated receipts and transaction history.
- Verifying dashboard and report updates after navigation.

Automated dashboard component checks were successfully performed using headless Swing mode. Comprehensive manual GUI verification remains pending.

## 11. Integration Principles

The implementation follows the established system architecture and development conventions.

- Existing functionalities are reused rather than duplicated.
- Shared manager instances maintain transaction consistency.
- Model, manager, and view responsibilities remain separated.
- Existing graphical interface designs are preserved.
- Business rules are enforced at the appropriate backend level.
- Related application modules retrieve updated transaction information.
- Existing automated test suites are maintained for regression testing.

## 12. Current Limitations

- Comprehensive manual GUI interaction and navigation testing remain pending.
- Automatic screen refresh events require further manual verification.
- Transaction persistence depends on the existing backend implementation.
- Historical customer and service information preservation remains dependent on the existing data models.
- Automated testing verifies the implemented test scenarios but does not guarantee the absence of all possible integration errors.
- Final verification is required after merging the integration branch into the development branch.

## 13. Conclusion

The Core Module Integration connects the primary functionalities of the Laundry Service Management System into a unified transaction workflow. Customer records, laundry services, item information, automatic charge calculations, order processing, and status tracking operate through shared backend managers.

The integration also strengthens business-rule enforcement, connects the dashboard to actual transaction records, and improves information consistency across related application screens.

Successful compilation and 425 passing automated checks demonstrate that the integrated implementation satisfies the tested functional requirements while maintaining compatibility with previously implemented modules. Final manual GUI verification and post-merge testing remain necessary to confirm complete application readiness.