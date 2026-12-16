# System Testing and Bug Fixing

## 1. Overview

Issue #27 verifies the integrated Laundry Service Management System through systematic testing, defect correction, and regression testing. The scope includes customer and service management, laundry items and orders, payments, receipts, history, dashboard navigation, daily transaction summaries, and sales and revenue reporting.

The existing application architecture, graphical design, and teammate contributions are retained. Changes are limited to confirmed defects and the addition of a permanent regression suite.

## 2. Objectives

- Verify application startup, navigation, and essential laundry transactions.
- Test valid, invalid, incomplete, and boundary inputs.
- Identify reproducible interface, calculation, and record integrity defects.
- Correct confirmed defects without disrupting existing functionality.
- Retest corrected behavior and document outstanding limitations.

## 3. Testing Environment and Methodology

| Item | Description |
|---|---|
| Application | Laundry Service Management System (Java Swing) |
| Development branch | `feature/system-testing-bug-fixing` |
| Base branch | `develop` |
| Compilation | OpenJDK 21, Java 17 compatibility (`--release 17`), UTF-8 |
| Automated graphical testing | Linux virtual display (Xvfb) |
| Local verification | Windows, VS Code PowerShell terminal |
| Window dimensions | 1200 × 750 and 950 × 600 pixels |
| Test data | Fictitious customer, service, order, and payment records |

Testing proceeded from baseline compilation and existing test suites to graphical navigation, core module checks, transaction checks, validation and exception checks, targeted corrections, and comprehensive regression testing. The final regression run used the latest supplied local project archive with the corrected LaundryService source and the new regression test.

## 4. Initial Testing Results

| Testing activity | Passed | Failed | Notes |
|---|---:|---:|---|
| Baseline automated suites | 487 | 0 | Nine existing suites |
| GUI navigation | 26 | 0 | Two additional layout defects observed through viewport measurements |
| Additional core checks | 42 | 4 | BUG-27-003 through BUG-27-006 |
| Additional transaction checks | 35 | 3 | BUG-27-007 through BUG-27-009 |
| Additional validation checks | 48 | 3 | BUG-27-010 through BUG-27-012 |

These are separate testing activities, not a cumulative count of unique tests. The existing suites were rerun during multiple phases. The GUI navigation checks passed even though separate viewport inspection revealed two History layout defects.

### 4.1 Functional Coverage

- Customer and service CRUD, search, identifiers, validation, and record protection.
- Laundry item pricing, quantities, weights, active services, and historical rates.
- Order creation, filtering, status transitions, deletion restrictions, and completion dates.
- Installment payments, outstanding balances, payment statuses, receipts, and transaction history.
- Dashboard, daily summary, and sales and revenue reporting consistency.
- Application startup and module navigation at both tested window dimensions.

## 5. Bug Register and Implemented Corrections

Priority definitions: P1 — essential workflow or data integrity defect; P2 — significant validation or calculation defect; P3 — boundary-case reliability defect.

| Bug ID | Priority | Observed defect | Implemented correction | Retest |
|---|---|---|---|---|
| BUG-27-001 | P1 | History payment table viewport collapsed at default window size. | Provide scrollable History content with usable table heights. | Passed |
| BUG-27-002 | P1 | History order and payment table viewports collapsed at minimum window size. | Preserve table heights within scrollable content. | Passed |
| BUG-27-003 | P1 | Processing orders could be deleted. | Restrict deletion to Received orders without recorded payments. | Passed |
| BUG-27-004 | P1 | Released order completion dates could be changed. | Restrict completion date changes for processed or paid orders, including direct model changes. | Passed |
| BUG-27-005 | P1 | A fractional-cent service rate could produce a zero-value order. | Enforce service rate precision and positive billable charges. | Passed |
| BUG-27-006 | P2 | Extremely large charges could silently saturate during rounding. | Use decimal arithmetic and reject unsupported charge values. | Passed |
| BUG-27-007 | P2 | Unknown payment status values were accepted. | Restrict payment statuses to supported values. | Passed |
| BUG-27-008 | P1 | Changing a completed payment to Pending could permit additional payments and subsequent overpayment. | Reserve registered payment amounts when validating new payments. | Passed |
| BUG-27-009 | P3 | Payment ID generation could overflow at the maximum integer value. | Wrap safely to a positive identifier and skip occupied IDs. | Passed |
| BUG-27-010 | P1 | Direct order status changes could bypass managed release rules. | Protect managed status changes and enforce the manager workflow. | Passed |
| BUG-27-011 | P2 | Changing a service identifier could introduce duplicate IDs. | Prevent changes to assigned service identifiers. | Passed |
| BUG-27-012 | P3 | Customer ID generation could overflow at the maximum integer value. | Wrap safely to a positive identifier and skip occupied IDs. | Passed |

All 12 registered defects passed their regression checks. This status refers to the documented reproductions and does not establish that every possible defect has been eliminated.

### 5.1 Graphical Layout Retesting

| Window size | Order viewport before | Payment viewport before | Order viewport after | Payment viewport after |
|---|---:|---:|---:|---:|
| 1200 × 750 | 81 px | 0 px | 240 px | 86 px |
| 950 × 600 | 0 px | 0 px | 240 px | 86 px |

