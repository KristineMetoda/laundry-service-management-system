# Reusable GUI Components

## Overview

The reusable graphical user interface components of the Laundry Service Management System are designed to maintain visual consistency, reduce code duplication, and simplify the development of individual system modules using Java Swing.

## Component Descriptions

| Component | Description |
|---|---|
| UITheme | Defines shared colors, fonts, dimensions, borders, and spacing. |
| UIButton | Provides styled buttons with primary, secondary, danger, and neutral variations. |
| UIForm | Provides reusable input fields, dropdown menus, text areas, and form controls. |
| UITable | Provides styled tables with record selection, sorting support, and alternating row colors. |
| UISearchBar | Provides reusable search and clear controls with placeholder text. |
| UIDialog | Provides success, information, warning, error, and confirmation dialogs. |

## Design Guidelines

- Maintain the established navy-and-blue color palette.
- Use consistent typography, spacing, and component dimensions.
- Use primary buttons for main actions.
- Use secondary buttons for supporting actions.
- Use danger buttons for destructive actions.
- Use neutral buttons for general controls.
- Display confirmation dialogs before destructive operations.

## Component Integration

All reusable components are located in the `view.components` package and can be imported into individual module classes.

The components are designed for integration into customer management, laundry service management, order management, payment management, and other system modules.

Business logic, record validation, and data processing must remain separate from the reusable interface components.

## Component Testing

The `UIComponentTest.java` class provides an independent testing environment containing fictitious customer, service, order, and payment records.

The testing application demonstrates:

- Adding, editing, and deleting customer and service records.
- Input fields and dropdown menus.
- Required-field and numeric input validation.
- Table selection and record display.
- Ascending, descending, and numeric sorting.
- Search and clear operations.
- Button interaction states.
- Notification and confirmation dialogs.

The testing application uses temporary records for demonstration purposes and does not modify actual system records.

## Maintainability

Centralizing interface components allows future design modifications to be applied consistently across system modules without repeatedly modifying individual interface implementations.