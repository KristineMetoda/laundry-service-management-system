Laundry Service Management System

Introduction

This report documents the testing of the Laundry Order and Payment Workflow of the Laundry Service Management System. The purpose is to verify that laundry orders are created correctly, service charges are calculated accurately, order statuses are updated properly, and payment transactions correctly reflect the amount paid and remaining balance.

Testing Objectives

The testing aims to:

* Verify laundry order creation using existing customer records.
* Check service selection and laundry item details.
* Validate automatic charge calculations.
* Test orders with multiple laundry items and services.
* Verify order status transitions.
* Test full and partial payment transactions.
* Verify unpaid balances and payment status updates.
* Check invalid payment handling.
* Verify transaction history and financial records.

 Test Scenarios and Results

Test ID	Test Scenario	Expected Result	Backend Result
OP-01	Create order using existing customer	Order is created successfully	Passed
OP-02	Select laundry service	Correct service is assigned	Passed
OP-03	Calculate per-kilo charge	Weight multiplied by service rate	Passed
OP-04	Calculate per-item charge	Quantity multiplied by service rate	Passed
OP-05	Add multiple laundry items	Total reflects all item charges	Passed
OP-06	Update order status	Only valid status transitions are accepted	Passed
OP-07	Record full payment	Balance becomes zero	Passed
OP-08	Check unpaid order	Entire order total remains outstanding	Passed
OP-09	Record partial payment	Remaining balance is recalculated	Passed
OP-10	Attempt overpayment	Transaction is rejected	Passed
OP-11	Check payment status	Correct status is displayed	Passed
OP-12	View payment history	Recorded payments are retrieved	Passed

Note: Results refer to backend functionality tested through Java test classes. GUI receipt display and reporting integration still require verification.

 Charge Calculation Testing

The system supports two pricing methods:

Per-Kilogram Pricing

Formula:

Total Charge = Weight × Service Rate

Example:

* Service: Wash and Dry
* Weight: 2 kg
* Rate: ₱150 per kg
* Total: ₱300

Per-Item Pricing

Formula:

Total Charge = Quantity × Service Rate

Example:

* Service: Ironing
* Quantity: 5 items
* Rate: ₱10 per item
* Total: ₱50

Multiple Service Calculation

Service	Quantity / Weight	Rate	Subtotal
Wash and Dry	2 kg	₱150/kg	₱300
Ironing	5 items	₱10/item	₱50
Folding	3 items	₱5/item	₱15
Total			₱365

The backend calculation test produced a total of ₱365.

Payment Processing Testing

The following scenario was used to test partial and full payments.

Description	Amount
Order Total	₱750.00
Initial Payment	₱0.00
Initial Balance	₱750.00
First Payment	₱300.00
Remaining Balance	₱450.00
Second Payment	₱450.00
Final Balance	₱0.00

Payment Status Results:

* Before payment: Unpaid
* After first payment: Partially Paid
* After second payment: Paid

The system successfully updated the payment status based on the total completed payments.

Invalid Transaction Testing

The following validation scenarios were included:

Invalid Input	Expected System Behavior
Negative payment amount	Reject transaction
Zero payment amount	Reject transaction
Amount greater than remaining balance	Reject overpayment
Invalid order ID	Reject transaction
Unsupported payment method	Reject transaction
Empty payment method	Reject transaction

The backend payment implementation validates payment amounts, order existence, and supported payment methods.

 Order Status Testing

The system supports the following order status sequence:

1. Received
2. Washing
3. Ready for Pickup
4. Released

Invalid status transitions are rejected.

Order status and payment status are handled separately. For example, an order may be marked Ready for Pickup while its payment status remains Unpaid or Partially Paid.

Transaction History and Data Consistency

The system retrieves payments associated with an order and calculates the total amount paid using completed transactions only.
The remaining balance is calculated using:
Remaining Balance = Order Total − Total Paid
The system also prevents deleting orders that have associated payment records to protect transaction information.

Identified Issues and Recommendations

Identified Issue	Recommendation
GUI receipt display has not been verified.	Test receipt information against actual order and payment records.
Financial reports have not been fully integrated and tested.	Connect reports to completed payment transactions.
Payment history is stored in memory.	Implement permanent database storage.
GUI order and payment integration needs verification.	Use a shared OrderManager instance across the modules.
Editing order details after payment needs a clear policy.	Prevent inconsistent balances when changing paid orders.

Conclusion

The backend testing demonstrated that the Laundry Service Management System can create laundry orders, calculate charges using per-kilogram and per-item pricing, manage order statuses, and process full and partial payments.

The payment tests successfully verified unpaid balances, partial payments, completed payments, and overpayment rejection. The system also calculates remaining balances using all completed payments instead of considering only the latest transaction.

Further testing is recommended for GUI integration, receipt generation, financial reports, and permanent transaction storage before final deployment.

Overall, the backend order and payment workflow passed the executed test scenarios, while the remaining interface and reporting functions require additional verification.