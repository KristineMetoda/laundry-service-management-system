# Event Handling and Navigation

## Overview

The event-handling and navigation system enables users to interact with the graphical interface and navigate between the different modules of the Laundry Service Management System without restarting the application.

## Class Responsibilities

| Class | Responsibility |
|---|---|
| MainFrame | Initializes application screens and coordinates navigation. |
| ScreenManager | Manages screen registration, switching, replacement, and state preservation using CardLayout. |
| NavigationPanel | Handles sidebar navigation events and highlights the active screen. |
| PlaceholderPanel | Provides interactive temporary screens for modules awaiting integration. |

## Navigation Structure

The application supports navigation between the following sections:

- Dashboard
- Customers
- Laundry Services
- Orders
- Payments
- Reports

All screens are displayed within a single application window. Each screen is registered once to prevent unnecessary panel recreation and preserve temporary interface states.

## Event Handling

The application implements event listeners for the following interactions:

- Sidebar navigation buttons.
- Return to Dashboard buttons.
- Form submission and clearing.
- Search and clear controls.
- Keyboard-based form submission.
- Successful and invalid interaction feedback.

## Interface Integration

The navigation system utilizes the reusable GUI components established during the previous development phase, including UITheme, UIButton, UIForm, UITable, UISearchBar, and UIDialog.

Navigation responsibilities remain separate from business logic and data management.

## Module Integration

Unfinished modules use interactive placeholder screens to demonstrate basic interface functionality. These screens can be replaced with actual module implementations through the replacePage() method in MainFrame.

Placeholder interactions do not create, modify, or delete actual system records.

## Testing Results

| Test | Result |
|---|---|
| Navigation across all application sections | Passed |
| Return to Dashboard functionality | Passed |
| Screen state preservation | Passed |
| Form clearing | Passed |
| Empty-field validation | Passed |
| Successful form interaction | Passed |
| Search and clear interactions | Passed |
| Single-window navigation | Passed |

## Conclusion

The event-handling and navigation system establishes an organized and maintainable foundation for integrating individual application modules while ensuring consistent interface interactions and efficient screen navigation.