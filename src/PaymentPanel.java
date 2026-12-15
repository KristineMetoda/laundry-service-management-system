package view;

import manager.OrderManager;
import model.LaundryOrder;
import model.Payment;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;

public class PaymentsPanel extends JPanel {

    private final OrderManager orderManager;

    private JTextField orderIdField;
    private JTextField amountField;
    private JComboBox<String> methodBox;

    private JLabel totalLabel;
    private JLabel paidLabel;
    private JLabel balanceLabel;
    private JLabel statusLabel;

    private DefaultTableModel tableModel;
    private JTable paymentTable;

    public PaymentsPanel(OrderManager orderManager) {
        this.orderManager = orderManager;

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 247, 250));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        add(createTopPanel(), BorderLayout.NORTH);
        add(createCenterPanel(), BorderLayout.CENTER);
    }

    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 1));
        panel.setOpaque(false);

        JLabel title = new JLabel("Payment Management");
        title.setFont(new Font("SansSerif", Font.BOLD, 28));

        JLabel subtitle = new JLabel(
                "Record payments and monitor customer balances.");
        subtitle.setForeground(Color.GRAY);

        panel.add(title);
        panel.add(subtitle);

        return panel;
    }

    private JPanel createCenterPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 15));
        panel.setOpaque(false);

        panel.add(createFormPanel(), BorderLayout.NORTH);
        panel.add(createTablePanel(), BorderLayout.CENTER);

        return panel;
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
                "Record Customer Payment"));

        orderIdField = new JTextField();
        amountField = new JTextField();

        methodBox = new JComboBox<>(new String[]{
                "Cash",
                "GCash",
                "Bank Transfer"
        });

        JButton searchButton = new JButton("Load Order");
        JButton paymentButton = new JButton("Record Payment");

        searchButton.addActionListener(e -> loadOrder());
        paymentButton.addActionListener(e -> recordPayment());

        panel.add(new JLabel("Order ID:"));
        panel.add(orderIdField);

        panel.add(new JLabel("Payment Amount:"));
        panel.add(amountField);

        panel.add(new JLabel("Payment Method:"));
        panel.add(methodBox);

        panel.add(searchButton);
        panel.add(paymentButton);

        totalLabel = new JLabel("Total: ₱0.00");
        paidLabel = new JLabel("Paid: ₱0.00");
        balanceLabel = new JLabel("Balance: ₱0.00");
        statusLabel = new JLabel("Status: Unpaid");

        panel.add(totalLabel);
        panel.add(paidLabel);
        panel.add(balanceLabel);
        panel.add(statusLabel);

        return panel;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createTitledBorder(
                "Payment History"));

        tableModel = new DefaultTableModel(
                new String[]{
                        "Payment ID",
                        "Order ID",
                        "Amount",
                        "Method",
                        "Status",
                        "Date"
                }, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        paymentTable = new JTable(tableModel);
        panel.add(new JScrollPane(paymentTable), BorderLayout.CENTER);

        return panel;
    }

    private void loadOrder() {
        try {
            int orderId = Integer.parseInt(
                    orderIdField.getText().trim());

            LaundryOrder order =
                    orderManager.findOrderById(orderId);

            if (order == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Order not found.",
                        "Search Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            refreshOrder(orderId);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid Order ID.");
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void recordPayment() {
        try {
            int orderId = Integer.parseInt(
                    orderIdField.getText().trim());

            double amount = Double.parseDouble(
                    amountField.getText().trim());

            String method =
                    (String) methodBox.getSelectedItem();

            orderManager.recordPayment(orderId, amount, method);

            JOptionPane.showMessageDialog(
                    this,
                    "Payment recorded successfully.");

            amountField.setText("");
            refreshOrder(orderId);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Enter a valid Order ID and payment amount.");
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void refreshOrder(int orderId) {
        LaundryOrder order =
                orderManager.findOrderById(orderId);

        if (order == null) {
            return;
        }

        double total = order.getTotalAmount();
        double paid = orderManager.getTotalPaid(orderId);
        double balance = orderManager.getOutstandingBalance(orderId);
        String status = orderManager.getPaymentStatus(orderId);

        totalLabel.setText(String.format("Total: ₱%.2f", total));
        paidLabel.setText(String.format("Paid: ₱%.2f", paid));
        balanceLabel.setText(
                String.format("Balance: ₱%.2f", balance));
        statusLabel.setText("Status: " + status);

        loadPaymentHistory(orderId);
    }

    private void loadPaymentHistory(int orderId) {
        tableModel.setRowCount(0);

        for (Payment payment :
                orderManager.getPaymentsByOrderId(orderId)) {

            tableModel.addRow(new Object[]{
                    payment.getPaymentId(),
                    payment.getOrderId(),
                    String.format("₱%.2f", payment.getAmount()),
                    payment.getPaymentMethod(),
                    payment.getPaymentStatus(),
                    payment.getPaymentDate().format(
                            DateTimeFormatter.ofPattern(
                                    "yyyy-MM-dd HH:mm"))
            });
        }
    }

    private void showError(Exception ex) {
        JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Payment Error",
                JOptionPane.ERROR_MESSAGE);
    }
}