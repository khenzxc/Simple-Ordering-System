import java.io.*;
import java.util.*;

public class App {
    static Scanner sc = new Scanner(System.in);
    static final int MAX = 100; // Maximum all data

    // User Data
    static String[] usernames = new String[MAX];
    static String[] userEmails = new String[MAX];
    static String[] userPasswords = new String[MAX];
    static int userCount = 0;
    static String currentUsername = null;
    static String[] userRoles = new String[MAX];
    static String[] userLastLogin = new String[MAX];
    static String[] gcashNumbers = new String[MAX];
    static double[] gcashBalances = new double[MAX];

    // Lock Data
    static final int maxAttempts = 3;
    static final long lockDuration = 60000;
    static int[] userFailedAttempts = new int[MAX];
    static long[] userLockStartTime = new long[MAX];

    // Product Data
    static String[] productIds = new String[MAX];
    static String[] productNames = new String[MAX];
    static double[] productPrices = new double[MAX];
    static int[] productStocks = new int[MAX];
    static int productCount = 0;
    static int productIdCtr = 1;

    // Cart
    static String[] cartProductIds = new String[MAX];
    static int[] cartQuantities = new int[MAX];
    static int cartCount = 0;

    // File paths
    static final String usersFile = "C:\\Users\\Kent Louie Gabriel\\Desktop\\IS1BG1-FP-GroupNo1\\users.txt";
    static final String productsFile = "C:\\Users\\Kent Louie Gabriel\\Desktop\\IS1BG1-FP-GroupNo1\\products.txt";
    static final String lockDataFile = "C:\\Users\\Kent Louie Gabriel\\Desktop\\IS1BG1-FP-GroupNo1\\lockdata.txt";
    static final String salesReportFile = "C:\\Users\\Kent Louie Gabriel\\Desktop\\IS1BG1-FP-GroupNo1\\sales_report.txt";
    static final String arcDelFile = "C:\\Users\\Kent Louie Gabriel\\Desktop\\IS1BG1-FP-GroupNo1\\archive_del.txt";
    static final String activityLogFile = "C:\\Users\\Kent Louie Gabriel\\Desktop\\IS1BG1-FP-GroupNo1\\activity_logs.txt";
    static final String gcashFile = "C:\\Users\\Kent Louie Gabriel\\Desktop\\IS1BG1-FP-GroupNo1\\gcash.txt";
    static final String orderStatusFile = "C:\\Users\\Kent Louie Gabriel\\Desktop\\IS1BG1-FP-GroupNo1\\order_status.txt";

    public static void main(String[] args) {
        loadUsers();
        loadProducts();
        loadLockData();
        loadGCashData();

        while (true) {
            System.out.println("\n===================================");
            System.out.println("           TECHNO KING'S           ");
            System.out.println("===================================");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.println("===================================");
            System.out.print("Choose: ");
            String choice = sc.nextLine();

            switch (choice) {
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
                    System.out.println(" Invalid option.");
            }
        }
    }

    static String getCurrentUserNumber() {
        int userIndex = findUserByUsername(currentUsername);
        if (userIndex != -1) {
            return gcashNumbers[userIndex];
        }
        return null;
    }

    static void register() {
        if (userCount >= MAX) {
            System.out.println(" Max user limit reached. Cannot register more users.");
            return;
        }

        String role = "";
        while (true) {
            System.out.println("Register account as:");
            System.out.println("1. Customer");
            System.out.println("2. Admin");
            System.out.println("3. Cancel registration");
            System.out.print("Choose: ");
            String choice = sc.nextLine().trim();

            if (choice.equals("1")) {
                role = "customer";
                break;
            } else if (choice.equals("2")) {
                role = "admin";
                break;
            } else if (choice.equals("3")) {
                System.out.println(" Registration canceled.");
                return;
            } else {
                System.out.println(" Invalid choice.");
            }
        }

        String username;
        while (true) {
            System.out.print("Username: ");
            username = sc.nextLine().trim();

            if (username.isEmpty()) {
                System.out.println(" Username cannot be empty.");
                if (!tryAgain("Registration")) {
                    return;
                }
                continue;
            }

            if (!username.matches("^[a-zA-Z0-9_]+$")) {
                System.out.println(" Username can only contain letters, numbers, and underscores.");
                if (!tryAgain("Registration")) {
                    return;
                }
                continue;
            }

            if (findUserByUsername(username) != -1) {
                System.out.println(" This username is already taken.");
                if (!tryAgain("Registration")) {
                    return;
                }
                continue;
            }

            break;
        }

        String email;
        while (true) {
            System.out.print("Email: ");
            email = sc.nextLine().trim();

            if (!email.contains("@") || !email.contains(".")) {
                System.out.println("Invalid email format. Please enter a valid email address.");
                if (!tryAgain("Registration")) {
                    return;
                }
                continue;
            }

            if (findUserByEmail(email) != -1) {
                System.out.println("This email is already registered.");
                if (!tryAgain("Registration")) {
                    return;
                }
                continue;
            }

            break;
        }

        String password;
        String encryptedPassword;
        while (true) {
            System.out.print("Password (min 6 characters): ");
            password = sc.nextLine().trim();

            if (password.length() < 6) {
                System.out.println(" Password too short.");
                if (!tryAgain("Registration")) {
                    return;
                }
                continue;
            }

            System.out.print("Confirm Password: ");
            String confirmPassword = sc.nextLine().trim();

            encryptedPassword = encryptPassword(password);

            if (!password.equals(confirmPassword)) {
                System.out.println(" Passwords do not match.");
                if (!tryAgain("Registration")) {
                    return;
                }
                continue;
            }

            break;
        }

        // Save user data
        usernames[userCount] = username;
        userEmails[userCount] = email;
        userPasswords[userCount] = encryptedPassword;
        userRoles[userCount] = role;
        gcashNumbers[userCount] = null;
        gcashBalances[userCount] = 0.0;
        userCount++;
        saveGCashData();
        saveUsers();

        System.out.println("Registered successfully as " + role.toUpperCase() + "!");
    }

    static boolean deductFromGCash(String gcashNumber, double amount) {
        // Find the first user with this GCash number to check the balance
        int firstIndex = -1;
        for (int i = 0; i < userCount; i++) {
            if (gcashNumbers[i] != null && gcashNumbers[i].equals(gcashNumber)) {
                firstIndex = i;
                break;
            }
        }
        if (firstIndex == -1) {
            System.out.println("GCash number not found.");
            return false;
        }
        if (gcashBalances[firstIndex] < amount) {
            System.out.println("Insufficient balance.");
            return false;
        }
        // Deduct from all users with the same GCash number
        for (int i = 0; i < userCount; i++) {
            if (gcashNumbers[i] != null && gcashNumbers[i].equals(gcashNumber)) {
                gcashBalances[i] -= amount;
            }
        }
        saveGCashData();
        return true;
    }

    static boolean tryAgain(String message) {
        while (true) {
            System.out.println("1. Try again");
            System.out.println("2. Cancel " + message);
            System.out.print("Choose: ");
            String choice = sc.nextLine().trim();
            if (choice.equals("1")) {
                return true;
            } else if (choice.equals("2")) {
                System.out.println(message + " cancelled.");
                return false;
            } else {
                System.out.println(" Invalid choice. Please try again.");
            }
        }
    }

    static void login() {
        int index = -1;
        String decryptedPassword;

        while (true) {
            System.out.print("Username or Email: ");
            String input = sc.nextLine().trim();

            if (input.isEmpty()) {
                System.out.println(" Input cannot be empty.");
                if (!tryAgain("Login")) {
                    return;
                }
                continue;
            }

            index = findUserByUsername(input);
            if (index == -1) {
                index = findUserByEmail(input);
            }

            if (index == -1) {
                System.out.println(" Username or Email not found.");
                if (!tryAgain("Login")) {
                    return;
                }
                continue;
            }

            break;
        }

        while (true) {

            long now = System.currentTimeMillis();
            if (userFailedAttempts[index] >= maxAttempts) {
                if (now - userLockStartTime[index] < lockDuration) {
                    long remaining = (lockDuration - (now - userLockStartTime[index])) / 1000;
                    System.out.println(" Account is locked. Try again in " + remaining + " seconds.");
                    return;
                } else {

                    userFailedAttempts[index] = 0;
                    userLockStartTime[index] = 0;
                    saveLockData();
                }
            }

            System.out.print("Password: ");
            String pw = sc.nextLine().trim();

            decryptedPassword = decryptPassword(userPasswords[index]);
            if (decryptedPassword.equals(pw)) {

                currentUsername = usernames[index];
                userFailedAttempts[index] = 0;
                userLockStartTime[index] = 0;
                saveLockData();

                logActivity(currentUsername, "Login", "User logged in successfully.");

                userLastLogin[index] = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                        .format(new java.util.Date());
                saveUsers();

                if (userRoles[index].equals("admin")) {
                    adminMenu();
                } else if (userRoles[index].equals("customer")) {
                    loadCart();
                    customerMenu();
                } else {
                    System.out.println("Unknown role.");
                }
                return;
            } else {
                userFailedAttempts[index]++;
                System.out
                        .println(" Incorrect password. Attempt " + userFailedAttempts[index] + " of " + maxAttempts);

                if (userFailedAttempts[index] >= maxAttempts) {
                    userLockStartTime[index] = System.currentTimeMillis();
                    System.out.println(" Account locked for 60 seconds.");
                    saveLockData();
                }

                saveLockData();
                if (!tryAgain("Login")) {
                    return;
                }
            }
        }
    }

