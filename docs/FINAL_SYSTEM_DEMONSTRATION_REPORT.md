Introduction

The final system demonstration and project presentation aim to showcase the features, workflow, technical implementation, and overall functionality of the Laundry Service Management System.

The presentation will explain how the system manages customers, laundry services, orders, order statuses, payments, and financial information.

Major Features to Demonstrate

The following features are included in the demonstration plan:

1. Customer Registration and Management
2. Laundry Service Management
3. Laundry Item and Weight Management
4. Automatic Laundry Charge Calculation
5. Laundry Order Management
6. Order Status Tracking
7. Payment Processing
8. Partial and Full Payment Support
9. Outstanding Balance Tracking
10. Search and Filtering
11. Payment History and Financial Records
12. Dashboard and Reports

System Demonstration Sequence

The demonstration will follow this sequence:

Step	Demonstration Activity
1	Start the Laundry Service Management System.
2	Display the main dashboard.
3	Register a new customer.
4	Display available laundry services and rates.
5	Create a laundry order using the registered customer.
6	Add laundry items, quantities, and weights.
7	Show the automatically calculated order total.
8	Update the laundry order status.
9	Record a customer payment.
10	Show the remaining balance and payment status.
11	Display payment history and available reports.

Receipt generation and daily revenue reports should only be demonstrated if these features are completed and working in the application.

Sample Demonstration Data

Sample Customer

Field	Sample Information
Customer ID	Automatically Generated
Name	Juan Dela Cruz
Phone	09123456789
Address	Lapu-Lapu City

Sample Laundry Services

Service	Pricing Type	Rate
Washing	Per Kilogram	₱80/kg
Drying	Per Kilogram	₱50/kg
Ironing	Per Item	₱10/item
Folding	Per Item	₱5/item
Wash and Dry	Per Kilogram	₱150/kg

Sample rates are for demonstration and should follow the team’s approved pricing rules.

Sample Order Calculation

Service	Quantity / Weight	Rate	Total
Wash and Dry	2 kg	₱150/kg	₱300
Ironing	5 items	₱10/item	₱50
Folding	3 items	₱5/item	₱15
Grand Total			₱365

Payment Demonstration

A sample payment scenario will demonstrate how the system handles partial and full payments.

Transaction	Amount
Order Total	₱750
First Payment	₱300
Remaining Balance	₱450
Second Payment	₱450
Final Balance	₱0

Payment statuses:

* Unpaid – No payment has been recorded.
* Partially Paid – The customer has paid only part of the total.
* Paid – The full order amount has been paid.

Project Overview and Objectives

Project Overview

The Laundry Service Management System is a Java-based application designed to help laundry businesses organize customer information, laundry services, orders, and payment transactions.

Objectives

* Organize customer records.
* Manage laundry services and pricing.
* Automate laundry charge calculations.
* Track laundry order progress.
* Process customer payments.
* Monitor outstanding balances.
* Improve the accuracy and organization of business records.

Project Scope

The system focuses on the following operations:

* Customer information management.
* Laundry service management.
* Laundry item and weight management.
* Order creation and tracking.
* Automatic charge calculation.
* Payment processing and balance monitoring.
* Search and filtering of records.

Advanced features such as permanent database storage, automated receipt generation, and complete financial reporting should be identified according to their actual implementation status.

Technical Implementation

Programming Language: Java

GUI Technology: Java Swing

Project Structure:

* model – Contains the system’s data classes, including Customer, LaundryService, LaundryItem, LaundryOrder, and Payment.
* manager – Handles business logic and record management through CustomerManager, ServiceManager, and OrderManager.
* view – Contains the graphical user interface, navigation, dashboard, and reusable GUI components.
* docs – Contains project documentation, diagrams, and testing reports.

Object-Oriented Programming Concepts

The project applies the following OOP concepts:

Encapsulation

Data fields are protected using private access modifiers and accessed through methods such as getters and setters.

Abstraction

Manager classes provide methods that simplify operations such as registering customers, creating orders, and recording payments.

Inheritance

Java Swing classes are extended to create customized application windows and panels.

Polymorphism

Method overriding is used to customize inherited behavior, such as making table model cells non-editable.

 Data Structures Used

The system uses Java data structures to organize and manage records.

* ArrayList – Stores customers, laundry services, orders, and payment records.
* List – Provides an interface for managing collections.
* DefaultTableModel – Organizes information displayed in GUI tables.
* Enums – Represents fixed categories, pricing types, and order-related values.

Team Presentation Responsibilities

The following is a suggested distribution. Replace the role labels with the actual names of the team members.

Team Member	Responsibility
Member 1	Project introduction, objectives, and scope
Member 2	Backend implementation, business logic, and calculations
Member 3	Customer and laundry service demonstration
Member 4	Order management, payment processing, and final demonstration

Each member should understand their assigned module and be prepared to answer questions about its implementation.

Possible Evaluator Questions

Q1: What is the main purpose of the system?

The system helps laundry businesses manage customers, services, orders, and payments in an organized way.

Q2: How are laundry charges calculated?

The system supports per-kilogram and per-item pricing. It multiplies the corresponding weight or quantity by the service rate.

Q3: Does the system support partial payments?

Yes. Customers can make partial payments, and the system updates the remaining balance and payment status.

Q4: How does the system track laundry orders?

It uses order statuses such as Received, Washing, Ready for Pickup, and Released.

Q5: What happens when a customer makes an overpayment?

The system rejects a payment that exceeds the outstanding balance.

Q6: What OOP concepts are applied?

The project uses encapsulation, abstraction, inheritance, and polymorphism.

Q7: What are the limitations of the system?

Some features may require further integration, particularly permanent data storage, receipt generation, and financial reporting.

Final Demonstration Checklist

* [ ]	Application starts successfully.
* [ ]	Dashboard displays correctly.
* [ ]	Customer registration works.
* [ ]	Laundry services are displayed correctly.
* [ ]	Laundry orders can be created.
* [ ]	Automatic charge calculations are accurate.
* [ ]	Order status updates work.
* [ ]	Full and partial payments work.
* [ ]	Remaining balances are correct.
* [ ]	Payment history is accessible.
* [ ]	Receipts and reports are tested if implemented.
* [ ]	System screenshots and diagrams are prepared.
* [ ]	Presentation slides are ready.
* [ ]	All team members know their responsibilities.
* [ ]	Backup copy of the project is prepared.

Conclusion

The final demonstration will present the Laundry Service Management System as a solution for organizing laundry business operations. It will highlight the system’s customer management, service management, order processing, automatic charge calculation, status tracking, and payment processing capabilities.

Through a structured presentation and demonstration, the team can explain the system’s objectives, technical implementation, OOP concepts, data structures, and actual functionality.

The application should undergo a final verification before the project evaluation to ensure that all demonstrated features work correctly.
