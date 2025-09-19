import javax.swing.*;
import java.awt.*;
import javax.swing.border.EmptyBorder;
import java.util.ArrayList;

// Represents a single food item
class FoodItem {
    int id;
    String name;
    double price;
    String emoji;

    public FoodItem(int id, String name, double price, String emoji) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.emoji = emoji;
    }

    @Override
    public String toString() {
        return emoji + " " + name + " - Rs." + price;
    }
}

// Represents customer details
class Customer {
    String name;
    long contact;

    public Customer(String name, long contact) {
        this.name = name;
        this.contact = contact;
    }
}

// Represents an order
class Order {
    static int orderCounter = 1000;
    int orderId;
    Customer customer;
    double totalPrice;
    int totalItem;
    ArrayList<String> itemsOrdered = new ArrayList<>();

    public Order(Customer customer) {
        this.customer = customer;
        this.orderId = ++orderCounter;
    }

    public void addItem(FoodItem item, int qty) {
        totalPrice += item.price * qty;
        totalItem += qty;
        itemsOrdered.add(item.emoji + " " + item.name + " x " + qty + " = Rs." + (item.price * qty));
    }

    public String getSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append("===== 🧾 ORDER SUMMARY =====\n");
        sb.append("Customer Name: ").append(customer.name).append("\n");
        sb.append("Contact No: ").append(customer.contact).append("\n");
        sb.append("Order ID: ").append(orderId).append("\n\n");
        sb.append("Items Ordered:\n");
        for (String s : itemsOrdered) {
            sb.append("• ").append(s).append("\n");
        }
        sb.append("\nTotal Items: ").append(totalItem);
        sb.append("\nTotal Price: Rs.").append(totalPrice);
        sb.append("\nEstimated Waiting Time: ").append(totalItem * 3).append(" minutes ⏳");
        return sb.toString();
    }
}

// Main GUI class
public class FDS extends JFrame {
    JTextField nameField, contactField;
    JComboBox<FoodItem> menuBox;
    JSpinner quantityJSpinner;
    JTextArea outputArea;
    Order currentOrder;
    FoodItem[] menu;

    public FDS() {
        setTitle("🍔 Food Ordering System");
        setSize(540, 540);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        ((JComponent) getContentPane()).setBorder(new EmptyBorder(10, 10, 10, 10));
        getContentPane().setBackground(new Color(255, 248, 220)); 

        // Title
        JLabel titleLabel = new JLabel("🍔 Welcome to Food Ordering System 🍕", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(Color.DARK_GRAY);
        add(titleLabel, BorderLayout.NORTH);

        // Menu items
        menu = new FoodItem[]{
                new FoodItem(1, "Burger", 120.0, "🍔"),
                new FoodItem(2, "Pizza", 250.0, "🍕"),
                new FoodItem(3, "Pasta", 180.0, "🍝"),
                new FoodItem(4, "Cold Drink", 60.0, "🥤")
        };

        // Customer details panel
        JPanel topPanel = new JPanel(new GridLayout(2, 2, 5, 5));
        topPanel.setBackground(new Color(255, 248, 220));
        topPanel.add(new JLabel("👤 Name:"));
        nameField = new JTextField();
        topPanel.add(nameField);
        topPanel.add(new JLabel("📞 Contact:"));
        contactField = new JTextField();
        topPanel.add(contactField);
        add(topPanel, BorderLayout.BEFORE_FIRST_LINE);

        // Menu + quantity panel
        JPanel centerPanel = new JPanel();
        centerPanel.setBackground(new Color(255, 248, 220));

        menuBox = new JComboBox<>(menu);
        centerPanel.add(new JLabel("🍽 Select Item:"));
        centerPanel.add(menuBox);

        centerPanel.add(new JLabel("🔢 Quantity:"));
        quantityJSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));
        centerPanel.add(quantityJSpinner);

        JButton addButton = createStyledButton("➕ Add Item", new Color(50, 205, 50));
        JButton finishButton = createStyledButton("✅ Finish Order", new Color(255, 140, 0));
        JButton clearButton = createStyledButton("❌ Clear Order", new Color(220, 20, 60));

        centerPanel.add(addButton);
        centerPanel.add(finishButton);
        centerPanel.add(clearButton);

        add(centerPanel, BorderLayout.CENTER);

        // Order summary area
        outputArea = new JTextArea(10, 40);
        outputArea.setEditable(false);
        outputArea.setBackground(Color.WHITE);
        outputArea.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        add(new JScrollPane(outputArea), BorderLayout.SOUTH);

        // Button actions
        addButton.addActionListener(e -> addItemToOrder());
        finishButton.addActionListener(e -> finishOrder());
        clearButton.addActionListener(e -> resetOrder());

        setVisible(true);
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Arial", Font.BOLD, 14));
        btn.setFocusPainted(false);
        return btn;
    }

    private void addItemToOrder() {
        if (currentOrder == null) {
            String name = nameField.getText().trim();
            String contactStr = contactField.getText().trim();

            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "⚠ Name cannot be empty!");
                return;
            }
            if (!contactStr.matches("\\d{10}")) {
                JOptionPane.showMessageDialog(this, "⚠ Enter a valid 10-digit contact number!");
                return;
            }
            long contact = Long.parseLong(contactStr);
            currentOrder = new Order(new Customer(name, contact));
        }

        FoodItem selFoodItem = (FoodItem) menuBox.getSelectedItem();
        int qty = (Integer) quantityJSpinner.getValue();
        currentOrder.addItem(selFoodItem, qty);
        outputArea.setText(currentOrder.getSummary());
    }

    private void finishOrder() {
        if (currentOrder == null) {
            JOptionPane.showMessageDialog(this, "⚠ No item ordered yet!");
            return;
        }
        JOptionPane.showMessageDialog(this, currentOrder.getSummary(), 
                "🎉 Order Completed", JOptionPane.INFORMATION_MESSAGE);
        resetOrder();
    }

    private void resetOrder() {
        outputArea.setText("");
        currentOrder = null;
        nameField.setText("");
        contactField.setText("");
        quantityJSpinner.setValue(1);
    }

    public static void main(String[] args) {
        new FDS();
    }
}
