# Laundry Service Management System
## Project Requirements Analysis and Scope Definition

### 1. Project Overview

The Laundry Service Management System is a Java-based desktop application designed to simplify and organize the daily operations of a laundry service business. It provides a centralized platform for managing customer records, laundry services, orders, payments, and transaction reports.

The system aims to reduce manual record-keeping, minimize calculation errors, and improve the efficiency of laundry service operations through a user-friendly graphical interface developed using Java Swing.

### 2. Project Objectives

#### 2.1 General Objective

To develop a functional and user-friendly Laundry Service Management System using Java and Object-Oriented Programming principles that improves the management of customer records, laundry transactions, payments, and daily business operations.

#### 2.2 Specific Objectives

- To provide an organized method of registering and managing customer information.
- To manage laundry service types and their corresponding rates.
- To record laundry orders and automatically calculate service charges based on weight or quantity.
- To monitor laundry orders through defined workflow statuses.
- To record payments and monitor outstanding balances.
- To generate customer receipts and daily service summaries.
- To ensure accurate and reliable transactions through input validation and exception handling.
- To demonstrate the practical application of Object-Oriented Programming concepts through a structured Java application.

### 3. Intended Users

#### 3.1 Laundry Staff

Laundry staff are responsible for handling daily customer transactions, registering customers, creating laundry orders, updating order statuses, recording payments, and generating customer receipts.

#### 3.2 Laundry Owner or Manager

The laundry owner or manager is responsible for overseeing business operations, managing laundry service types and rates, monitoring transactions, reviewing payment records, and generating daily service summaries.

### 4. Project Scope

The system covers the essential operations of a small laundry service business. Its functionalities include the following:

#### 4.1 Customer Management

- Register new customers.
- View and search customer records.
- Update customer information.
- Delete customer records when appropriate and without affecting existing transactions.

#### 4.2 Laundry Service Management

- Add and manage laundry service types.
- Set and update corresponding service rates.
- Specify charging methods based on weight or quantity.
- View available laundry services.
- Prevent modifications or deletions that would invalidate existing transactions.

#### 4.3 Laundry Order Management

- Create laundry orders associated with registered customers.
- Record selected laundry services, weight, or quantity.
- Assign unique order identifiers.
- Automatically calculate total service charges.
- View and search laundry orders.
- Update or cancel eligible orders.

#### 4.4 Order Status Tracking

Monitor and update laundry orders through the following workflow:

Received → Washing → Ready for Pickup → Released

The system shall enforce valid status transitions to maintain an organized and consistent laundry process.

#### 4.5 Payment Management

- Record customer payments.
- Calculate outstanding balances and applicable change.
- Monitor payment statuses.
- Prevent invalid payment transactions.

#### 4.6 Receipt Generation

- Generate and display customer receipts.
- Include customer information, order details, selected services, total charges, payments, and remaining balances when applicable.

#### 4.7 Daily Service Reports

- Generate daily laundry service summaries.
- Display the number of laundry orders and their respective statuses.
- Summarize payments received and outstanding balances for the selected reporting period.

#### 4.8 Graphical User Interface

- Provide a main dashboard with navigation to major system functionalities.
- Display records through organized tables and forms.
- Maintain consistent labels, buttons, layouts, and input formats.
- Provide appropriate success, warning, and error messages.

### 5. System Workflow

1. The laundry staff registers a new customer or selects an existing customer.
2. The staff creates a laundry order by selecting the appropriate services and entering the laundry weight or quantity.
3. The system automatically calculates the total service charge.
4. The laundry order is assigned a unique identifier and marked as Received.
5. The staff updates the order status as the laundry progresses through the workflow.
6. Customer payments are recorded, and the system calculates any remaining balance.
7. The completed laundry order is released according to the established business rules.
8. The system generates a customer receipt and includes the transaction in the appropriate service summary.

### 6. Technical Requirements

The system shall be developed using Java and Java Swing. It shall implement a minimum of five meaningful classes and demonstrate classes, objects, constructors, encapsulation, and methods with clear responsibilities.

ArrayList or arrays shall be used to manage collections of records. Input validation and exception handling shall be implemented to prevent invalid transactions and unexpected program termination. Business logic and graphical interface components shall be separated to improve code organization and maintainability.

GitHub shall be used for version control, collaboration, issue tracking, and monitoring individual member contributions.

### 7. Project Limitations and Constraints

- The system is designed for small-scale laundry service operations.
- The application is limited to desktop-based operations using Java Swing.
- The system does not support online customer registration, online booking, or mobile applications.
- Payment recording is limited to manually entered transactions and does not include integration with online payment gateways.
- The system does not include laundry pickup and delivery tracking.
- The system does not include automated SMS or email notifications.
- Laundry order statuses are updated manually by authorized personnel.
- Advanced accounting, payroll, and inventory management are outside the project scope.
- Database integration is considered an optional enhancement and is subject to the team's available development time and technical capabilities.
- Development is limited by the project schedule, available resources, and the Java programming concepts covered in OOPROG21.

### 8. Expected Outcome

Upon completion, the Laundry Service Management System is expected to provide a reliable, organized, and user-friendly application capable of managing essential laundry service operations. The system shall demonstrate appropriate Object-Oriented Programming practices, accurate business logic, effective input validation, and a functional graphical user interface while satisfying the instructor's final project requirements.

### 9. Project Scope Approval

The proposed project scope shall be reviewed and approved by all group members before proceeding with subsequent development tasks. Any additional functionality shall be evaluated based on its relevance, feasibility, and contribution to the project's objectives.
