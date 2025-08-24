import java.io.*;
import java.util.Scanner;
import java.util.regex.Pattern;

class Customer {
    private String id, name, email, password;

    public Customer(String id, String name, String email, String password) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public boolean checkPassword(String pw) {
        return password.equals(pw);
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public static Customer fromString(String line) {
        String[] parts = line.split(",", 4);
        return (parts.length == 4) ? new Customer(parts[0], parts[1], parts[2], parts[3]) : null;
    }

    public String toString() {
        return id + "," + name + "," + email + "," + password;
    }
}

class Product {
    private String productId;
    private String name;
    private double price;
    private int stock;

    public Product(String productId, String name, double price, int stock) {
        this.productId = productId;
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    public String getProductId() {
        return productId;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }

    public void decreaseStock(int quantity) {
        this.stock -= quantity;
    }

    public void increaseStock(int quantity) {
        this.stock += quantity;
    }

    @Override
    public String toString() {
        return productId + "," + name + "," + price + "," + stock;
    }

    public static Product fromString(String line) { // This method converts a line from the product file into a Product
                                                    // object
        String[] parts = line.split(",", 4);
        if (parts.length == 4) {
            return new Product(parts[0], parts[1], Double.parseDouble(parts[2]), Integer.parseInt(parts[3]));
        }
        return null;
    }
}

class Order {

    private String customerId;
    private String productId;
    private String productName;
    private double price;
    private int quantity;

    public Order(String customerId, String productId, String productName, double price, int quantity) {// Constructor
                                                                                                       // for Order
                                                                                                       // class
        this.customerId = customerId;
        this.productId = productId;
        this.productName = productName;
        this.price = price;
        this.quantity = quantity;
    }

    public String getCustomerId() {
        return customerId;
    }

    @Override
    public String toString() {
        return customerId + "," + productId + "," + productName + "," + price + "," + quantity;
    }

    public static Order fromString(String line) {
        String[] parts = line.split(",", 5);
        if (parts.length == 5) {
            return new Order(parts[0], parts[1], parts[2], Double.parseDouble(parts[3]), Integer.parseInt(parts[4]));
        }
        return null;
    }
}

public class FinalProjectCC104 {
    private static final String CUSTOMER_FILE = "C:\\Users\\Kent Louie Gabriel\\Desktop\\PROJECT_FOR_CC104\\customers.txt";
    private static final String PRODUCT_FILE = "C:\\Users\\Kent Louie Gabriel\\Desktop\\PROJECT_FOR_CC104\\product.txt";
    private static final String ORDER_FILE = "C:\\Users\\Kent Louie Gabriel\\Desktop\\PROJECT_FOR_CC104\\orders.txt";

    private static final Scanner scanner = new Scanner(System.in);
    private static Customer[] customers = new Customer[100];//
    private static Product[] products = new Product[100];
    private static Order[] orders = new Order[100];
    private static Product[] cart = new Product[100];
    private static int[] cartQuantities = new int[100]; // To track quantities of each item in the cart
    private static Customer loggedInCustomer = null;
    private static int customerCount = 0, productCount = 0, orderCount = 0, cartCount = 0;

    public static void main(String[] args) {
        loadCustomers();
        loadProducts();
        loadOrders();

        while (true) {
            if (loggedInCustomer == null) {
                System.out.println("\n1. Register\n2. Login\n3. Exit");
                System.out.print("Choose: ");
                switch (scanner.nextLine()) {
                    case "1":
                        register();
                        break;
                    case "2":
                        login();
                        break;
                    case "3":
                        System.out.println("Goodbye!");
                        return;
                    default:
                        System.out.println("Invalid.");
                }
            } else {
                showCustomerMenu();
            }
        }
    }

    private static void register() {
        System.out.print("\nEnter ID: ");
        String id = scanner.nextLine().trim();
        if (findCustomerById(id) != null) {
            System.out.println("ID exists.");
            return;
        }

        System.out.print("Enter name: ");
        String name = scanner.nextLine().trim();
        String email = promptEmail();
        if (email == null) {
            System.out.println("Returning to main menu...");
            return;
        }
        String password = promptPassword();
        if (password == null) {
            System.out.println("Returning to main menu...");
            return;
        }

        Customer c = new Customer(id, name, email, password);
        customers[customerCount++] = c;
        saveCustomer(c);
        System.out.println("Registered successfully!");
    }

