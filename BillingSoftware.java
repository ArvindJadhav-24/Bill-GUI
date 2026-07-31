import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.print.PrinterException;

public class BillingSoftware extends JFrame {
    private Bill currentBill;
    private DefaultTableModel tableModel;
    private JTable itemTable;
    
    private JTextField nameField;
    private JTextField priceField;
    private JTextField quantityField;
    
    private JLabel subtotalLabel;
    private JLabel taxLabel;
    private JLabel totalLabel;

    public BillingSoftware() {
        // Assume 5% tax rate
        currentBill = new Bill(0.05);

        setTitle("Billing Software");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());

        // Top Panel: Input Form
        JPanel inputPanel = new JPanel(new FlowLayout());
        inputPanel.add(new JLabel("Item Name:"));
        nameField = new JTextField(10);
        inputPanel.add(nameField);

        inputPanel.add(new JLabel("Price:"));
        priceField = new JTextField(5);
        inputPanel.add(priceField);

        inputPanel.add(new JLabel("Quantity:"));
        quantityField = new JTextField(5);
        inputPanel.add(quantityField);

        JButton addButton = new JButton("Add Item");
        addButton.addActionListener(this::addItem);
        inputPanel.add(addButton);

        JButton removeButton = new JButton("Remove Selected");
        removeButton.addActionListener(this::removeItem);
        inputPanel.add(removeButton);

        add(inputPanel, BorderLayout.NORTH);

        // Center Panel: Table
        String[] columnNames = {"Name", "Price", "Quantity", "Total"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // read-only table
            }
        };
        itemTable = new JTable(tableModel);
        add(new JScrollPane(itemTable), BorderLayout.CENTER);

        // Bottom Panel: Totals and Actions
        JPanel bottomPanel = new JPanel(new BorderLayout());
        
        JPanel totalsPanel = new JPanel(new GridLayout(3, 1));
        subtotalLabel = new JLabel("Subtotal: ₹0.00");
        taxLabel = new JLabel("Tax (5%): ₹0.00");
        totalLabel = new JLabel("Grand Total: ₹0.00");
        totalsPanel.add(subtotalLabel);
        totalsPanel.add(taxLabel);
        totalsPanel.add(totalLabel);
        bottomPanel.add(totalsPanel, BorderLayout.WEST);

        JPanel actionPanel = new JPanel(new FlowLayout());
        JButton previewButton = new JButton("Print Preview");
        previewButton.addActionListener(e -> showPrintPreview());
        actionPanel.add(previewButton);

        JButton printButton = new JButton("Print Bill");
        printButton.addActionListener(e -> printBill());
        actionPanel.add(printButton);

        bottomPanel.add(actionPanel, BorderLayout.EAST);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void addItem(ActionEvent e) {
        try {
            String name = nameField.getText();
            double price = Double.parseDouble(priceField.getText());
            int quantity = Integer.parseInt(quantityField.getText());

            if (name.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Name cannot be empty.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Item item = new Item(name, price, quantity);
            currentBill.addItem(item);
            
            updateTable();
            updateTotals();

            nameField.setText("");
            priceField.setText("");
            quantityField.setText("");
            nameField.requestFocus();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid number format for Price or Quantity.", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void removeItem(ActionEvent e) {
        int selectedRow = itemTable.getSelectedRow();
        if (selectedRow >= 0) {
            currentBill.removeItem(selectedRow);
            updateTable();
            updateTotals();
        } else {
            JOptionPane.showMessageDialog(this, "Please select an item to remove.", "Selection Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void updateTable() {
        tableModel.setRowCount(0); // clear existing
        for (Item item : currentBill.getItems()) {
            Object[] row = {
                item.getName(),
                String.format("₹%.2f", item.getPrice()),
                item.getQuantity(),
                String.format("₹%.2f", item.getTotal())
            };
            tableModel.addRow(row);
        }
    }

    private void updateTotals() {
        subtotalLabel.setText(String.format("Subtotal: ₹%.2f", currentBill.getSubtotal()));
        taxLabel.setText(String.format("Tax (5%%): ₹%.2f", currentBill.getTaxAmount()));
        totalLabel.setText(String.format("Grand Total: ₹%.2f", currentBill.getGrandTotal()));
    }

    private String generateReceiptText() {
        StringBuilder receipt = new StringBuilder();
        receipt.append("=============================================\n");
        receipt.append("               CUSTOMER RECEIPT              \n");
        receipt.append("=============================================\n\n");
        receipt.append(String.format("%-19s %9s %5s %9s\n", "Item", "Price(₹)", "Qty", "Total(₹)"));
        receipt.append("---------------------------------------------\n");
        
        for (Item item : currentBill.getItems()) {
            receipt.append(String.format("%-19s %9.2f %5d %9.2f\n", 
                truncate(item.getName(), 18), item.getPrice(), item.getQuantity(), item.getTotal()));
        }

        receipt.append("---------------------------------------------\n");
        receipt.append(String.format("%-35s %9.2f\n", "Subtotal (₹):", currentBill.getSubtotal()));
        receipt.append(String.format("%-35s %9.2f\n", "Tax 5% (₹):", currentBill.getTaxAmount()));
        receipt.append("=============================================\n");
        receipt.append(String.format("%-35s %9.2f\n", "GRAND TOTAL (₹):", currentBill.getGrandTotal()));
        receipt.append("=============================================\n");
        receipt.append("\n        Thank you for your business!         \n");
        return receipt.toString();
    }

    private String truncate(String str, int len) {
        if (str.length() > len) {
            return str.substring(0, len);
        }
        return str;
    }

    private JTextArea createReceiptArea() {
        JTextArea textArea = new JTextArea();
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        textArea.setEditable(false);
        textArea.setText(generateReceiptText());
        return textArea;
    }

    private void showPrintPreview() {
        if (currentBill.getItems().isEmpty()) {
            JOptionPane.showMessageDialog(this, "No items to print.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        JTextArea receiptArea = createReceiptArea();
        
        JDialog previewDialog = new JDialog(this, "Print Preview", true);
        previewDialog.setSize(400, 500);
        previewDialog.setLocationRelativeTo(this);
        
        previewDialog.add(new JScrollPane(receiptArea), BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel();
        JButton doPrintButton = new JButton("Print");
        doPrintButton.addActionListener(e -> {
            previewDialog.dispose();
            printBill();
        });
        
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> previewDialog.dispose());
        
        buttonPanel.add(doPrintButton);
        buttonPanel.add(closeButton);
        previewDialog.add(buttonPanel, BorderLayout.SOUTH);
        
        previewDialog.setVisible(true);
    }

    private void printBill() {
        if (currentBill.getItems().isEmpty()) {
            JOptionPane.showMessageDialog(this, "No items to print.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JTextArea receiptArea = createReceiptArea();
        try {
            boolean complete = receiptArea.print();
            if (complete) {
                JOptionPane.showMessageDialog(this, "Printing Completed", "Printer", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Printing Cancelled", "Printer", JOptionPane.WARNING_MESSAGE);
            }
        } catch (PrinterException e) {
            JOptionPane.showMessageDialog(this, "Failed to print: " + e.getMessage(), "Printer Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ex) {
                // Ignore failure to set look and feel
            }
            new BillingSoftware().setVisible(true);
        });
    }
}