    static void customerMenu() {
        while (true) {

            if (currentUsername == null) {
                System.out.println(" Returning to the main menu...");
                return;
            }

            // Display customer menu
            System.out.println("\n===================================");
            System.out.println("          CUSTOMER MENU            ");
            System.out.println("===================================");
            System.out.println("  Logged in as: " + currentUsername);
            System.out.println("-----------------------------------");
            System.out.println("1. View Products");
            System.out.println("2. View Cart");
            System.out.println("3. View Order Status");
            System.out.println("4. Edit Account");
            System.out.println("5. Delete Account");
            System.out.println("6. Logout");
            System.out.println("===================================");
            System.out.print("Choose: ");
            String opt = sc.nextLine();

            switch (opt) {
                case "1":
                    viewProducts(false);
                    break;
                case "2":
                    viewCart();
                    break;
                case "3":
                    viewOrderHistory();
                    break;
                case "4":
                    editAccount();
                    break;
                case "5":
                    deleteAccount();

                    if (currentUsername == null) {
                        return;
                    }
                    break;
                case "6":
                    currentUsername = null;
                    logActivity(currentUsername, "Logout", "User logged out successfully.");
                    System.out.println("Logging out...");
                    return;
                default:
                    System.out.println(" Invalid option. Please try again.");
            }
        }
    }

    static void adminMenu() {
        while (true) {
            System.out.println("\n===================================");
            System.out.println("           ADMIN PANEL             ");
            System.out.println("===================================");
            System.out.println("  Logged in as: " + currentUsername);
            System.out.println("-----------------------------------");
            System.out.println("1. Inverntory Management");
            System.out.println("2. Update Shipping Status");
            System.out.println("3. View Sales Report");
            System.out.println("4. View All Users");
            System.out.println("5. View Activity Logs");
            System.out.println("6. Edit Account");
            System.out.println("7. Logout");
            System.out.println("===================================");
            System.out.print("Choose: ");
            String opt = sc.nextLine();

            switch (opt) {
                case "1":
                    viewProducts(true);
                    break;
                case "2":
                    updateShippingStatus();
                    break;
                case "3":
                    viewSalesReport();
                    break;
                case "4":
                    viewAllUsers();
                    break;
                case "5":
                    viewActivityLogs();
                    break;
                case "6":
                    editAccount();
                    break;
                case "7":
                    logActivity(currentUsername, "Logout", "User logged out successfully.");
                    System.out.println(" Logging out...");
                    return;

                default:
                    System.out.println(" Invalid option. Please try again.");
            }
        }
    }