    private static void login() {
        System.out.print("\nID: ");
        String id = scanner.nextLine().trim();
        System.out.print("Password: ");
        String pw = scanner.nextLine();
        Customer c = findCustomerById(id);
        if (c != null && c.checkPassword(pw)) {
            loggedInCustomer = c;
            System.out.println("Welcome, " + c.getName() + "!");
        } else {
            System.out.println("Log in Failed.");
        }
    }

    private static void showCustomerMenu() {
        while (true) {
            System.out.println(
                    "\n1. View Products\n2. View Cart\n3. Place Order\n4. Order History\n5. Edit Account\n6. Logout");
            System.out.print("Choose: ");
            switch (scanner.nextLine()) {
                case "1":
                    viewProducts();
                    break;
                case "2":
                    viewCart();
                    break;
                case "3":
                    placeOrder();
                    break;
                case "4":
                    viewOrderHistory();
                    break;
                case "5":
                    editAccount();
                    break;
                case "6":
                    loggedInCustomer = null;
                    return;
                default:
                    System.out.println("Invalid.");
            }
        }
    }

    private static void viewProducts() {
        System.out.println("\n--- Available Products ---");
        if (productCount == 0) {
            System.out.println("No products available.");
        } else {
            for (int i = 0; i < productCount; i++) {
                Product p = products[i];
                System.out.println(p.getProductId() + ": " + p.getName() + " - $" + p.getPrice() + " (Stock: "
                        + p.getStock() + ")");
            }

            System.out.print("\nEnter Product ID to Add to Cart: ");
            String productId = scanner.nextLine().trim();
            Product product = findProductById(productId);
            if (product != null) {
                System.out.print("Enter quantity: ");
                int quantity = scanner.nextInt();
                scanner.nextLine(); // Consume the newline

                if (quantity > 0 && quantity <= product.getStock()) {
                    boolean exists = false;
                    // Check if product already exists in cart
                    for (int i = 0; i < cartCount; i++) {
                        if (cart[i].getProductId().equals(productId)) {
                            cartQuantities[i] += quantity; // Update quantity if already in cart
                            exists = true;
                            break;
                        }
                    }

                    if (!exists) {
                        cart[cartCount] = product; // Add new product to cart
                        cartQuantities[cartCount] = quantity;
                        cartCount++;
                    }

                    System.out.println(
                            "âœ… " + quantity + " " + product.getName() + (quantity > 1 ? "s" : "")
                                    + " added to cart.");
                } else {
                    System.out.println("âŒ Invalid quantity. Not enough stock.");
                }
            } else {
                System.out.println("âŒ Product not found.");
            }
        }
    }

    private static void viewCart() {
        System.out.println("\n--- Your Cart ---");

        if (cartCount == 0) {
            System.out.println("ðŸ›’ Your cart is empty.");
            return;
        }

        double total = 0;
        for (int i = 0; i < cartCount; i++) {
            Product p = cart[i];
            int quantity = cartQuantities[i];
            double subtotal = p.getPrice() * quantity;
            total += subtotal;
            System.out.println(p.getProductId() + ": " + p.getName() + " x " + quantity + " = $" + subtotal);
        }

        System.out.println("Total: $" + total);

        // Adding remove and clear options
        System.out.println("\nOptions: ");
        System.out.println("1. Remove Item from Cart");
        System.out.println("2. Clear Cart");
        System.out.println("3. Go Back");
        System.out.print("Choose: ");
        String option = scanner.nextLine().trim();

        switch (option) {
            case "1":
                removeItemFromCart();
                break;
            case "2":
                clearCart();
                break;
            case "3":
                break;
            default:
                System.out.println("Invalid option.");
        }
    }

