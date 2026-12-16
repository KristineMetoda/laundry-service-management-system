# Laundry Service Management System — User Guide

## 1. Introduction

This guide explains how laundry staff and managers can install, launch and operate the Java Swing application. All users share the same interface; no login is required. Records are held in memory and are lost when the application exits. Use fictitious data for demonstrations.

## 2. Requirements and setup

- JDK 17 or newer (Java 17 compatibility); a graphical desktop environment. Windows 10/11 is recommended for these instructions.
- Visual Studio Code and Extension Pack for Java for the IDE method.
- Default window: 1200 × 750; minimum: 950 × 600. Maximize or scroll if necessary.
- No database, external Java library, API key or runtime internet connection is required.

Extract the repository ZIP, then open the folder containing `src`, `docs` and `README.md`. Install a JDK and ensure its `bin` directory is on PATH. In PowerShell, check `java -version` and `javac -version`.

### Run using VS Code

1. Select **File > Open Folder** and open the project root.
2. Install Extension Pack for Java if needed. Allow Java project discovery to finish.
3. Open `src/app/Main.java` and click **Run** above the `main` method. If the Run action is unavailable, use the terminal method below.

### Run using Windows PowerShell

From the project root (including VS Code's integrated PowerShell terminal):

```powershell
javac --release 17 -encoding UTF-8 -d bin (Get-ChildItem -Path src -Recurse -Filter *.java).FullName
if ($LASTEXITCODE -eq 0) { java -cp bin app.Main }
```

The application window is titled **Laundry Service Management System**. Keep the process running while completing transactions.

## 3. Dashboard

![Application screenshot](screenshots/16-dashboard-final.png)

Select **Dashboard** in the navigation menu. Review total orders, pending orders, completed orders, daily revenue and recent orders. Pending includes Received, Washing and Ready for Pickup; completed means Released. Revenue reflects completed payments dated today. Return to Dashboard after transactions to see refreshed figures.

## 4. Customers

![Application screenshot](screenshots/02-customers.png)

1. Select **Customers**, then **Add Customer**.
2. Enter **Full Name**, **Contact Number** and **Address**. Use a contact number with at least seven digits and only permitted phone punctuation.
3. Click **Save**. Note the automatically assigned customer ID.
4. To locate a record, enter a keyword in the search bar and click **Search**; **Clear** resets the search.
5. Select a row and click **Edit** to change its details; click **Save**.
6. To remove an eligible record, select it, click **Delete**, and confirm. Customers with existing orders cannot be deleted.

## 5. Laundry Services

![Application screenshot](screenshots/03-services.png)

1. Select **Laundry Services**, then **Add Service**.
2. Enter **Service Name**, **Rate (PHP, greater than zero)** and **Description**.
3. Select **Category** (Washing, Drying, Ironing, Folding, Wash and Dry, or Other) and **Pricing Type** (Per Kilogram or Per Item).
4. Click **Save**. Rates must be positive with at most two decimal places.
5. Use the search bar and status filter to find services. Select a row and click **Edit** to update it.
6. Select a row and click **Activate / Deactivate**, then confirm to change availability. Inactive services cannot be used for new item-based orders. Existing recorded charges retain their original pricing.

## 6. Orders

### Create Order

![Application screenshot](screenshots/04-create-order.png)

1. Register a customer and an active service first.
2. Select **Orders > Create Order**.
3. Select **Customer** and **Service**.
4. Enter **Item description**, **Quantity (pieces)** and **Weight (kg)** as applicable. Per Kilogram requires positive weight; Per Item requires positive integer quantity. The unused measurement may be left blank.
5. Click **Add Item**. Repeat for additional items. Review the charge and total; select an unsaved item and click **Remove Item** to correct it.
6. Click **Save Order**. Note the assigned order ID from the confirmation. The order begins as Received.

### Manage Orders

![Application screenshot](screenshots/06-manage-orders.png)

1. Open **Manage Orders**. Use the search bar and **All Statuses** filter to locate orders; click **Refresh** if needed.
2. Select a row and click **View Details** to inspect the transaction. The details dialog offers **View Receipt**.
3. Select an order and click the applicable status button: **Mark Washing**, **Mark Ready for Pickup**, then **Mark Released**. Confirm each transition. The button label changes with the selected order.
4. Release is allowed only when fully paid. Statuses cannot be skipped or reversed.

Saved items cannot be edited. Backend deletion and expected completion date changes do not have dedicated controls in this interface.

## 7. Payments and receipts

![Application screenshot](screenshots/09-partial-payment.png)

1. Select **Payments**. Enter **Order ID** and click **Load Order**.
2. Verify the customer/order details and outstanding balance.
3. Enter **Payment Amount** as a positive number with at most two decimal places, without a currency symbol or commas.
4. Select **Payment Method**: Cash, GCash or Bank Transfer. These are manually recorded methods, not online payment integrations.
5. Click **Record Payment** once. Review the updated balance and receipt preview. Close the preview to continue.
6. For an installment, repeat with the remaining amount or a smaller valid amount. Overpayments are rejected. Payment status progresses from Unpaid to Partially Paid to Paid.
7. Click **View Receipt** to generate/view a receipt for the loaded order. Use **Print Receipt** to open the printing workflow or **Close** to dismiss the preview. Physical printing has not been verified.
8. Click **Clear** to reset the payment form. Generating another receipt does not create another payment.

If a receipt fails after payment recording, reload the order and verify the payment history before attempting another payment.

## 8. History

![Application screenshot](screenshots/12-history.png)

1. Select **History**. Click **Refresh History** if necessary.
2. Use the search bar, **Payment:** filter, and **From:** / **To:** date fields. Dates use YYYY-MM-DD; leave blank for all dates.
3. Click **Apply Filters** or **Clear Filters** as needed.
4. Select an order to see its associated payments. Click **View Order Details** or **View Receipt** for more information.
5. Scroll the content area if the tables do not fit the window.

History reflects the current session only; it is not a permanent archive.

## 9. Reports

### Daily Summary

![Application screenshot](screenshots/14-daily-summary.png)

1. Select **Reports > Daily Summary**.
2. Choose a date, or use **Previous**, **Next** or **Today**.
3. Click **View Summary** and review order totals, collected revenue, outstanding balances, status breakdowns and transaction tables.

### Sales & Revenue

![Application screenshot](screenshots/15-sales-revenue.png)

1. Select **Reports > Sales & Revenue**.
2. Use **Today**, **This Week**, **This Month** or **This Year**, or enter **Start Date** and **End Date** in yyyy-MM-dd format and click **Generate Report**.
3. Review the summary cards, charts, daily breakdown and transaction tables. The start date must not follow the end date; custom ranges are limited to five years in the interface.

Sales and order counts are based on order creation dates. Revenue and payment counts are based on completed payment dates. Outstanding balances are current balances of orders created in the selected period, not historical balances as of that date.

## 10. Sample transaction

Use a fresh application session and fictitious demonstration records. Complete all steps on the same day.

| Customer | Contact Number | Address |
|---|---|---|
| Maria Santos | 09000000001 | Sample Address A, Mandaue City |
| James Reyes | 09000000002 | Sample Address B, Lapu-Lapu City |

Create two services:

| Service Name | Category | Pricing Type | Rate | Description |
|---|---|---|---:|---|
| Premium Wash and Dry | Wash and Dry | Per Kilogram | 100 | Wash and dry by weight |
| Express Ironing | Ironing | Per Item | 30 | Ironing by piece |

1. Create Maria's order: description `Mixed laundry`, weight `5`, quantity blank, Premium Wash and Dry. Expected charge: PHP 500.00.
2. Create James's order: description `Shirts`, quantity `10`, weight blank, Express Ironing. Expected charge: PHP 300.00.
3. Load Maria's assigned order ID in Payments. Record PHP 200.00 using Cash. Expected balance: PHP 300.00, Partially Paid.
4. Record PHP 300.00 using GCash for the same order. Expected balance: PHP 0.00, Paid. Review the receipt.
5. In Manage Orders, advance Maria's order through Washing, Ready for Pickup and Released. Leave James's order Received and unpaid.
6. Open History and select Maria's order to inspect the two payments. Open Daily Summary for today and Sales & Revenue using Today.

Expected results (assuming no other transactions):

| Indicator | Expected |
|---|---:|
| Total orders | 2 |
| Pending orders | 1 |
| Completed orders | 1 |
| Total sales | PHP 800.00 |
| Collected revenue | PHP 500.00 |
| Outstanding balance | PHP 300.00 |
| Completed payment transactions | 2 |
| Paid / Unpaid orders | 1 / 1 |

The Step 8 demonstration produced these totals using a mixture of GUI actions and manager API calls; see the [screenshot index](SCREENSHOT_INDEX.md) for capture details. This is not a full manual Windows walkthrough.

## 11. Troubleshooting

| Problem | Recommended action |
|---|---|
| `javac` not recognized | Install a JDK, configure PATH and reopen the terminal. |
| Main class not found | Run compilation from the folder containing `src`; ensure compilation succeeded and use `java -cp bin app.Main`. |
| VS Code shows unresolved Java imports | Open the project root, check the configured JDK and Java extension, then allow indexing to finish. |
| No customer or service available | Register a customer and activate a service; reopen Orders. |
| Invalid item or rate | Check required description, positive measurement for the pricing type, and rate precision. |
| Order cannot be released | Complete the payment and advance statuses sequentially. |
| Payment rejected | Check order ID, outstanding balance, amount precision and payment method. |
| Receipt does not print | Check the system printer and print dialog; do not record another payment to retry printing. |
| Tables or controls are difficult to see | Maximize the window, scroll where available, and use refresh controls. |
| Swing row sorter warning in console | This is a known testing observation; refresh the affected screen and verify the selected record before continuing. |
| Records disappear after closing | Expected behavior of in-memory storage. Do not close the application during a demonstration. |

## 12. Ending a session

Finish reviewing transactions and print required receipts before closing the application. Closing the window ends the session; there is no persistent database or restore function.

## 13. Implementation reference

This guide is based on the repository's `src/app/Main.java`, `src/view` panels and dialogs, `src/model`, `src/manager`, README and existing testing documentation. Compilation was checked with JDK 21 using `--release 17`. Windows/VS Code execution and physical printer output were not independently exercised during this documentation step.

See [technical documentation](TECHNICAL_DOCUMENTATION.md) and [all screenshots](SCREENSHOT_INDEX.md).