    static void updateShippingStatus() {
        // Read all orders into an array
        String[] orders = new String[1000];
        int orderCount = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(orderStatusFile))) {
            String line;
            while ((line = br.readLine()) != null && orderCount < orders.length) {
                orders[orderCount++] = line;
            }
        } catch (IOException e) {
            System.out.println("Error reading order status file.");
            return;
        }

        if (orderCount <= 1) {
            System.out.println("No orders to update.");
            return;
        }

        // Display updatable orders and map display index to actual index
        System.out.println("\nOrder List:");
        int[] orderMap = new int[orderCount];
        int displayIdx = 1;
        for (int i = 1; i < orderCount; i++) {
            String[] parts = orders[i].split(",");
            if (parts.length >= 8 && !parts[7].trim().equalsIgnoreCase("Delivered")) {
                System.out.printf("%d. %s | %s | %s | %s | %s | %s | %s\n",
                        displayIdx, parts[0], parts[1], parts[2], parts[3], parts[4], parts[6], parts[7]);
                orderMap[displayIdx] = i;
                displayIdx++;
            }
        }
        int maxSelection = displayIdx - 1;

        if (maxSelection == 0) {
            System.out.println("No orders to update.");
            return;
        }

        // Select orders to update
        System.out.print("Enter the order numbers to update (comma-separated, or 0 to cancel): ");
        String selectionInput = sc.nextLine().trim();
        if (selectionInput.equals("0")) {
            System.out.println("Cancelled.");
            return;
        }
        String[] selections = selectionInput.split(",");
        int[] selectedOrders = new int[selections.length];
        int selectedCount = 0;
        for (String sel : selections) {
            try {
                int num = Integer.parseInt(sel.trim());
                if (num > 0 && num <= maxSelection) {
                    selectedOrders[selectedCount++] = orderMap[num];
                } else {
                    System.out.println("Invalid order number: " + num);
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input: " + sel);
            }
        }
        if (selectedCount == 0) {
            System.out.println("No valid orders selected.");
            return;
        }

        // Choose new status
        System.out.println("Select new shipping status:");
        System.out.println("1. Pending");
        System.out.println("2. Shipped");
        System.out.println("3. Delivered");
        System.out.println("4. Cancelled");
        System.out.print("Choose: ");
        String statusChoice = sc.nextLine().trim();

        String newStatus = "";
        switch (statusChoice) {
            case "1":
                newStatus = "Pending";
                break;
            case "2":
                newStatus = "Shipped";
                break;
            case "3":
                newStatus = "Delivered";
                break;
            case "4":
                newStatus = "Cancelled";
                break;
            default:
                System.out.println("Invalid choice. Status not updated.");
                return;
        }

        // Update all selected orders
        for (int i = 0; i < selectedCount; i++) {
            int orderNum = selectedOrders[i];
            String[] parts = orders[orderNum].split(",");
            if (parts.length >= 8) {
                parts[7] = newStatus;

                // If status is Delivered, append to sales report
                if (newStatus.equals("Delivered")) {
                    appendToSalesReport(parts);
                }

                // Rebuild the line using String concatenation
                String updatedLine = "";
                for (int j = 0; j < parts.length; j++) {
                    updatedLine += parts[j];
                    if (j < parts.length - 1)
                        updatedLine += ",";
                }
                orders[orderNum] = updatedLine;
            }
        }

        // Write back to order_status.txt, keeping all orders
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(orderStatusFile))) {
            for (int i = 0; i < orderCount; i++) {
                bw.write(orders[i]);
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error updating order status file.");
            return;
        }
        System.out.println("Shipping status updated successfully.");
    }

    static void saveOrderStatus(String date, String customerName, String productName, int quantity, double price,
            double subtotal, String paymentMethod) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(orderStatusFile, true))) {
            File file = new File(orderStatusFile);
            if (file.length() == 0) {
                bw.write("Date,Customer Name,Product Name,Quantity,Price,Subtotal,Payment Method,Shipping Status");
                bw.newLine();
            }
            bw.write(String.format("%s,%s,%s,%d,%.2f,%.2f,%s,Pending",
                    date, customerName, productName, quantity, price, subtotal, paymentMethod));
            bw.newLine();
        } catch (IOException e) {
            System.out.println("Error saving to order status: " + e.getMessage());
        }
    }

    static void logActivity(String username, String action, String details) {
        String timestamp = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date());
        String logEntry = String.format("%s | %s | %s | %s", timestamp, username, action, details);

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(activityLogFile, true))) {
            bw.write(logEntry);
            bw.newLine();
        } catch (IOException e) {
            System.out.println("Error logging activity: " + e.getMessage());
        }
    }

    static void viewActivityLogs() {
        File file = new File(activityLogFile);

        if (!file.exists() || file.length() == 0) {
            System.out.println("No activity logs found.");
            return;
        }

        System.out.println("\n=== ACTIVITY LOGS ===");
        try (BufferedReader br = new BufferedReader(new FileReader(activityLogFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                System.out.println(line);
            }
        } catch (IOException e) {
            System.out.println("Error reading activity logs: " + e.getMessage());
        }

        System.out.println("\nOptions:");
        System.out.println("1. Clear Activity Logs");
        System.out.println("2. Back to Admin Menu");
        System.out.print("Choose: ");
        String choice = sc.nextLine().trim();

        switch (choice) {
            case "1":
                clearFile(activityLogFile, "Activity Logs");
                break;
            case "2":
                return;
            default:
                System.out.println("Invalid option. Please try again.");
        }
    }

    static void viewAllUsers() {
        if (userCount == 0) {
            System.out.println(" No users found.");
            return;
        }
        System.out.println("\n=================================================================================");
        System.out.printf("%-20s | %-25s | %-10s | %-20s\n", "Username", "Email", "Role", "Last Login");
        System.out.println("---------------------------------------------------------------------------------");

        for (int i = 0; i < userCount; i++) {
            String lastLogin = (userLastLogin[i] != null) ? userLastLogin[i] : "Never";
            String currentUserIndicator = usernames[i].equals(currentUsername) ? "(you)" : "";
            System.out.printf("%-20s | %-25s | %-10s | %-20s\n",
                    usernames[i] + " " + currentUserIndicator, userEmails[i], userRoles[i], lastLogin);
        }

        System.out.println("=================================================================================\n");
    }

    static void loadProducts() {
        try (BufferedReader br = new BufferedReader(new FileReader(productsFile))) {
            String line;
            while ((line = br.readLine()) != null && productCount < MAX) {
                String[] parts = line.split(", ");
                if (parts.length == 4) {
                    productIds[productCount] = parts[0];
                    productNames[productCount] = parts[1];
                    productPrices[productCount] = Double.parseDouble(parts[2]);
                    int stock = Integer.parseInt(parts[3]);
                    if (stock < 0) {
                        System.out.println(" Product " + parts[1] + " has invalid stock. Setting to 0.");
                        stock = 0;
                    }
                    productStocks[productCount] = stock;
                    productCount++;

                    int currentId = Integer.parseInt(parts[0].substring(1));
                    if (currentId >= productIdCtr) {
                        productIdCtr = currentId + 1;
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("No products yet.");
        }
    }

    static void saveProducts() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(productsFile))) {
            for (int i = 0; i < productCount; i++) {
                if (productStocks[i] < 0) {
                    productStocks[i] = 0;
                }
                bw.write(productIds[i] + ", " + productNames[i] + ", " + productPrices[i] + ", " + productStocks[i]);
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving products.");
        }
    }

    static void viewProducts(boolean isAdmin) {
        if (productCount == 0) {
            System.out.println("No products available.");
            return;
        }

        while (true) {
            // Display product list
            System.out.println("\n==================== PRODUCT LIST ====================\n");
            System.out.printf("%-10s | %-25s | %-11s | %-6s\n", "Product ID", "Name", "Price", "Stock");
            System.out.println("--------------------------------------------------------------");

            for (int i = 0; i < productCount; i++) {

                if (!isAdmin && productStocks[i] == 0) {
                    continue;
                }

                String lowStockAlert = (isAdmin && productStocks[i] <= 10) ? "(Low Stock!)" : "";
                System.out.printf("%-10s | %-25s | Php%8.2f | %4d %s\n",
                        productIds[i], productNames[i], productPrices[i], productStocks[i], lowStockAlert);
            }

            System.out.println("==============================================================");

            if (isAdmin) {
                // Admin options
                System.out.println("\nAdmin Options:");
                System.out.println("1. Add Product");
                System.out.println("2. Edit Product");
                System.out.println("3. Delete Product");
                System.out.println("4. Restore Archived Product");
                System.out.println("5. Go back to menu");
                System.out.print("Choose an option: ");
                String choice = sc.nextLine().trim();

                switch (choice) {
                    case "1":
                        addProduct();
                        break;
                    case "2":
                        editProduct();
                        break;
                    case "3":
                        deleteProduct();
                        break;
                    case "4":
                        restoreProduct();
                        break;
                    case "5":
                        return;
                    default:
                        System.out.println("Invalid option. Please try again.");
                }
            } else {
                // Customer options
                System.out.println("\nWhat would you like to do?");
                System.out.println("1. Add product to cart");
                System.out.println("2. Direct Order");
                System.out.println("3. View Cart");
                System.out.println("4. Go back to menu");

                System.out.print("Choose: ");
                String choice = sc.nextLine();

                switch (choice) {
                    case "1":
                        addToCart();
                        break;
                    case "2":
                        directOrder();
                        break;
                    case "3":
                        viewCart();
                        break;
                    case "4":
                        return;
                    default:
                        System.out.println("Invalid option. Please try again.");
                }
            }
        }
    }

    static void addProduct() {
        while (true) {

            String id = String.format("P%03d", productIdCtr);

            System.out.println("Generated Product ID: " + id);

            System.out.print("Name: ");
            String name = sc.nextLine().trim();
            if (name.isEmpty()) {
                System.out.println(" Name cannot be empty.");
                if (!tryAgain("Add Product")) {
                    return;
                }
                continue;
            }

            System.out.print("Price: ");
            double price;
            try {
                price = Double.parseDouble(sc.nextLine().trim());
                if (price < 0) {
                    System.out.println(" Price cannot be negative.");
                    if (!tryAgain("Add Product")) {
                        return;
                    }
                    continue;
                }
            } catch (NumberFormatException e) {
                System.out.println(" Invalid price format. Please enter a number.");
                if (!tryAgain("Add Product")) {
                    return;
                }
                continue;
            }

            System.out.print("Stock: ");
            int stock;
            try {
                stock = Integer.parseInt(sc.nextLine().trim());
                if (stock < 0) {
                    System.out.println(" Stock cannot be negative.");
                    if (!tryAgain("Add Product")) {
                        return;
                    }
                    continue;
                }
            } catch (NumberFormatException e) {
                System.out.println(" Invalid stock format. Please enter a whole number.");
                if (!tryAgain("Add Product")) {
                    return;
                }
                continue;
            }

            // Save product
            productIds[productCount] = id;
            productNames[productCount] = name;
            productPrices[productCount] = price;
            productStocks[productCount] = stock;
            productCount++;
            productIdCtr++;
            saveProducts();
            logActivity(currentUsername, "Add Product", "Product ID: " + id + ", Name: " + name);
            System.out.println(" Product added with ID: " + id);
            return;
        }
    }

    static void editProduct() {
        if (productCount == 0) {
            System.out.println("No products available to edit.");
            return;
        }

        System.out.print("Enter Product ID to edit: ");
        String id = sc.nextLine().trim();
        int idx = findProductIndex(id);

        if (idx == -1) {
            System.out.println(" Product not found.");
            if (!tryAgain("Edit Product")) {
                return;
            }
            editProduct();
            return;
        }

        while (true) {
            System.out.println("\n=== Edit Product ===");
            System.out.println("Product ID: " + productIds[idx]);
            System.out.println("Current Name: " + productNames[idx]);
            System.out.println("Current Price: ₱" + productPrices[idx]);
            System.out.println("Current Stock: " + productStocks[idx]);

            System.out.println("\n1. Edit Name");
            System.out.println("2. Edit Price");
            System.out.println("3. Edit Stock");
            System.out.println("4. Back to Admin Menu");
            System.out.print("Choose an option: ");
            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1":
                    System.out.print("Enter new name: ");
                    String newName = sc.nextLine().trim();
                    if (newName.isEmpty()) {
                        System.out.println(" Name cannot be empty.");
                        if (!tryAgain("Edit Product Name")) {
                            return;
                        }
                        continue;
                    } else {
                        productNames[idx] = newName;
                        logActivity(currentUsername, "Edit Product",
                                "Product ID: " + productIds[idx] + ", New Name: " + newName);
                        System.out.println(" Name updated.");
                    }
                    break;

                case "2":
                    System.out.print("Enter new price: ");
                    try {
                        double newPrice = Double.parseDouble(sc.nextLine().trim());
                        if (newPrice < 0) {
                            System.out.println(" Price cannot be negative.");
                            if (!tryAgain("Edit Product Price")) {
                                return;
                            }
                            continue;
                        } else {
                            productPrices[idx] = newPrice;
                            logActivity(currentUsername, "Edit Product",
                                    "Product ID: " + productIds[idx] + ", New Price: ₱" + newPrice);
                            System.out.println(" Price updated.");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println(" Invalid price.");
                        if (!tryAgain("Edit Product Price")) {
                            return;
                        }
                    }
                    break;

                case "3":
                    System.out.print("Enter new stock: ");
                    try {
                        int newStock = Integer.parseInt(sc.nextLine().trim());
                        if (newStock < 0) {
                            System.out.println(" Stock cannot be negative.");
                            if (!tryAgain("Edit Product Stock")) {
                                return;
                            }
                            continue;
                        } else {
                            productStocks[idx] = newStock;
                            logActivity(currentUsername, "Edit Product",
                                    "Product ID: " + productIds[idx] + ", New Stock: " + newStock);
                            System.out.println(" Stock updated.");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println(" Invalid stock number.");
                        if (!tryAgain("Edit Product Stock")) {
                            return;
                        }
                    }
                    break;

                case "4":
                    saveProducts();
                    System.out.println(" Changes saved. Returning to menu.");
                    return;

                default:
                    System.out.println(" Invalid option.");
            }

            saveProducts();
        }
    }

    static void deleteProduct() {
        if (productCount == 0) {
            System.out.println("No products available to delete.");
            return;
        }

        System.out.print("Enter Product ID to delete: ");
        String id = sc.nextLine().trim();
        int idx = findProductIndex(id);

        if (idx == -1) {
            System.out.println("Product not found.");
            if (!tryAgain("Delete Product")) {
                return;
            }
            deleteProduct();
            return;
        }

        // Confirm deletion
        System.out.println("\n=== Product Details ===");
        System.out.println("Product ID: " + productIds[idx]);
        System.out.println("Name: " + productNames[idx]);
        System.out.println("Price: Php " + productPrices[idx]);
        System.out.println("Stock: " + productStocks[idx]);
        System.out.print("Are you sure you want to delete this product? (yes/no): ");
        String confirm = sc.nextLine().trim();

        if (!confirm.equalsIgnoreCase("yes")) {
            System.out.println("Product deletion canceled.");
            return;
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(arcDelFile, true))) {
            bw.write(
                    productIds[idx] + ", " + productNames[idx] + ", " + productPrices[idx] + ", " + productStocks[idx]);
            bw.newLine();
        } catch (IOException e) {
            System.out.println("Error archiving product: " + e.getMessage());
            return;
        }

        logActivity(currentUsername, "Delete Product", "Product ID: " + productIds[idx]);

        for (int i = idx; i < productCount - 1; i++) {
            productIds[i] = productIds[i + 1];
            productNames[i] = productNames[i + 1];
            productPrices[i] = productPrices[i + 1];
            productStocks[i] = productStocks[i + 1];
        }
        productCount--;

        saveProducts();
        System.out.println("Product " + id + " has been deleted and archived successfully.");
    }

    static void restoreProduct() {
        File file = new File(arcDelFile);
        if (!file.exists() || file.length() == 0) {
            System.out.println("No archived products available to restore.");
            return;
        }

        System.out.println("\n=== Archived Products ===");
        try (BufferedReader br = new BufferedReader(new FileReader(arcDelFile))) {
            String line;
            String[] archivedProducts = new String[MAX];
            int archivedCount = 0;

            while ((line = br.readLine()) != null && archivedCount < MAX) {
                archivedProducts[archivedCount] = line;
                String[] parts = line.split(", ");
                System.out.printf("%d. ID: %s, Name: %s, Price: Php %s, Stock: %s\n",
                        archivedCount + 1, parts[0], parts[1], parts[2], parts[3]);
                archivedCount++;
            }

            if (archivedCount == 0) {
                System.out.println("No archived products available to restore.");
                return;
            }

            System.out.print("Enter the number of the product to restore (or 0 to cancel): ");
            int choice = Integer.parseInt(sc.nextLine().trim());

            if (choice == 0) {
                System.out.println("Restore canceled.");
                return;
            }

            if (choice < 1 || choice > archivedCount) {
                System.out.println("Invalid choice.");
                return;
            }
            String[] parts = archivedProducts[choice - 1].split(", ");
            productIds[productCount] = parts[0];
            productNames[productCount] = parts[1];
            productPrices[productCount] = Double.parseDouble(parts[2]);
            productStocks[productCount] = Integer.parseInt(parts[3]);
            productCount++;

            logActivity(currentUsername, "Restore Product", "Product ID: " + parts[0]);

            try (BufferedWriter bw = new BufferedWriter(new FileWriter(arcDelFile))) {
                for (int i = 0; i < archivedCount; i++) {
                    if (i != choice - 1) {
                        bw.write(archivedProducts[i]);
                        bw.newLine();
                    }
                }
            }

            saveProducts();
            System.out.println("Product restored successfully.");
        } catch (IOException | NumberFormatException e) {
            System.out.println("Error restoring product: " + e.getMessage());
        }
    }

    static int findProductIndex(String id) {
        for (int i = 0; i < productCount; i++) {
            if (productIds[i].equalsIgnoreCase(id))
                return i;
        }
        return -1;
    }

    /// ========================= Cart Logic =========================
    static void addToCart() {
        while (true) {
            System.out.print("Enter product ID to add to cart: ");
            String productId = sc.nextLine().trim().toUpperCase();
            int productIndex = findProductIndex(productId);

            if (productIndex == -1) {
                System.out.println(" Product not found.");
                if (!tryAgain("Add to Cart")) {
                    return;
                }
                continue;
            }

            int availableStock = productStocks[productIndex];
            System.out.println(" Current stock: " + availableStock + " available.");

            if (availableStock == 0) {
                System.out.println(" This product is currently out of stock. Please try again later.");
                if (!tryAgain("Add to Cart")) {
                    return;
                }
                continue;
            }

            int quantity;
            while (true) {
                System.out.print("Enter quantity to add to cart: ");
                try {
                    quantity = Integer.parseInt(sc.nextLine().trim());
                    if (quantity <= 0) {
                        System.out.println(" Quantity must be a positive number.");
                        if (!tryAgain("Add to Cart")) {
                            return;
                        }
                        continue;
                    }
                    break;
                } catch (NumberFormatException e) {
                    System.out.println(" Invalid input. Please enter a number.");
                    if (!tryAgain("Add to Cart")) {
                        return;
                    }
                }
            }

            // Check if product is already in cart
            int existingCartIndex = -1;
            for (int i = 0; i < cartCount; i++) {
                if (cartProductIds[i].equals(productId)) {
                    existingCartIndex = i;
                    break;
                }
            }

            int currentCartQty = (existingCartIndex != -1) ? cartQuantities[existingCartIndex] : 0;
            int totalRequested = currentCartQty + quantity;

            if (totalRequested > availableStock) {
                System.out.println(" Not enough stock. You already have " + currentCartQty +
                        " in cart. Only " + (availableStock - currentCartQty) + " more can be added.");
                if (!tryAgain("Add to Cart")) {
                    return; // Cancel adding to cart
                }
                continue;
            }

            if (existingCartIndex != -1) {
                cartQuantities[existingCartIndex] += quantity;
            } else {
                cartProductIds[cartCount] = productId;
                cartQuantities[cartCount] = quantity;
                cartCount++;
            }
            logActivity(currentUsername, "Add to Cart",
                    "Product ID: " + productId + ", Quantity: " + quantity);
            System.out.println(" Added " + quantity + " " + productNames[productIndex] + "(s) to cart.");
            saveCart();
            return;
        }
    }

    static void removeFromCart() {
        while (true) {
            System.out.print("Enter product ID to remove from cart: ");
            String id = sc.nextLine().trim();

            int index = -1;
            for (int i = 0; i < cartCount; i++) {
                if (cartProductIds[i].equalsIgnoreCase(id)) {
                    index = i;
                    break;
                }
            }

            if (index == -1) {
                System.out.println(" Product not found in cart.");
                if (!tryAgain("Remove from Cart")) {
                    return;
                }
                continue;
            }

            int qtyToRemove;
            while (true) {
                System.out.print("Enter quantity to remove: ");
                try {
                    qtyToRemove = Integer.parseInt(sc.nextLine().trim());
                    if (qtyToRemove <= 0) {
                        System.out.println(" Quantity must be a positive number.");
                        if (!tryAgain("Remove from Cart")) {
                            return;
                        }
                        continue;
                    }
                    if (qtyToRemove > cartQuantities[index]) {
                        System.out.println(" You cannot remove more than the quantity in the cart.");
                        System.out.println(" Current quantity in cart: " + cartQuantities[index]);
                        if (!tryAgain("Remove from Cart")) {
                            return;
                        }
                        continue;
                    }

                    break;
                } catch (NumberFormatException e) {
                    System.out.println(" Invalid number.");
                    if (!tryAgain("Remove from Cart")) {
                        return;
                    }
                }
            }

            if (qtyToRemove == cartQuantities[index]) {

                System.out.println(" Removing entire item from cart.");
                for (int i = index; i < cartCount - 1; i++) {
                    cartProductIds[i] = cartProductIds[i + 1];
                    cartQuantities[i] = cartQuantities[i + 1];
                }
                cartCount--;
            } else {

                cartQuantities[index] -= qtyToRemove;
                System.out.println(" Removed " + qtyToRemove + " item(s) from cart.");
            }

            logActivity(currentUsername, "Remove from Cart",
                    "Product ID: " + cartProductIds[index] + ", Quantity Removed: " + qtyToRemove);

            saveCart();
            return;
        }
    }

    static void viewCart() {
        if (cartCount == 0) {
            System.out.println(" Your cart is empty.");
            return;
        }

        while (true) {
            System.out.println("\n================================= YOUR CART ===================================\n");
            System.out.printf("%-10s | %-25s | %-11s | %-9s | %-10s\n",
                    "Product ID", "Product Name", "Price", "Qty", "Total");
            System.out.println("-------------------------------------------------------------------------------");

            double totalPrice = 0;

            for (int i = 0; i < cartCount; i++) {
                int productIndex = findProductIndex(cartProductIds[i]);
                if (productIndex != -1) {
                    String productName = productNames[productIndex];
                    int quantity = cartQuantities[i];
                    double price = productPrices[productIndex];
                    double productTotal = price * quantity;
                    totalPrice += productTotal;

                    System.out.printf("%-10s | %-25s | Php %6.2f | %-9d | Php%8.2f\n",
                            cartProductIds[i], productName, price, quantity, productTotal);
                }
            }

            System.out.println("===============================================================================");
            System.out.printf("TOTAL PRICE: ₱%.2f\n", totalPrice);
            System.out.println("===============================================================================");

            System.out.println("\n1. Place Order (All Items)");
            System.out.println("2. Place Order (Specific Items)");
            System.out.println("3. Remove item from cart");
            System.out.println("4. Go back to menu");
            System.out.print("Choose: ");
            String opt = sc.nextLine().trim();

            switch (opt) {
                case "1":
                    placeOrder();
                    return;
                case "2":
                    placeSpecificOrder();
                    break;
                case "3":
                    removeFromCart();
                    break;
                case "4":
                    saveCart();
                    return;
                default:
                    System.out.println(" Invalid option. Please try again.");
            }
        }
    }

    static void saveCart() {
        String cartFile = "C:\\Users\\Kent Louie Gabriel\\Desktop\\IS1BG1-FP-GroupNo1\\cart_" + currentUsername
                + ".txt";

        if (cartCount == 0) {
            File file = new File(cartFile);
            if (file.exists()) {
                if (file.delete()) {
                    System.out.println("Cart file deleted");
                } else {
                    System.out.println("Failed to delete empty cart file.");
                }
            }
            return;
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(cartFile))) {
            for (int i = 0; i < cartCount; i++) {
                int productIndex = findProductIndex(cartProductIds[i]);
                if (productIndex != -1) {
                    String productName = productNames[productIndex];
                    int quantity = cartQuantities[i];
                    bw.write(cartProductIds[i] + ", " + productName + ", " + quantity);
                    bw.newLine();
                }
            }
        } catch (IOException e) {
            System.out.println("Could not save cart.");
        }
    }

    static void loadCart() {
        String filename = "C:\\Users\\Kent Louie Gabriel\\Desktop\\IS1BG1-FP-GroupNo1\\cart_" + currentUsername
                + ".txt";
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            cartCount = 0;

            while ((line = br.readLine()) != null && cartCount < MAX) {
                String[] parts = line.split(", ");
                if (parts.length == 3) {
                    String productId = parts[0];
                    int quantity = Integer.parseInt(parts[2]);

                    // Check if the product still exists
                    int prodIndex = findProductIndex(productId);
                    if (prodIndex != -1) {
                        cartProductIds[cartCount] = productId;
                        cartQuantities[cartCount] = quantity;
                        cartCount++;
                    } else {
                        System.out.println(" Product " + productId + " no longer exists. Removing from cart.");
                    }
                }
            }
        } catch (IOException e) {
            cartCount = 0;
        }
    }

    static void directOrder() {
        while (true) {
            System.out.print("Enter product ID to order directly: ");
            String productId = sc.nextLine().trim().toUpperCase();
            int productIndex = findProductIndex(productId);

            if (productIndex == -1) {
                System.out.println(" Product not found.");
                if (!tryAgain("Direct Order")) {
                    return;
                }
                continue;
            }

            int availableStock = productStocks[productIndex];
            System.out.println("Current stock: " + availableStock + " available.");

            if (availableStock == 0) {
                System.out.println(" This product is currently out of stock. Please try again later.");
                if (!tryAgain("Direct Order")) {
                    return;
                }
                continue;
            }

            int quantity;
            while (true) {
                System.out.print("Enter quantity to order: ");
                try {
                    quantity = Integer.parseInt(sc.nextLine().trim());
                    if (quantity <= 0) {
                        System.out.println(" Quantity must be a positive number.");
                        if (!tryAgain("Direct Order")) {
                            return;
                        }
                        continue;
                    }
                    if (quantity > availableStock) {
                        System.out.println(" Not enough stock. Only " + availableStock + " available.");
                        if (!tryAgain("Direct Order")) {
                            return;
                        }
                        continue;
                    }
                    break;
                } catch (NumberFormatException e) {
                    System.out.println(" Invalid input. Please enter a number.");
                    if (!tryAgain("Direct Order")) {
                        return;
                    }
                }
            }

            double totalPrice = productPrices[productIndex] * quantity;

            String userNumber = getCurrentUserNumber();

            // Payment logic
            System.out.println("\n== Payment Options ==");
            System.out.println("1. Cash on Delivery");
            System.out.println("2. GCash");
            System.out.println("3. Cancel");
            System.out.print("Choose your payment method: ");
            String paymentOption = sc.nextLine().trim();

            String paymentMethod = "";
            boolean paymentValid = false;

            switch (paymentOption) {
                case "1":
                    paymentMethod = "Cash on Delivery";
                    paymentValid = true;
                    System.out.println("Payment method selected: Cash on Delivery.");
                    break;
                case "2":
                    paymentMethod = "GCash";
                    paymentValid = processPayment(paymentMethod, totalPrice);
                    break;
                case "3":
                    System.out.println("Order canceled. Returning to the menu...");
                    return;
                default:
                    System.out.println("Invalid payment option. Order canceled.");
                    return;
            }

            if (!paymentValid) {
                System.out.println("Payment failed. Order canceled.");
                return;
            }

            productStocks[productIndex] -= quantity;
            saveProducts();

            String timestamp = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date());
            saveOrderStatus(timestamp, currentUsername, productNames[productIndex], quantity,
                    productPrices[productIndex], totalPrice, paymentMethod);

            logActivity(currentUsername, "Direct Order",
                    "Product ID: " + productId + ", Quantity: " + quantity + ", Total: ₱" + totalPrice
                            + ", GCash Number: " + userNumber);
            System.out.println(" Order placed successfully!");
            if (paymentMethod.equals("GCash")) {
                int gcashIdx = -1;
                for (int i = 0; i < userCount; i++) {
                    if (gcashNumbers[i] != null && gcashNumbers[i].equals(userNumber)) {
                        gcashIdx = i;
                        break;
                    }
                }
                if (gcashIdx != -1) {
                    System.out.println(" Your remaining GCash balance is: ₱" + gcashBalances[gcashIdx]);
                }
            }
            return;
        }
    }

    static void placeSpecificOrder() {
        if (cartCount == 0) {
            System.out.println("Your cart is empty.");
            return;
        }

        System.out.println("\nSelect items to place an order:");
        double totalPrice = 0;

        for (int i = 0; i < cartCount; i++) {
            int productIndex = findProductIndex(cartProductIds[i]);
            if (productIndex != -1) {
                String productName = productNames[productIndex];
                int quantity = cartQuantities[i];
                double price = productPrices[productIndex];
                double productTotal = price * quantity;
                int stock = productStocks[productIndex];

                System.out.printf("%d. %-10s | %-25s | Php %6.2f | %-9d | Php%8.2f | Stock: %d\n",
                        i + 1, cartProductIds[i], productName, price, quantity, productTotal, stock);
            }
        }

        System.out.print("Enter the numbers of the items you want to order (comma-separated): ");
        String input = sc.nextLine().trim();
        String[] selections = input.split(",");

        for (String selection : selections) {
            try {
                int index = Integer.parseInt(selection.trim()) - 1;
                if (index >= 0 && index < cartCount) {
                    int productIndex = findProductIndex(cartProductIds[index]);
                    if (productIndex != -1) {
                        int quantity = cartQuantities[index];
                        int stock = productStocks[productIndex];

                        if (quantity > stock) {
                            System.out.printf("Error: Product '%s' has only %d in stock, but your cart has %d.\n",
                                    productNames[productIndex], stock, quantity);
                            System.out.println("Please adjust your cart before proceeding.");
                            return;
                        }

                        totalPrice += productPrices[productIndex] * quantity;
                    }
                } else {
                    System.out.println("Invalid selection: " + (index + 1));
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input: " + selection);
            }
        }

        if (totalPrice == 0) {
            System.out.println("No valid items selected. Returning to cart.");
            return;
        }

        System.out.println("\n== Payment Options ==");
        System.out.println("1. Cash on Delivery");
        System.out.println("2. GCash");
        System.out.println("3. Cancel");
        System.out.print("Choose your payment method: ");
        String paymentOption = sc.nextLine().trim();

        String paymentMethod = "";
        boolean paymentValid = false;

        switch (paymentOption) {
            case "1":
                paymentMethod = "Cash on Delivery";
                paymentValid = true;
                System.out.println("Payment method selected: Cash on Delivery.");
                break;
            case "2":
                paymentMethod = "GCash";
                paymentValid = processPayment(paymentMethod, totalPrice);
                break;
            case "3":
                System.out.println("Order canceled. Returning to the menu...");
                return;
            default:
                System.out.println("Invalid payment option. Order canceled.");
                return;
        }

        if (!paymentValid) {
            System.out.println("Payment failed. Order canceled.");
            return;
        }

        String timestamp = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date());
        for (String selection : selections) {
            try {
                int index = Integer.parseInt(selection.trim()) - 1;
                if (index >= 0 && index < cartCount) {
                    int productIndex = findProductIndex(cartProductIds[index]);
                    if (productIndex != -1) {
                        String productName = productNames[productIndex];
                        int quantity = cartQuantities[index];
                        double price = productPrices[productIndex];
                        double subtotal = price * quantity;

                        productStocks[productIndex] -= quantity;
                        saveSalesReport(timestamp, currentUsername, productName, quantity, price, subtotal,
                                paymentMethod);

                    }
                }
            } catch (NumberFormatException e) {

            }
        }

        logActivity(currentUsername, "Place Specific Order",
                "Selected Items Total: Php " + totalPrice + ", Payment Method: " + paymentMethod);

        System.out.printf("Order placed successfully! Total: PHP %.2f\n", totalPrice);
        System.out.println("Your order will be delivered to your registered address.");

        int newCartCount = 0;
        for (int i = 0; i < cartCount; i++) {
            boolean isSelected = false;

            for (String selection : selections) {
                try {
                    int index = Integer.parseInt(selection.trim()) - 1;
                    if (index == i) {
                        isSelected = true;
                        break;
                    }
                } catch (NumberFormatException e) {
                    // Ignore invalid input
                }
            }

            if (!isSelected) {
                cartProductIds[newCartCount] = cartProductIds[i];
                cartQuantities[newCartCount] = cartQuantities[i];
                newCartCount++;
            }
        }
        cartCount = newCartCount;

        saveProducts();
        saveCart();
    }

    static void placeOrder() {
        if (cartCount == 0) {
            System.out.println("Your cart is empty.");
            return;
        }

        for (int i = 0; i < cartCount; i++) {
            int productIndex = findProductIndex(cartProductIds[i]);
            if (productStocks[productIndex] < cartQuantities[i]) {
                System.out.println("Not enough stock for " + productNames[productIndex] +
                        ". Available stock: " + productStocks[productIndex] + ".");
                return;
            }
        }

        double totalPrice = 0;
        for (int i = 0; i < cartCount; i++) {
            int productIndex = findProductIndex(cartProductIds[i]);
            totalPrice += productPrices[productIndex] * cartQuantities[i];
        }

        System.out.println("\n== Payment Options ==");
        System.out.println("1. Cash on Delivery");
        System.out.println("2. GCash");
        System.out.println("3. Cancel");
        System.out.print("Choose your payment method: ");
        String paymentOption = sc.nextLine().trim();

        String paymentMethod = "";
        boolean paymentValid = false;

        switch (paymentOption) {
            case "1":
                paymentMethod = "Cash on Delivery";
                paymentValid = true;
                System.out.println("Payment method selected: Cash on Delivery.");
                break;
            case "2":
                paymentMethod = "GCash";
                paymentValid = processPayment(paymentMethod, totalPrice);
                break;
            case "3":
                System.out.println("Order canceled. Returning to the menu...");
                return;
            default:
                System.out.println("Invalid payment option. Order canceled.");
                return;
        }

        if (!paymentValid) {
            System.out.println("Payment failed. Order canceled.");
            return;
        }

        String timestamp = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date());
        for (int i = 0; i < cartCount; i++) {
            int productIndex = findProductIndex(cartProductIds[i]);
            String productName = productNames[productIndex];
            int quantity = cartQuantities[i];
            double price = productPrices[productIndex];
            double subtotal = price * quantity;

            saveOrderStatus(timestamp, currentUsername, productName, quantity, price, subtotal, paymentMethod);
        }

        logActivity(currentUsername, "Place Order",
                "Total Items: " + cartCount + ", Total Price: Php " + totalPrice + ", Payment Method: "
                        + paymentMethod);
        System.out.printf("Order placed successfully! Total: PHP %.2f\n", totalPrice);
        System.out.println("Your order will be delivered to your registered address.");

        for (int i = 0; i < cartCount; i++) {
            int productIndex = findProductIndex(cartProductIds[i]);
            productStocks[productIndex] -= cartQuantities[i];
        }
        saveProducts();

        cartCount = 0;
        clearCartFile();
        saveCart();
    }

    static boolean processPayment(String paymentMethod, double totalAmount) {
        String gcashNumber = null;

        while (true) {
            System.out.println("\nAre you sure you want to place this order?");
            System.out.println("1. Yes");
            System.out.println("2. No");
            System.out.print("Choose: ");
            String confirmation = sc.nextLine().trim();
            if (confirmation.equals("1")) {
                break; // Proceed with the payment
            } else if (confirmation.equals("2")) {
                System.out.println("Order canceled.");
                return false; // Cancel the order
            } else {
                System.out.println("Invalid option. Please try again.");
            }
        }

        switch (paymentMethod) {
            case "GCash":
                int userIdx = findUserByUsername(currentUsername);
                if (userIdx == -1) {
                    System.out.println("Error: User not found.");
                    return false;
                }
                // If user has no GCash number, prompt to link or create
                if (gcashNumbers[userIdx] == null || gcashNumbers[userIdx].equals("null")
                        || gcashNumbers[userIdx].isEmpty()) {
                    System.out.print("Enter GCash number to link: ");
                    String inputNumber = sc.nextLine().trim();
                    if (inputNumber.isEmpty()) {
                        System.out.println("GCash number cannot be empty.");
                        return false;
                    }
                    // Check if this GCash number already exists
                    int existingIndex = -1;
                    for (int i = 0; i < userCount; i++) {
                        if (gcashNumbers[i] != null && gcashNumbers[i].equals(inputNumber)) {
                            existingIndex = i;
                            break;
                        }
                    }
                    if (existingIndex != -1) {
                        // Link to existing balance
                        gcashNumbers[userIdx] = inputNumber;
                        gcashBalances[userIdx] = gcashBalances[existingIndex];
                    } else {
                        // New GCash number and balance
                        gcashNumbers[userIdx] = inputNumber;
                        gcashBalances[userIdx] = 100000.0;
                    }
                    saveGCashData();
                }
                gcashNumber = gcashNumbers[userIdx];
                System.out.println("\n== GCash Payment ==");
                System.out.println("Using GCash number: " + gcashNumber);

                // Use the shared GCash balance logic
                boolean deducted = deductFromGCash(gcashNumber, totalAmount);
                if (!deducted) {
                    System.out.println("Insufficient GCash balance.");
                    return false;
                }
                int gcashIdx = -1;
                for (int i = 0; i < userCount; i++) {
                    if (gcashNumbers[i] != null && gcashNumbers[i].equals(gcashNumber)) {
                        gcashIdx = i;
                        break;
                    }
                }
                if (gcashIdx != -1) {
                    System.out.printf("Payment of ₱%.2f successful using GCash.\n", totalAmount);
                    System.out.printf("Your remaining GCash balance is: ₱%.2f\n", gcashBalances[gcashIdx]);
                }
                break;

            case "Cash on Delivery":
                System.out.println("\n== Cash on Delivery ==");
                System.out.println("Payment will be collected upon delivery.");
                break;

            default:
                System.out.println("Invalid payment method.");
                return false;
        }

        return true;
    }

    static void clearCartFile() {
        String filename = "C:\\Users\\Kent Louie Gabriel\\Desktop\\IS1BG1-FP-GroupNo1\\cart_" + currentUsername
                + ".txt";
        try {
            new FileWriter(filename, false).close();
        } catch (IOException e) {
            System.out.println(" Failed to clear cart file.");
        }
    }

    static void viewOrderHistory() {
        File file = new File(orderStatusFile);

        if (!file.exists() || file.length() == 0) {
            System.out.println(" No order history found.");
            return;
        }

        // Ask user for filter option
        System.out.println("\nView orders by shipping status:");
        System.out.println("1. All");
        System.out.println("2. Pending");
        System.out.println("3. Shipped");
        System.out.println("4. Delivered");
        System.out.print("Choose: ");
        String filterChoice = sc.nextLine().trim();

        String filterStatus = "";
        switch (filterChoice) {
            case "2":
                filterStatus = "Pending";
                break;
            case "3":
                filterStatus = "Shipped";
                break;
            case "4":
                filterStatus = "Delivered";
                break;
            default:
                filterStatus = ""; // Show all
        }

        try (BufferedReader br = new BufferedReader(new FileReader(orderStatusFile))) {
            String line;
            System.out.println("\n ORDER HISTORY");

            String header = String.format("%-20s | %-25s | %-8s | %-8s | %-10s | %-18s | %-15s",
                    "Date", "Product", "Qty", "Price", "Subtotal", "Payment Method", "Shipping Status");
            System.out.println("=".repeat(header.length()));
            System.out.println(header);
            System.out.println("_".repeat(header.length()));

            br.readLine();

            boolean hasOrders = false;

            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 8 && parts[1].equals(currentUsername)) {
                    if (filterStatus.isEmpty() || parts[7].trim().equalsIgnoreCase(filterStatus)) {
                        String row = String.format("%-20s | %-25s | %-8s | %-8s | %-10s | %-18s | %-15s",
                                parts[0], parts[2], parts[3], parts[4], parts[5], parts[6], parts[7]);
                        System.out.println(row);
                        hasOrders = true;
                    }
                }
            }
            if (!hasOrders) {
                System.out.println(" No order history found for you.");
            }

            System.out.println("=".repeat(header.length()));
        } catch (IOException e) {
            System.out.println(" Error reading the sales report file.");
        }
    }

    static void appendToSalesReport(String[] parts) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(salesReportFile, true))) {
            File file = new File(salesReportFile);
            if (file.length() == 0) {
                bw.write("Date,Customer Name,Product Name,Quantity,Price,Subtotal,Payment Method,Shipping Status");
                bw.newLine();
            }
            bw.write(String.join(",", parts));
            bw.newLine();
        } catch (IOException e) {
            System.out.println("Error appending to sales report: " + e.getMessage());
        }
    }

    static void viewSalesReport() {
        loadSalesReport();
    }

    static int findUserByUsername(String username) {
        for (int i = 0; i < userCount; i++) {
            if (usernames[i].equals(username)) {
                return i;
            }
        }
        return -1;
    }

    static int findUserByEmail(String email) {
        for (int i = 0; i < userCount; i++) {
            if (userEmails[i].equals(email)) {
                return i;
            }
        }
        return -1;
    }

    static void editAccount() {
        int index = findUserByUsername(currentUsername);
        if (index == -1) {
            System.out.println(" User not found.");
            return;
        }

        while (true) {

            System.out.println("\n===================================");
            System.out.println("           EDIT PROFILE            ");
            System.out.println("===================================");
            System.out.printf(" Current Username: %s\n", usernames[index]);
            System.out.printf(" Current Email: %s\n", userEmails[index]);
            System.out.printf("Current Gcash Number: %s\n",
                    (gcashNumbers[index] != null) ? gcashNumbers[index] : "Not linked");
            System.out.println("-----------------------------------");

            System.out.println("1. Edit Username");
            System.out.println("2. Edit Email");
            System.out.println("3. Edit Password");
            System.out.println("4. Current Gcash Number");
            System.out.println("5. Back to Menu");
            System.out.println("===================================");
            System.out.print("Choose: ");
            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1":
                    while (true) {
                        System.out.print("Enter new username: ");
                        String newUsername = sc.nextLine().trim();
                        if (newUsername.isEmpty()) {
                            System.out.println(" Username cannot be empty.");
                            if (!tryAgain("Edit Username")) {
                                return;
                            }
                            continue;
                        }
                        if (!newUsername.matches("^[a-zA-Z0-9_]+$")) {
                            System.out.println(" Username can only contain letters, numbers, and underscores.");
                            if (!tryAgain("Registration")) {
                                return;
                            }
                            continue;
                        }
                        if (newUsername.equalsIgnoreCase(usernames[index])) {
                            System.out.println("New username must be different from the current username.");
                            if (!tryAgain("Edit Username")) {
                                return;
                            }
                            continue;
                        }
                        if (findUserByUsername(newUsername) != -1) {
                            System.out.println(" This username is already taken.");
                            if (!tryAgain("Edit Username")) {
                                return;
                            }
                            continue;
                        }

                        if (!confirmPassword(index)) {
                            System.out.println(" Password confirmation failed.");
                            if (!tryAgain("Edit Username")) {
                                return;
                            }
                            continue;
                        }

                        usernames[index] = newUsername;
                        currentUsername = newUsername;
                        saveUsers();
                        logActivity(newUsername, "Edit Username",
                                "Username changed from " + usernames[index] + " to " + newUsername);
                        System.out.println(" Username updated.");
                        break;
                    }
                    break;

                case "2":
                    while (true) {
                        System.out.print("Enter new email: ");
                        String newEmail = sc.nextLine().trim();
                        if (!newEmail.contains("@")) {
                            System.out.println(" Invalid email format.");
                            if (!tryAgain("Edit Email")) {
                                return;
                            }
                            continue;
                        }
                        if (newEmail.isEmpty()) {
                            System.out.println(" Email cannot be empty.");
                            if (!tryAgain("Edit Email")) {
                                return;
                            }
                            continue;
                        }
                        if (newEmail.equalsIgnoreCase(userEmails[index])) {
                            System.out.println("New email must be different from the current email.");
                            if (!tryAgain("Edit Email")) {
                                return;
                            }
                            continue;
                        }
                        if (findUserByEmail(newEmail) != -1) {
                            System.out.println(" This email is already taken.");
                            if (!tryAgain("Edit Email")) {
                                return;
                            }
                            continue;
                        }

                        if (!confirmPassword(index)) {
                            System.out.println(" Password confirmation failed.");
                            if (!tryAgain("Edit Email")) {
                                return;
                            }
                            continue;
                        }

                        userEmails[index] = newEmail;
                        saveUsers();
                        logActivity(currentUsername, "Edit Email",
                                "Email changed from " + userEmails[index] + " to " + newEmail);
                        System.out.println(" Email updated.");
                        break;
                    }
                    break;

                case "3":
                    while (true) {
                        System.out.print("Enter new password (min 6 characters): ");
                        String newPassword = sc.nextLine().trim();

                        if (newPassword.isEmpty()) {
                            System.out.println(" Password cannot be empty.");
                            if (!tryAgain("Edit Password")) {
                                return;
                            }
                            continue;
                        }
                        if (newPassword.length() < 6) {
                            System.out.println(" Password too short.");
                            if (!tryAgain("Edit Password")) {
                                return;
                            }
                            continue;
                        }
                        String decryptedPassword = decryptPassword(userPasswords[index]);
                        if (newPassword.equals(decryptedPassword)) { //
                            System.out.println("New password must be different from the current password.");
                            if (!tryAgain("Edit Password")) {
                                return;
                            }
                            continue;
                        }

                        if (!confirmPassword(index)) {
                            System.out.println(" Password confirmation failed.");
                            if (!tryAgain("Edit Password")) {
                                return;
                            }
                            continue;
                        }
                        String encryptedPassword = encryptPassword(newPassword);
                        userPasswords[index] = encryptedPassword;
                        saveUsers();
                        logActivity(currentUsername, "Edit Password",
                                "Password changed from " + decryptedPassword + " to " + newPassword);
                        System.out.println(" Password updated.");
                        break;
                    }
                    break;

                case "4":
                    while (true) {
                        System.out.print("Edit GCash number: ");
                        String newGCash = sc.nextLine().trim();
                        if (newGCash.isEmpty()) {
                            System.out.println(" GCash number cannot be empty.");
                            if (!tryAgain("Edit GCash Number")) {
                                return;
                            }
                            continue;
                        }
                        if (!confirmPassword(index)) {
                            System.out.println(" Password confirmation failed.");
                            if (!tryAgain("Edit GCash Number")) {
                                return;
                            }
                            continue;
                        }
                        int existingIdx = -1;
                        for (int i = 0; i < userCount; i++) {
                            if (i != index && gcashNumbers[i] != null && gcashNumbers[i].equals(newGCash)) {
                                existingIdx = i;
                                break;
                            }
                        }
                        if (existingIdx != -1) {
                            gcashNumbers[index] = newGCash;
                            gcashBalances[index] = gcashBalances[existingIdx];
                            System.out.println(" GCash number linked to existing balance.");
                        } else {
                            gcashNumbers[index] = newGCash;
                            gcashBalances[index] = 100000.0; // Default balance for new number
                            System.out.println(" New GCash number linked with default balance.");
                        }
                        saveGCashData();
                        logActivity(currentUsername, "Edit GCash Number", "GCash number changed to " + newGCash);
                        System.out.println(" GCash number updated.");
                        break;
                    }
                    break;
                case "5":
                    System.out.println(" Returning to menu...");
                    return;
                default:
                    System.out.println(" Invalid option.");
            }
        }
    }

    

    static boolean confirmPassword(int index) {
        System.out.print("Enter your password to confirm: ");
        String enteredPassword = sc.nextLine().trim();
        String decryptedPassword = decryptPassword(userPasswords[index]);
        if (!decryptedPassword.equals(enteredPassword)) {
            System.out.println("Incorrect password.");
            return false;
        }
        return true;
    }

    static void deleteAccount() {
        String decryptedPassword;
        while (true) {

            System.out.print("Enter your password to confirm: ");
            String enteredPassword = sc.nextLine().trim();

            int idx = findUserByUsername(currentUsername);
            decryptedPassword = decryptPassword(userPasswords[idx]);
            if (idx == -1 || !decryptedPassword.equals(enteredPassword)) {
                System.out.println(" Incorrect password.");
                System.out.println("1. Try again");
                System.out.println("2. Back to menu");
                System.out.print("Choose: ");
                String choice = sc.nextLine().trim();

                if (choice.equals("1")) {
                    continue;
                } else if (choice.equals("2")) {
                    System.out.println(" Returning to the user menu...");
                    return;
                } else {
                    System.out.println(" Invalid option. Please try again.");
                }
                continue;
            }
            System.out.print("Are you sure you want to delete your account? (yes/no): ");
            String confirm = sc.nextLine().trim();

            if (!confirm.equalsIgnoreCase("yes")) {
                System.out.println(" Account deletion canceled. Returning to the user menu...");
                return;
            }

            for (int i = idx; i < userCount - 1; i++) {
                usernames[i] = usernames[i + 1];
                userEmails[i] = userEmails[i + 1];
                userPasswords[i] = userPasswords[i + 1];
                userRoles[i] = userRoles[i + 1];
                userLastLogin[i] = userLastLogin[i + 1];
            }
            userCount--;
            saveUsers();
            logActivity(currentUsername, "Delete Account", "Account deleted.");
            System.out.println(" Account deleted successfully. Logging out...");
            currentUsername = null;

            return;
        }
    }

    static void saveGCashData() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(gcashFile))) {
            for (int i = 0; i < userCount; i++) {
                bw.write(usernames[i] + ", " + gcashNumbers[i] + ", " + gcashBalances[i]);
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving GCash data.");
        }
    }

    static void loadGCashData() {
        try (BufferedReader br = new BufferedReader(new FileReader(gcashFile))) {
            String line;
            int idx = 0;
            while ((line = br.readLine()) != null && idx < MAX) {
                String[] parts = line.split(", ");
                if (parts.length == 3) {
                    gcashNumbers[idx] = parts[1];
                    gcashBalances[idx] = Double.parseDouble(parts[2]);
                    idx++;
                }
            }
        } catch (IOException e) {
            System.out.println("No GCash data found.");
        }
    }

    static void saveUsers() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(usersFile))) {
            for (int i = 0; i < userCount; i++) {
                bw.write(userEmails[i] + ", " + usernames[i] + ", " + userPasswords[i] + ", " + userRoles[i] + ", "
                        + (userLastLogin[i] != null ? userLastLogin[i] : "Never"));
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving users.");
        }
    }

    static void loadUsers() {
        try (BufferedReader br = new BufferedReader(new FileReader(usersFile))) {
            String line;
            while ((line = br.readLine()) != null && userCount < MAX) {
                String[] parts = line.split(", ");
                if (parts.length >= 5) {
                    userEmails[userCount] = parts[0];
                    usernames[userCount] = parts[1];
                    userPasswords[userCount] = parts[2];
                    userRoles[userCount] = parts[3];
                    userLastLogin[userCount] = (parts.length > 4) ? parts[4] : "Never";
                    userCount++;
                }
            }
        } catch (IOException e) {
            System.out.println("No user data found.");
        }
    }

    static void loadLockData() {
        try (BufferedReader reader = new BufferedReader(
                new FileReader(lockDataFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 3) {
                    String email = parts[0];
                    int index = findUserByEmail(email);
                    if (index != -1) {
                        userFailedAttempts[index] = Integer.parseInt(parts[1]);
                        userLockStartTime[index] = Long.parseLong(parts[2]);
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("No lock data found.");
        }
    }

    static void clearFile(String filePath, String fileDescription) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath, false))) {

            bw.write("");
            System.out.println(fileDescription + " cleared successfully.");
        } catch (IOException e) {
            System.out.println("Error clearing " + fileDescription + ": " + e.getMessage());
        }
    }

    static void saveLockData() {
        try (PrintWriter writer = new PrintWriter(
                new FileWriter(lockDataFile))) {
            for (int i = 0; i < userCount; i++) {
                if (userFailedAttempts[i] > 0 || userLockStartTime[i] > 0) {
                    writer.println(userEmails[i] + "|" + userFailedAttempts[i] + "|" + userLockStartTime[i]);
                }
            }
        } catch (IOException e) {
            System.out.println(" Failed to save lock data.");
        }
    }

    static void saveSalesReport(String date, String customerName, String productName, int quantity, double price,
            double subtotal, String paymentMethod) {

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(salesReportFile, true))) {

            File file = new File(salesReportFile);
            if (file.length() == 0) {
                bw.write("Date,Customer Name,Product Name,Quantity,Price,Subtotal,Payment Method,Shipping Status");
                bw.newLine();
            }

            bw.write(String.format("%s,%s,%s,%d,%.2f,%.2f,%s,%s",
                    date, customerName, productName, quantity, price, subtotal, paymentMethod, "Pending"));
            bw.newLine();
        } catch (IOException e) {
            System.out.println("Error saving to sales report: " + e.getMessage());
        }
    }

    static void generateDownloadableSalesReport() {
        File file = new File(salesReportFile);

        if (!file.exists() || file.length() == 0) {
            System.out.println(" No sales report found to generate.");
            return;
        }

        System.out.print("Enter the file name for the sales report (without extension): ");
        String fileName = sc.nextLine().trim();

        if (fileName.isEmpty()) {
            fileName = "sales_report_download";
        }

        String downloadFile = "C:\\Users\\Kent Louie Gabriel\\Desktop\\IS1BG1-FP-GroupNo1\\" + fileName + ".txt";

        try (BufferedReader br = new BufferedReader(new FileReader(salesReportFile));
                BufferedWriter bw = new BufferedWriter(new FileWriter(downloadFile))) {

            String line;
            bw.write("=== TECHNO KING'S SALES REPORT ===\n");
            bw.write("Generated on: "
                    + new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date()) + "\n\n");

            bw.write(String.format("%-25s | %-15s | %-20s | %-8s | %-10s | %-10s | %-18s\n",
                    "Date & Time", "Customer", "Product", "Qty", "Price", "Subtotal", "Payment Method"));
            bw.write("=".repeat(120) + "\n");

            String[] productNames = new String[100];
            int[] productQuantities = new int[100];
            int productCount = 0;

            String[] salesDates = new String[100];
            double[] dailyTotals = new double[100];
            int dateCount = 0;

            double totalSales = 0.0;

            br.readLine();

            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 7) {
                    String dateTime = parts[0];
                    String date = dateTime.split(" ")[0];
                    String product = parts[2];
                    int quantity = Integer.parseInt(parts[3]);
                    double price = Double.parseDouble(parts[4]);
                    double subtotal = Double.parseDouble(parts[5]);

                    String row = String.format("%-25s | %-15s | %-20s | %-8d | %-10.2f | %-10.2f | %-18s",
                            dateTime, parts[1], product, quantity, price, subtotal, parts[6]);
                    bw.write(row + "\n");

                    totalSales += subtotal;

                    boolean productFound = false;
                    for (int i = 0; i < productCount; i++) {
                        if (productNames[i].equals(product)) {
                            productQuantities[i] += quantity;
                            productFound = true;
                            break;
                        }
                    }
                    if (!productFound && productCount < productNames.length) {
                        productNames[productCount] = product;
                        productQuantities[productCount] = quantity;
                        productCount++;
                    }

                    boolean dateFound = false;
                    for (int i = 0; i < dateCount; i++) {
                        if (salesDates[i].equals(date)) {
                            dailyTotals[i] += subtotal;
                            dateFound = true;
                            break;
                        }
                    }
                    if (!dateFound && dateCount < salesDates.length) {
                        salesDates[dateCount] = date;
                        dailyTotals[dateCount] = subtotal;
                        dateCount++;
                    }
                }
            }

            bw.write("=".repeat(120) + "\n");

            bw.write(String.format("\nTotal Sales: PHP %.2f\n", totalSales));

            String mostPopularProduct = "";
            int highestQty = 0;
            for (int i = 0; i < productCount; i++) {
                if (productQuantities[i] > highestQty) {
                    highestQty = productQuantities[i];
                    mostPopularProduct = productNames[i];
                }
            }
            bw.write(String.format("Most Popular Product: %s (Sold: %d)\n", mostPopularProduct, highestQty));

            bw.write("\nSales Trend (Total Sales Per Day):\n");
            bw.write("=".repeat(50) + "\n");
            for (int i = 0; i < dateCount; i++) {
                bw.write(String.format(" %s: PHP %.2f\n", salesDates[i], dailyTotals[i]));
            }
            bw.write("=".repeat(50) + "\n");

            bw.write("\nProduct Sales:\n");
            for (int i = 0; i < productCount; i++) {
                bw.write(String.format("%-20s - Sold: %d\n", productNames[i], productQuantities[i]));
            }

            System.out.println("Sales report successfully generated!");
            System.out.println("File saved at: " + downloadFile);

        } catch (IOException e) {
            System.out.println("Error generating sales report: " + e.getMessage());
        }
    }

    static void loadSalesReport() {
        File file = new File(salesReportFile);

        if (!file.exists() || file.length() == 0) {
            System.out.println("No sales report found.");
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(salesReportFile))) {
            String line;

            System.out.println("\n Sales Report (Admin View)");
            System.out.println("=".repeat(120));

            String header = String.format("%-25s | %-15s | %-20s | %-8s | %-10s | %-10s | %-18s",
                    "Date & Time", "Customer", "Product", "Qty", "Price", "Subtotal", "Payment Method");
            System.out.println(header);
            System.out.println("-".repeat(header.length()));

            String[] productNames = new String[MAX];
            int[] productQuantities = new int[MAX];
            int productCount = 0;
            String[] salesDates = new String[MAX];
            double[] dailyTotals = new double[MAX];
            int dateCount = 0;
            double totalSales = 0.0;

            br.readLine(); // Skip header

            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 7) {
                    String dateTime = parts[0]; // Keep date and time together
                    String date = dateTime.split(" ")[0]; // para maalis ung time
                    String customer = parts[1];
                    String product = parts[2];
                    int quantity = Integer.parseInt(parts[3]);
                    double price = Double.parseDouble(parts[4]);
                    double subtotal = Double.parseDouble(parts[5]);
                    String paymentMethod = parts[6];

                    // Print each row
                    String row = String.format("%-25s | %-15s | %-20s | %-8d | %-10.2f | %-10.2f | %-18s",
                            dateTime, customer, product, quantity, price, subtotal, paymentMethod);
                    System.out.println(row);

                    // Update total sales
                    totalSales += subtotal;

                    // Track product sales
                    boolean productFound = false;
                    for (int i = 0; i < productCount; i++) {
                        if (productNames[i].equals(product)) {
                            productQuantities[i] += quantity;
                            productFound = true;
                            break;
                        }
                    }
                    // If product not found, add it to the list
                    if (!productFound && productCount < productNames.length) { // Para di mag overflow
                        productNames[productCount] = product; // Store unique product name
                        productQuantities[productCount] = quantity; // Store quantity sold
                        productCount++; // Increment product count
                    }

                    // Track sales by date
                    boolean dateFound = false;
                    for (int i = 0; i < dateCount; i++) {
                        if (salesDates[i].equals(date)) {
                            dailyTotals[i] += subtotal;
                            dateFound = true;
                            break;
                        }
                    }
                    if (!dateFound && dateCount < salesDates.length) { // Prevent overflow
                        salesDates[dateCount] = date; // Store date
                        dailyTotals[dateCount] = subtotal; // Store subtotal for the date
                        dateCount++; // Increment date count
                    }
                }
            }

            System.out.println("=".repeat(header.length()));

            // Total Sales
            System.out.printf("\n Total Sales: PHP %.2f\n", totalSales);

            // Most Popular Product
            String mostPopularProduct = "";
            int highestQty = 0;
            for (int i = 0; i < productCount; i++) {
                if (productQuantities[i] > highestQty) {
                    highestQty = productQuantities[i];
                    mostPopularProduct = productNames[i];
                }
            }
            System.out.printf(" Most Popular Product: %s (Sold: %d)\n", mostPopularProduct, highestQty);

            // Sales Trend by Date
            System.out.println("\n Sales Trend (Total Sales Per Day):");
            System.out.println("=".repeat(50));
            for (int i = 0; i < dateCount; i++) {
                System.out.printf(" %s: PHP %.2f\n", salesDates[i], dailyTotals[i]);
            }
            System.out.println("=".repeat(50));

            System.out.println("\n Product Sales:");
            for (int i = 0; i < productCount; i++) {
                System.out.printf("%-20s - Sold: %d\n", productNames[i], productQuantities[i]);
            }

        } catch (IOException e) {
            System.out.println(" Error reading sales report: " + e.getMessage());
        }

        System.out.println("\nOptions:");
        System.out.println("1. Generate Downloadable Sales Report");
        System.out.println("2. Clear Sales Report");
        System.out.println("3. Back to Admin Menu");
        System.out.print("Choose: ");
        String choice = sc.nextLine().trim();

        switch (choice) {
            case "1":
                generateDownloadableSalesReport();
                break;
            case "2":
                clearFile(salesReportFile, "Sales Report");
                break;
            case "3":
                return;
            default:
                System.out.println("Invalid option. Please try again.");
        }
    }

    static String encryptPassword(String password) {
        Random random = new Random();
        String encrypted = "";

        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);
            int randomShift = random.nextInt(70) + 1;
            encrypted += (char) (c + randomShift);
            encrypted += (char) ('!' + randomShift);
        }

        return encrypted;
    }

    static String decryptPassword(String encryptedPassword) {
        String decrypted = "";

        for (int i = 0; i < encryptedPassword.length(); i += 2) {
            char c = encryptedPassword.charAt(i);
            char marker = encryptedPassword.charAt(i + 1);
            int randomShift = marker - '!';
            decrypted += (char) (c - randomShift);
        }
        return decrypted;
    }

}
