Laundry Service Management System

Introduction

This report presents the testing of the Create, Read, Update, and Delete (CRUD) operations of the Laundry Service Management System. The purpose of the testing is to verify that customer records, laundry services, laundry items, orders, and payment records are properly managed.

The testing also focuses on data accuracy, unique record IDs, search and filtering functions, input validation, and the protection of transaction history.

 System Modules Supporting CRUD Operations

The following modules were identified:
1. Customer Management – manages customer information.
2. Laundry Service Management – manages available laundry services and pricing.
3. Laundry Item Management – manages item descriptions, quantities, weights, and selected services.
4. Laundry Order Management – manages customer orders and order information.
5. Order Status Tracking – manages order status updates and status history.
6. Payment Management – records payments and tracks outstanding balances.
7. Search and Filtering – retrieves records based on keywords, dates, and statuses.
CRUD Testing Results

Module	Operation Tested	Result
Customer	Add customer	Passed
Customer	View and retrieve customers	Passed
Customer	Search customer	Passed
Customer	Update customer	Passed
Customer	Delete customer	Passed
Customer	Protect customers with existing orders	Passed
Customer	GUI integration and navigation	Passed
Laundry Service	Add service	Passed
Laundry Service	View and search services	Passed
Laundry Service	Update service	Passed
Laundry Service	Activate/deactivate service	Passed
Laundry Item	Add item and calculate charges	Passed
Laundry Order	Create and retrieve orders	Passed
Laundry Order	Update order status	Passed
Payment	Record payment	Passed
Payment	Calculate total paid and balance	Passed
Search and Filtering	Search and filter records	Passed

Results for other modules are based on the backend tests previously executed. Customer Management results also include seven user-reported GUI checks and fourteen automated backend checks executed against the uploaded branch with the updated customer management files.

 Detailed Testing

4.1 Customer Management

Customer registration, viewing, searching, and updating were tested. The system successfully stored customer information and retrieved existing records.

Input validation was also implemented to prevent invalid customer IDs, empty names, invalid phone numbers, and missing addresses.

Additional Issue #9 verification:
Test group	Checks	Result
Manual GUI testing	7	Passed (reported by tester)
Automated backend testing	14	Passed
GUI checks covered registration and IDs, viewing, editing, searching by name and ID, deletion, empty-field rejection, and record retention during navigation.

Automated checks covered unique IDs, duplicate ID rejection, invalid phone and update rejection, preservation after invalid updates, protected deletion, retention of protected records, valid updates, order reference preservation, deletion without orders, removal of deleted records, nonexistent customer deletion, ID non-reuse, and null order manager rejection.

Automated test: src/test/CustomerManagementTest.java. All Java sources compiled successfully in the reconstructed project. The order relationship checks used the backend directly; the Order Management GUI was not tested. Future order screens must reuse the shared managers.

Result: Passed in the executed customer tests.

4.2 Laundry Service Management

Testing covered adding, viewing, searching, updating, activating, and deactivating laundry services.

The system validates service names, descriptions, categories, pricing types, and rates. Invalid or non-positive service rates are rejected.

Result: Passed in the executed service tests.

4.3 Laundry Item Management

Laundry item testing covered item descriptions, quantities, weights, selected services, and automatic charge calculations.

The system supports both per-kilogram and per-item pricing. It also prevents invalid quantities, weights, and inactive services.

Result: Passed in the executed laundry item tests.

4.4 Laundry Order Management

Order creation and retrieval were tested. The system associates orders with customers and laundry services. It also calculates order totals and assigns expected completion dates.

Order status updates follow the required sequence:

Received → Washing → Ready for Pickup → Released.

The system also maintains an in-memory status history.

Result: Passed in the executed order tests.

4.5 Payment Management

Payment processing was tested using partial and full payments.

Test scenario:
- Order Total: ₱750.00
- First Payment: ₱300.00
- Remaining Balance: ₱450.00
- Second Payment: ₱450.00
- Final Balance: ₱0.00
The system correctly identified the payment statuses as Partially Paid and Paid. Overpayments were rejected.

Result: Passed in the executed payment tests.

4.6 Search and Filtering

Search functionality was implemented for customers, laundry services, and orders. Filtering supports service status, order status, and order dates.

Result: Backend search and filtering tests passed. GUI table synchronization still requires integration testing.

 ID Generation and Data Validation

The system uses automatic ID generation for customer, service, order, and payment records.

Validation checks were implemented to prevent:
- Duplicate or invalid record IDs.
- Empty required fields.
- Invalid phone numbers.
- Zero or negative quantities and weights.
- Invalid service rates.
- Negative or invalid payment amounts.
- Payments exceeding the outstanding balance.
- Invalid order status transitions.
Data Relationship and Transaction Protection

The system maintains relationships between customers, laundry services, laundry orders, and payments.

Deletion protection is implemented to prevent deleting orders that already have associated payment records.

Laundry service deactivation is supported so that a service can become unavailable without unnecessarily removing its record.

Customer deletion protection and order reference preservation passed the Issue #9 backend tests. Issue #10 verified service deactivation, retention of service records, rejection of inactive services in new orders and items, and preservation of historical charges. Other historical record scenarios remain subject to further testing.

Identified Issues and Recommendations

Identified Issue	Recommendation
GUI and backend integration is not fully verified.	Connect all management screens to the shared backend managers.
Payment records are currently stored in memory.	Implement persistent storage for payment history.
Order status history is stored in memory.	Consider database storage for permanent history.
GUI table updates have not been fully verified.	Test whether updated records immediately appear in the interface.
Service removal uses deactivation.	Retain historical service records and exclude inactive services from new orders.
Duplicate record handling in other modules requires additional testing.	Test duplicate IDs and other duplicate entries explicitly.

Conclusion

The backend CRUD-related functionality of the Laundry Service Management System was tested through the available test classes. Customer management, laundry service management, laundry item calculations, order management, payment processing, search, and filtering tests produced successful results.

Input validation and transaction protection were also implemented to reduce data inconsistencies and prevent invalid operations.

However, additional testing is recommended for GUI integration in other modules, permanent data storage, remaining deletion rules, and synchronization across the user interface.

Overall, the backend has successfully passed the executed tests, while the remaining integration and verification tasks should be completed before final system deployment.
Issue #10 — Laundry Service Management Verification
The user confirmed that ServiceManagementTest.java reported 22 passing checks and that the integrated GUI supports adding, viewing, editing, searching, deactivating, reactivating and validating services. Existing Customers, Payments and History screens were also confirmed working.

The automated checks cover unique IDs, search, invalid rates, required names, rate and pricing-type updates, historical order and item charges, new transaction pricing, invalid update protection, deactivation and reactivation. Rates must be finite and greater than zero under the existing business rules. Service removal retains the record through deactivation rather than permanent deletion.

Result: Passed, as reported by the user. Historical service names remain mutable; the future Order Management GUI must use the shared ServiceManager and available-services list. Table column widths may be improved during GUI polishing. Final merged-branch verification remains pending.