    private static void removeItemFromCart() {
        System.out.print("\nEnter the Product ID to remove: ");
        String productId = scanner.nextLine().trim();
        boolean found = false;

        for (int i = 0; i < cartCount; i++) {
            if (cart[i].getProductId().equals(productId)) {
                String productName = cart[i].getName(); // Cache before potential null access

                System.out.print("Enter quantity to remove (max " + cartQuantities[i] + "): ");
                int quantityToRemove;
                try {
                    quantityToRemove = Integer.parseInt(scanner.nextLine().trim()); // Parse input to int
                    if (quantityToRemove > 0 && quantityToRemove <= cartQuantities[i]) { // Validate quantity
                        cartQuantities[i] -= quantityToRemove; // Decrease quantity in cart

                        if (cartQuantities[i] == 0) {
                            // Shift elements left to remove from array
                            for (int j = i; j < cartCount - 1; j++) {
                                cart[j] = cart[j + 1];
                                cartQuantities[j] = cartQuantities[j + 1];
                            }
                            cartCount--;
                        }

                        found = true;
                        System.out.println("âœ… Removed " + quantityToRemove + " " + productName
                                + (quantityToRemove > 1 ? "s" : "") + " from cart.");
                    } else {
                        System.out.println("âŒ Invalid quantity to remove.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("âŒ Invalid input. Please enter a valid number.");
                }
                break;
            }
        }

        if (!found) {
            System.out.println("âŒ Product not found in cart.");
        }
    }

    private static void clearCart() {
        cartCount = 0;
        System.out.println("âœ… Cart cleared.");
    }

    private static void placeOrder() {
        if (cartCount == 0) {
            System.out.println("âŒ Your cart is empty.");
            return;
        }

        System.out.print("Enter payment option (1 for Credit Card, 2 for GCash): ");
        String paymentOption = scanner.nextLine().trim();

        double totalAmount = 0;
        for (int i = 0; i < cartCount; i++) {
            totalAmount += cart[i].getPrice() * cartQuantities[i];
        }

        boolean paymentSuccess = false;
        if (paymentOption.equals("1")) {
            System.out.print("Enter Credit Card Number: ");
            String cardNumber = scanner.nextLine().trim();
            System.out.print("Enter CVV: ");
            String cvv = scanner.nextLine().trim();

            paymentSuccess = processCreditCardPayment(cardNumber, cvv, totalAmount);
        } else if (paymentOption.equals("2")) {
            System.out.print("Enter GCash Number: ");
            String gcashNumber = scanner.nextLine().trim();
            paymentSuccess = processGCashPayment(gcashNumber, totalAmount);
        } else {
            System.out.println("Invalid payment option.");
            return;
        }

        if (paymentSuccess) {
            // Create and save an order for each item in the cart
            for (int i = 0; i < cartCount; i++) {
                Product p = cart[i];
                int quantity = cartQuantities[i];
                Order order = new Order(loggedInCustomer.getId(), p.getProductId(), p.getName(), p.getPrice(),
                        quantity);
                orders[orderCount++] = order; // Add the order to the orders array
                saveOrder(order); // Save order to orders.txt
                p.decreaseStock(quantity); // Decrease stock after purchase
            }
            saveAllProducts(); // Save updated product stock to file
            clearCart(); // Clear the cart after placing the order
            System.out.println("âœ… Order placed successfully!");
        } else {
            System.out.println("âŒ Payment failed.");
        }
    }

    private static void viewOrderHistory() {
        System.out.println("\n--- Your Order History ---");

        for (int i = 0; i < orderCount; i++) {
            Order order = orders[i];
            if (order.getCustomerId().equals(loggedInCustomer.getId())) {
                System.out.println(order);
            }

        }
    }

    private static void editAccount() {
        System.out.println("\nEdit Account Details: ");
        System.out.println("1. Change Name");
        System.out.println("2. Change Email");
        System.out.println("3. Change Password");
        System.out.print("Choose: ");
        String option = scanner.nextLine().trim();

        switch (option) {
            case "1":
                System.out.print("Enter new name: ");
                loggedInCustomer.setName(scanner.nextLine().trim());
                System.out.println("Name updated.");
                break;
            case "2":
                System.out.print("Enter new email: ");
                loggedInCustomer.setEmail(scanner.nextLine().trim());
                System.out.println("Email updated.");
                break;
            case "3":
                System.out.print("Enter new password: ");
                loggedInCustomer.setPassword(scanner.nextLine().trim());
                System.out.println("Password updated.");
                break;
            default:
                System.out.println("Invalid option.");
                return;
        }

        saveAllCustomers();
    }

    private static Customer findCustomerById(String id) {
        for (int i = 0; i < customerCount; i++) {
            if (customers[i].getId().equals(id)) {
                return customers[i];
            }
        }
        return null;
    }

    private static Product findProductById(String productId) {
        for (int i = 0; i < productCount; i++) {
            if (products[i].getProductId().equals(productId)) {
                return products[i];
            }
        }
        return null;
    }

    private static void saveCustomer(Customer customer) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(CUSTOMER_FILE, true))) {
            writer.write(customer.toString());
            writer.newLine();
        } catch (IOException e) {
            System.out.println("Error saving customer.");
        }
    }