Measurements refer to table viewport heights in the Linux graphical test. The corrected History panel allows scrolling when its content exceeds the available window height.

### 5.2 Transaction Integrity Retesting

The original overpayment reproduction used a 500.00 order with installments of 200.01 and 299.99. Changing the first payment to Pending previously permitted an additional 200.01 payment, producing a collected total of 700.01 when restored to Completed. The corrected validation rejects the additional payment and preserves the correct 500.00 total after restoration.

Normal installment processing, paid order release, receipt snapshots, and revenue reporting remain covered by the existing integration tests.

## 6. Modified Files

| File | Purpose |
|---|---|
| `src/manager/CustomerManager.java` | Safe customer identifier generation |
| `src/manager/OrderManager.java` | Order restrictions, payment reservation, safe payment identifiers, managed status workflow |
| `src/model/LaundryItem.java` | Validated decimal charge calculation |
| `src/model/LaundryOrder.java` | Order integrity, charge validation, protected status and completion date |
| `src/model/LaundryService.java` | Service rate precision and identifier protection |
| `src/model/Payment.java` | Supported payment status validation |
| `src/view/HistoryPanel.java` | Scrollable History layout and usable table viewports |
| `src/test/SystemRegressionTest.java` | New permanent regression suite |
| `docs/SYSTEM_TESTING_AND_BUG_FIXING_REPORT.md` | Consolidated testing documentation |

The nine existing automated test suites were retained without modification for this issue. During local installation, an incorrect LaundryOrder source was found in LaundryService.java. Restoring the correct LaundryService source resolved the compilation error, and the application subsequently launched successfully on Windows.

## 7. Comprehensive Regression Testing

| Test suite | Passed | Failed |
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
| **Total** | **543** | **0** |

The recorded Step 8 execution compiled successfully and all ten automated suites passed. The new suite includes 24 model and transaction checks and 32 graphical checks. The interactive UIComponentTest is not included in the automated total.

### 7.1 Local Windows Verification

The local project was compiled and the permanent regression suite executed through the VS Code PowerShell terminal. The supplied terminal output confirms:

```text
TOTAL: 56 passed, 0 failed
```

All 12 bug reproductions passed, including History viewport checks at both window dimensions. The Windows execution is a separate repeat of the 56-check suite, not 56 additional unique test cases. The nine other suites were verified in the Linux test environment; a separate Windows run of those suites was not recorded.

### 7.2 Reproducing the Regression Test

From the project root in Windows PowerShell:

```powershell
javac --release 17 -encoding UTF-8 -d bin (Get-ChildItem -Path src -Recurse -Filter *.java).FullName; if ($LASTEXITCODE -eq 0) { java -cp bin test.SystemRegressionTest }
```

Run in a graphical desktop environment to exercise the Swing checks. The application window opens and navigates automatically during testing. Expected result: 56 passed, 0 failed. On Linux, a graphical display or Xvfb is required for full graphical coverage.

## 8. Remaining Limitations and Observations

| Observation | Status and implications |
|---|---|
| Swing row sorter warning | Reproduced during History navigation at 950 × 600 on Linux and Windows: `WARNING: row index is bigger than sorter's row count. Most likely this is a wrong sorter usage.` No test failed, but the cause remains uninvestigated. Review sorter and table model refresh sequencing in future maintenance. |
| Graphical coverage | Automated navigation and viewport checks do not establish complete visual quality, accessibility, or behavior at every display scaling setting. |
| Receipt printing | Physical printer output was not independently verified. |
| Interactive UI testing | UIComponentTest was excluded from the automated regression count. |
| History layout | Fixed preferred content heights with scrolling are used rather than a fully adaptive layout. |
| Monetary bounds | The correction enforces two-decimal service rates and a supported charge ceiling of 1,000,000,000,000.00; these are implementation safeguards rather than independently approved business limits. |
| Pending payments | Registered pending amounts reserve payment capacity; a cancellation or refund workflow is not introduced by this issue. |
| Order cancellation | Unpaid Received orders can still be permanently deleted; retained cancellation history is not implemented by this correction. |
| Data persistence | Existing in-memory records are retained; durable storage and restart recovery are outside this issue. |

## 9. Testing Evidence

The report consolidates the recorded outputs from GUI_TEST_RESULTS.txt, CORE_TEST_RESULTS.txt, TRANSACTION_TEST_RESULTS.txt, VALIDATION_TEST_RESULTS.txt, RETEST_RESULTS.txt, REGRESSION_TEST_RESULTS.txt, and the supplied local Windows terminal output. The temporary logs are supporting development evidence, not required runtime files. The permanent reproducible test is located at `src/test/SystemRegressionTest.java`.

## 10. Conclusion

System testing identified 12 reproducible defects involving History layout, order restrictions, payment integrity, charge calculations, and identifier generation. All 12 documented corrections passed regression testing. The ten automated suites recorded 543 passed checks and zero failures, and the permanent regression suite was independently repeated on the local Windows project with 56 passed checks and zero failures.

The tested essential workflows remain functional, and existing teammate test suites are preserved. The remaining Swing warning and other limitations are explicitly recorded for subsequent maintenance. Issue #27 is ready for documentation review and GitHub submission, subject to the team's final review and merge process.
