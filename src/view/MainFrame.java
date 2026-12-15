package view;

import java.awt.BorderLayout;
import java.awt.Dimension;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import manager.CustomerManager;
import manager.ServiceManager;
import manager.OrderManager;

import view.components.UIDialog;
import view.components.UITheme;

public class MainFrame extends JFrame {

    // APPLICATION COMPONENTS
    private final ScreenManager ScreenController;
    private final NavigationPanel NavigationMenu;

    // SHARED BACKEND MANAGERS
    private final CustomerManager CustomerController;
    private final ServiceManager ServiceController;
    private final OrderManager OrderController;

    // CONSTRUCTOR
    public MainFrame() {

        // WINDOW SETTINGS
        setTitle("Laundry Service Management System");
        setSize(1200, 750);
        setMinimumSize(new Dimension(950, 600));

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        getContentPane().setBackground(
                UITheme.BACKGROUND
        );

        // INITIALIZE SHARED BACKEND MANAGERS
        CustomerController = new CustomerManager();
        ServiceController = new ServiceManager();
        OrderController = new OrderManager();

        // INITIALIZE SCREEN MANAGER
        ScreenController = new ScreenManager();

        // INITIALIZE NAVIGATION MENU
        NavigationMenu = new NavigationPanel(
                this::showPage
        );

        // REGISTER APPLICATION SCREENS
        initializeScreens();

        // ADD APPLICATION COMPONENTS
        add(NavigationMenu, BorderLayout.WEST);
        add(ScreenController, BorderLayout.CENTER);

        // DISPLAY DEFAULT SCREEN
        showPage("Dashboard");
    }

    // INITIALIZE APPLICATION SCREENS
    private void initializeScreens() {

        // DASHBOARD
        ScreenController.registerScreen(
                "Dashboard",
                new DashboardPanel()
        );

        // CUSTOMER MANAGEMENT
        ScreenController.registerScreen(
                "Customers",
                new PlaceholderPanel(
                        "Customers",
                        "Manage customer information and records.",
                        this::showDashboard
                )
        );

        // LAUNDRY SERVICE MANAGEMENT
        ScreenController.registerScreen(
                "Laundry Services",
                new PlaceholderPanel(
                        "Services",
                        "Manage laundry service types and rates.",
                        this::showDashboard
                )
        );

        // ORDER MANAGEMENT
        ScreenController.registerScreen(
                "Orders",
                new PlaceholderPanel(
                        "Orders",
                        "Manage and track laundry orders.",
                        this::showDashboard
                )
        );

        // PAYMENT AND RECEIPT MANAGEMENT
        ScreenController.registerScreen(
                "Payments",
                new PaymentsPanel(OrderController)
        );

        // TRANSACTION HISTORY
        ScreenController.registerScreen(
                "History",
                new HistoryPanel(OrderController)
        );

        // DAILY SUMMARY AND SALES REVENUE REPORTING
        ScreenController.registerScreen(
                "Reports",
                new ReportsPanel(OrderController)
        );
    }

    // DISPLAY SELECTED APPLICATION SCREEN
    public void showPage(String PageName) {

        // SUPPORT ALTERNATIVE SERVICE SCREEN NAME
        if ("Services".equals(PageName)) {

            PageName = "Laundry Services";
        }

        // NAVIGATE TO SELECTED SCREEN
        boolean IsDisplayed =
                ScreenController.showScreen(PageName);

        // HANDLE INVALID NAVIGATION
        if (!IsDisplayed) {

            UIDialog.showError(
                    this,
                    "The selected screen is unavailable."
            );

            return;
        }

        // UPDATE SIDEBAR SELECTION
        NavigationMenu.selectPage(PageName);
    }

    // RETURN TO DASHBOARD
    public void showDashboard() {

        showPage("Dashboard");
    }

    // GET CURRENT APPLICATION SCREEN
    public String getCurrentPage() {

        return ScreenController.getCurrentScreen();
    }

    // REPLACE PLACEHOLDER WITH ACTUAL MODULE
    public void replacePage(
            String PageName,
            JPanel ModulePanel) {

        if ("Services".equals(PageName)) {

            PageName = "Laundry Services";
        }

        ScreenController.replaceScreen(
                PageName,
                ModulePanel
        );
    }

    // GET TOTAL APPLICATION SCREENS
    public int getPageCount() {

        return ScreenController.getScreenCount();
    }

    // GET SHARED CUSTOMER MANAGER
    public CustomerManager getCustomerManager() {

        return this.CustomerController;
    }

    // GET SHARED SERVICE MANAGER
    public ServiceManager getServiceManager() {

        return this.ServiceController;
    }

    // GET SHARED ORDER MANAGER
    public OrderManager getOrderManager() {

        return this.OrderController;
    }

    // APPLICATION LAUNCHER FOR TESTING
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            MainFrame Frame = new MainFrame();

            Frame.setVisible(true);
        });
    }
}