    private static void saveAllCustomers() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(CUSTOMER_FILE))) {
            for (int i = 0; i < customerCount; i++) {
                writer.write(customers[i].toString());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving customers.");
        }
    }

    private static void saveOrder(Order order) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ORDER_FILE, true))) {
            writer.write(order.toString());
            writer.newLine();
        } catch (IOException e) {
            System.out.println("Error saving order: " + e.getMessage());
        }
    }

    private static void loadCustomers() {

        try (BufferedReader reader = new BufferedReader(new FileReader(CUSTOMER_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                Customer customer = Customer.fromString(line);
                if (customer != null) {
                    customers[customerCount++] = customer;
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading customers.");
        }
    }

    private static void loadOrders() {
        try (BufferedReader reader = new BufferedReader(new FileReader(ORDER_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                Order order = Order.fromString(line);
                if (order != null) {
                    orders[orderCount++] = order;
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading orders.");
        }
    }

    private static void loadProducts() {
        try (BufferedReader reader = new BufferedReader(new FileReader(PRODUCT_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                Product product = Product.fromString(line);
                if (product != null) {
                    products[productCount++] = product;
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading products.");
        }
    }

    private static String promptEmail() {
        while (true) {
            System.out.print("Enter email: ");
            String email = scanner.nextLine().trim();

            if (Pattern.matches("[^@]+@[^@]+", email)) {
                return email;
            } else {
                System.out.println("Invalid email format.");
                System.out.print("Try again? (Y to continue, any key to return to main menu): ");
                String choice = scanner.nextLine().trim();
                if (!choice.equalsIgnoreCase("Y")) {
                    return null;
                }
            }
        }
    }

    private static String promptPassword() {
        while (true) {
            System.out.print("Enter password (at least 6 characters): ");
            String password = scanner.nextLine().trim();

            if (password.length() >= 6) {
                return password;
            } else {
                System.out.println("Password too short.");
                System.out.print("Try again? (Y to continue, any key to return to main menu): ");
                String choice = scanner.nextLine().trim();
                if (!choice.equalsIgnoreCase("Y")) {
                    return null;
                }
            }
        }
    }

    private static void saveAllProducts() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(PRODUCT_FILE))) {
            for (int i = 0; i < productCount; i++) {
                writer.write(products[i].toString());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving products.");
        }
    }

    private static boolean processCreditCardPayment(String cardNumber, String cvv, double amount) {
        // Simulate basic validation (real-world payment gateway integration would go
        // here)
        if (cardNumber.length() == 16 && cvv.length() == 3) {
            System.out.println("Processing Credit Card payment... Payment of $" + amount + " successful.");
            return true;
        }
        System.out.println("Invalid card details.");
        return false;
    }

    private static boolean processGCashPayment(String gcashNumber, double amount) {
        // Simulate GCash payment processing
        System.out.println("Processing GCash payment... Payment of $" + amount + " successful.");
        return true;
    }

}
