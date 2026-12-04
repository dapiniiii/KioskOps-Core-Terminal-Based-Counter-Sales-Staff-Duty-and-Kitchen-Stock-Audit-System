import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class Main {
    private static final String STORE_ID = "KIOSK-01";
    private static final String STORE_PASS = "KioskOps2026";
    private static final String MANAGER_PIN = "1234";

    private static List<MenuItem> menu = new ArrayList<>();
    private static Map<String, RawSupplyItem> inventory = new LinkedHashMap<>();
    private static List<StaffMember> teamMembers = new ArrayList<>();
    private static List<Order> salesHistory = new ArrayList<>();

    private static StaffMember activeStaff = null;
    private static int orderCounter = 1001;

    public static void main(String[] args) {
        initializeData();
        loadInventoryFromFile();

        Scanner scanner = new Scanner(System.in);

        while (true) {
            clearScreen();
            printHeader("SYSTEM SIGN-IN", "KIOSKOPS CORE TERMINAL");
            System.out.print("Store Account ID : ");
            String id = scanner.nextLine().trim();
            System.out.print("Password         : ");
            String pass = scanner.nextLine().trim();

            if (id.equals(STORE_ID) && pass.equals(STORE_PASS)) {
                break;
            }
            pause(scanner, "Invalid credentials.");
        }

        staffDutyMenu(scanner, false);

        boolean running = true;
        while (running) {
            clearScreen();
            printHeader("MAIN MENU", "MAIN OPERATIONS MENU");
            System.out.printf("Store: %s | Staff: %s | Status: %s%n",
                STORE_ID,
                activeStaff != null ? activeStaff.getName() : "None",
                activeStaff != null ? activeStaff.getCurrentStatus() : "OFF");
            System.out.println("--------------------------------------------------");
            System.out.println("[1] New Counter Order");
            System.out.println("[2] Daily Closing Physical Count");
            System.out.println("[3] Manager Panel (PIN Required)");
            System.out.println("[4] Staff Time Clock");
            System.out.println("[5] Exit");
            System.out.println("--------------------------------------------------");
            System.out.print("Select (1-5): ");

            switch (scanner.nextLine().trim()) {
                case "1":
                    handleNewOrder(scanner);
                    break;
                case "2":
                    handleDailyClosingCount(scanner);
                    break;
                case "3":
                    handleManagerPanel(scanner);
                    break;
                case "4":
                    staffDutyMenu(scanner, true);
                    break;
                case "5":
                    clearScreen();
                    System.out.println("System closed.");
                    running = false;
                    break;
                default:
                    pause(scanner, "Invalid choice.");
            }
        }
        scanner.close();
    }

    private static void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    private static void printHeader(String location, String title) {
        System.out.println("==================================================");
        System.out.println("LOCATION: " + location);
        System.out.println("==================================================");
        System.out.println("  " + title);
        System.out.println("==================================================");
    }

    private static void pause(Scanner scanner, String msg) {
        if (!msg.isEmpty()) {
            System.out.println("\n" + msg);
        }
        System.out.print("Press Enter to continue...");
        scanner.nextLine();
    }

    private static void initializeData() {
        teamMembers.add(new StaffMember("STF-001", "Staff Cashier 1", "Barista / Cashier"));
        teamMembers.add(new StaffMember("STF-002", "Staff Cashier 2", "Counter Crew"));

        menu.add(new MenuItem(101, "Americano (Hot/Iced)", 85.00, "Coffee"));
        menu.add(new MenuItem(102, "Cafe Latte (Hot/Iced)", 110.00, "Coffee"));
        menu.add(new MenuItem(103, "Caramel Macchiato", 130.00, "Coffee"));
        menu.add(new MenuItem(104, "Classic Milk Tea", 95.00, "Milk Tea"));
        menu.add(new MenuItem(105, "Brown Sugar Milk Tea", 115.00, "Milk Tea"));
        menu.add(new MenuItem(106, "Matcha Latte", 125.00, "Milk Tea"));
        menu.add(new MenuItem(107, "Ham & Cheese Croissant", 90.00, "Snacks"));
        menu.add(new MenuItem(108, "Chocolate Fudge Brownie", 75.00, "Snacks"));

        inventory.put("INV-001", new RawSupplyItem("INV-001", "Arabica Coffee Beans", "kg", 50, 10));
        inventory.put("INV-002", new RawSupplyItem("INV-002", "Fresh Whole Milk", "carton", 40, 8));
        inventory.put("INV-003", new RawSupplyItem("INV-003", "Brown Sugar Syrup", "bottle", 30, 5));
        inventory.put("INV-004", new RawSupplyItem("INV-004", "Matcha Powder", "kg", 15, 3));
        inventory.put("INV-005", new RawSupplyItem("INV-005", "Tapioca Pearls", "kg", 25, 6));
        inventory.put("INV-006", new RawSupplyItem("INV-006", "Pastry Bakery Stock", "pcs", 60, 15));
    }

    private static void loadInventoryFromFile() {
        File file = new File("inventory.txt");
        if (!file.exists()) {
            saveInventoryToFile();
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split("\\|");
                if (parts.length == 5) {
                    inventory.put(parts[0].trim(), new RawSupplyItem(
                        parts[0].trim(), parts[1].trim(), parts[2].trim(),
                        Integer.parseInt(parts[3].trim()), Integer.parseInt(parts[4].trim())
                    ));
                }
            }
        } catch (Exception e) {
        }
    }

    private static void saveInventoryToFile() {
        try (PrintWriter pw = new PrintWriter(new FileWriter("inventory.txt"))) {
            for (RawSupplyItem item : inventory.values()) {
                pw.printf("%s|%s|%s|%d|%d%n",
                    item.getItemCode(), item.getItemName(), item.getUnitOfMeasure(),
                    item.getCurrentStock(), item.getReorderThreshold());
            }
        } catch (IOException e) {
            System.out.println("Error saving inventory: " + e.getMessage());
        }
    }

    private static void logStaffAction(String logLine) {
        try (PrintWriter pw = new PrintWriter(new FileWriter("staff.txt", true))) {
            pw.println(logLine);
        } catch (IOException e) {
            System.out.println("Error logging staff duty: " + e.getMessage());
        }
    }

    private static void logSaleToFile(Order order) {
        try (PrintWriter pw = new PrintWriter(new FileWriter("sales.txt", true))) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            pw.printf("ORDER|%s|%s|%.2f|%.2f|%s|%s%n",
                order.getOrderNumber(),
                order.getTimestamp().format(formatter),
                order.computeGross(),
                order.computeNetTotal(),
                order.getDiscount().getDiscountType(),
                order.getPayment().getPaymentDetails());
        } catch (IOException e) {
            System.out.println("Error logging sale: " + e.getMessage());
        }
    }

    private static void staffDutyMenu(Scanner scanner, boolean allowBack) {
        int staffIndex = -1;
        while (true) {
            clearScreen();
            printHeader("MAIN MENU > STAFF DUTY", "STAFF SHIFT DUTY SELECTOR");
            for (int i = 0; i < teamMembers.size(); i++) {
                StaffMember sm = teamMembers.get(i);
                System.out.printf("[%d] %s (%s | Status: %s)%n",
                    i + 1, sm.getName(), sm.getStaffId(), sm.getCurrentStatus());
            }
            if (allowBack) {
                System.out.println("[0] Back to Main Menu");
            }
            System.out.println("--------------------------------------------------");
            System.out.print("Select Staff: ");
            String input = scanner.nextLine().trim();

            if (allowBack && input.equals("0")) return;

            try {
                int sel = Integer.parseInt(input);
                if (sel >= 1 && sel <= teamMembers.size()) {
                    staffIndex = sel - 1;
                    break;
                }
                pause(scanner, "Invalid selection.");
            } catch (Exception e) {
                pause(scanner, "Enter a valid number.");
            }
        }

        StaffMember selected = teamMembers.get(staffIndex);
        while (true) {
            clearScreen();
            printHeader("MAIN MENU > STAFF DUTY > ACTION", "SHIFT ACTION: " + selected.getName());
            System.out.println("[1] Time-In");
            System.out.println("[2] Break");
            System.out.println("[3] Time-Out");
            if (allowBack) {
                System.out.println("[0] Back to Main Menu");
            }
            System.out.println("--------------------------------------------------");
            System.out.print("Select Action: ");
            String actionStr = scanner.nextLine().trim();

            if (allowBack && actionStr.equals("0")) return;

            String newStatus = null;
            if (actionStr.equals("1")) newStatus = "TIME_IN";
            else if (actionStr.equals("2")) newStatus = "BREAK";
            else if (actionStr.equals("3")) newStatus = "TIME_OUT";

            if (newStatus != null) {
                selected.updateStatus(newStatus);
                activeStaff = selected;
                String logLine = selected.getLogLine();
                logStaffAction(logLine);
                pause(scanner, "Logged: " + logLine);
                return;
            }
            pause(scanner, "Invalid action.");
        }
    }

    private static void handleNewOrder(Scanner scanner) {
        Order order = new Order("ORD-" + (orderCounter++));

        while (true) {
            clearScreen();
            printHeader("MAIN MENU > NEW ORDER > ITEMS", "ORDER: " + order.getOrderNumber());
            for (MenuItem item : menu) {
                item.displayItem();
            }
            System.out.println("--------------------------------------------------");
            System.out.printf("Cart Items: %d | Running Gross: PHP %.2f%n",
                order.getItems().size(), order.computeGross());
            System.out.println("[1] Checkout   [0] Cancel to Main Menu");
            System.out.println("--------------------------------------------------");
            System.out.print("Enter Item Code (or 1 / 0): ");
            String input = scanner.nextLine().trim();

            if (input.equals("0")) return;
            if (input.equals("1")) {
                if (order.getItems().isEmpty()) {
                    pause(scanner, "Cart is empty.");
                    continue;
                }
                break;
            }

            try {
                int code = Integer.parseInt(input);
                MenuItem selectedItem = null;
                for (MenuItem item : menu) {
                    if (item.getItemCode() == code) {
                        selectedItem = item;
                        break;
                    }
                }
                if (selectedItem == null) {
                    pause(scanner, "Item code not found.");
                    continue;
                }

                System.out.print("Quantity for " + selectedItem.getItemName() + " (0 to skip): ");
                int qty = Integer.parseInt(scanner.nextLine().trim());
                if (qty == 0) continue;
                if (qty < 0) {
                    pause(scanner, "Quantity must be positive.");
                    continue;
                }
                order.addItem(selectedItem, qty);
            } catch (Exception e) {
                pause(scanner, "Invalid numeric input.");
            }
        }

        while (true) {
            clearScreen();
            printHeader("MAIN MENU > NEW ORDER > DISCOUNT", "SELECT DISCOUNT");
            System.out.printf("Gross Subtotal: PHP %.2f%n", order.computeGross());
            System.out.println("--------------------------------------------------");
            System.out.println("[1] None (Regular - 12% VAT Included)");
            System.out.println("[2] Senior Citizen (20% Off + 12% VAT Exempt)");
            System.out.println("[3] PWD (20% Off + 12% VAT Exempt)");
            System.out.println("[0] Cancel to Main Menu");
            System.out.println("--------------------------------------------------");
            System.out.print("Select: ");
            String discChoice = scanner.nextLine().trim();

            if (discChoice.equals("0")) return;
            if (discChoice.equals("1")) {
                order.setDiscount(new ZeroDiscount());
                break;
            } else if (discChoice.equals("2")) {
                System.out.print("Senior Citizen OSCA ID (0 to cancel): ");
                String id = scanner.nextLine().trim();
                if (id.equals("0")) return;
                if (id.isEmpty()) {
                    pause(scanner, "OSCA ID is required.");
                    continue;
                }
                order.setDiscount(new SeniorCitizenDiscount(id));
                break;
            } else if (discChoice.equals("3")) {
                System.out.print("PWD ID Number (0 to cancel): ");
                String id = scanner.nextLine().trim();
                if (id.equals("0")) return;
                if (id.isEmpty()) {
                    pause(scanner, "PWD ID is required.");
                    continue;
                }
                order.setDiscount(new PWDDiscount(id));
                break;
            } else {
                pause(scanner, "Invalid choice.");
            }
        }

        double netDue = order.computeNetTotal();
        Payment payment = null;

        while (true) {
            clearScreen();
            printHeader("MAIN MENU > NEW ORDER > PAYMENT", "PAYMENT CHANNEL");
            System.out.printf("TOTAL AMOUNT DUE: PHP %.2f%n", netDue);
            System.out.println("--------------------------------------------------");
            System.out.println("[1] Cash");
            System.out.println("[2] GCash");
            System.out.println("[3] GrabFood");
            System.out.println("[4] Foodpanda");
            System.out.println("[0] Cancel to Main Menu");
            System.out.println("--------------------------------------------------");
            System.out.print("Select: ");
            String payChoice = scanner.nextLine().trim();

            if (payChoice.equals("0")) return;

            if (payChoice.equals("1")) {
                try {
                    System.out.print("Cash Tendered (PHP): ");
                    double tendered = Double.parseDouble(scanner.nextLine().trim());
                    if (tendered >= netDue) {
                        payment = new CashPayment(netDue, tendered);
                        break;
                    }
                    pause(scanner, String.format("Insufficient cash. Minimum: PHP %.2f", netDue));
                } catch (Exception e) {
                    pause(scanner, "Invalid amount.");
                }
            } else if (payChoice.equals("2") || payChoice.equals("3") || payChoice.equals("4")) {
                String provider = payChoice.equals("2") ? "GCash" : payChoice.equals("3") ? "GrabFood" : "Foodpanda";
                System.out.print(provider + " Reference/Order No. (min 4 chars): ");
                String refNum = scanner.nextLine().trim();
                payment = new PlatformPayment(netDue, provider, refNum);
                if (payment.processPayment()) {
                    break;
                }
                pause(scanner, "Invalid reference number.");
            } else {
                pause(scanner, "Invalid choice.");
            }
        }

        payment.processPayment();
        order.setPayment(payment);
        salesHistory.add(order);
        logSaleToFile(order);

        clearScreen();
        printHeader("MAIN MENU > NEW ORDER > RECEIPT", "TRANSACTION COMPLETE");
        order.printReceipt();
        pause(scanner, "Saved to sales.txt.");
    }

    private static void handleDailyClosingCount(Scanner scanner) {
        clearScreen();
        printHeader("MAIN MENU > DAILY STOCK AUDIT", "CLOSING PHYSICAL INVENTORY COUNT");
        System.out.println("Enter observed closing count (type 'cancel' to abort):\n");

        Map<String, Integer> tempCounts = new LinkedHashMap<>();
        for (RawSupplyItem item : inventory.values()) {
            while (true) {
                try {
                    System.out.printf("[%s] %s (System: %d %s) -> Closing Count: ",
                        item.getItemCode(), item.getItemName(), item.getCurrentStock(), item.getUnitOfMeasure());
                    String raw = scanner.nextLine().trim();
                    if (raw.equalsIgnoreCase("cancel")) return;
                    int count = Integer.parseInt(raw);
                    if (count >= 0) {
                        tempCounts.put(item.getItemCode(), count);
                        break;
                    }
                    System.out.println("Count cannot be negative.");
                } catch (Exception e) {
                    System.out.println("Enter a valid integer.");
                }
            }
        }

        clearScreen();
        printHeader("MAIN MENU > DAILY STOCK AUDIT > SUMMARY", "CONSUMPTION SUMMARY");
        for (RawSupplyItem item : inventory.values()) {
            int newCount = tempCounts.get(item.getItemCode());
            int used = Math.max(0, item.getCurrentStock() - newCount);
            item.recordClosingCount(newCount);
            System.out.printf("%-24s | Remaining: %3d %s | Used: %3d %s%n",
                item.getItemName(), newCount, item.getUnitOfMeasure(), used, item.getUnitOfMeasure());
        }
        saveInventoryToFile();
        pause(scanner, "Saved to inventory.txt.");
    }

    private static void handleManagerPanel(Scanner scanner) {
        clearScreen();
        printHeader("MAIN MENU > MANAGER AUTH", "MANAGER PIN");
        System.out.print("Enter Manager PIN (0 to go back): ");
        String pin = scanner.nextLine().trim();
        if (pin.equals("0")) return;
        if (!pin.equals(MANAGER_PIN)) {
            pause(scanner, "Access Denied.");
            return;
        }

        while (true) {
            clearScreen();
            printHeader("MAIN MENU > MANAGER PANEL", "MANAGER ADMINISTRATION");
            System.out.println("[1] Restock Supply Delivery");
            System.out.println("[2] Log Spoilage / Damage");
            System.out.println("[3] View Low-Stock Warnings");
            System.out.println("[4] Display BIR-Style Z-Reading Report");
            System.out.println("[0] Back to Main Menu");
            System.out.println("--------------------------------------------------");
            System.out.print("Select: ");
            String mChoice = scanner.nextLine().trim();

            if (mChoice.equals("0")) return;

            if (mChoice.equals("1") || mChoice.equals("2")) {
                boolean isRestock = mChoice.equals("1");
                clearScreen();
                printHeader("MANAGER PANEL > " + (isRestock ? "RESTOCK" : "SPOILAGE"),
                    isRestock ? "RESTOCK SUPPLY DELIVERY" : "LOG SPOILAGE / WASTE");
                for (RawSupplyItem item : inventory.values()) {
                    System.out.printf("[%s] %-24s | Stock: %d %s%n",
                        item.getItemCode(), item.getItemName(), item.getCurrentStock(), item.getUnitOfMeasure());
                }
                System.out.println("--------------------------------------------------");
                System.out.print("Item Code (0 to go back): ");
                String code = scanner.nextLine().trim().toUpperCase();
                if (code.equals("0")) continue;

                if (inventory.containsKey(code)) {
                    try {
                        System.out.print("Quantity: ");
                        int qty = Integer.parseInt(scanner.nextLine().trim());
                        if (isRestock) {
                            inventory.get(code).addDelivery(qty);
                        } else {
                            inventory.get(code).logSpoilage(qty);
                        }
                        saveInventoryToFile();
                        pause(scanner, "Updated stock: " + inventory.get(code).getCurrentStock());
                    } catch (Exception e) {
                        pause(scanner, "Invalid quantity.");
                    }
                } else {
                    pause(scanner, "Item code not found.");
                }
            } else if (mChoice.equals("3")) {
                clearScreen();
                printHeader("MANAGER PANEL > ALERTS", "LOW-STOCK WARNINGS");
                boolean alerts = false;
                for (RawSupplyItem item : inventory.values()) {
                    if (item.isLowStock()) {
                        System.out.printf("LOW STOCK: %s (%s) -> %d %s left (Min: %d)%n",
                            item.getItemName(), item.getItemCode(), item.getCurrentStock(),
                            item.getUnitOfMeasure(), item.getReorderThreshold());
                        alerts = true;
                    }
                }
                if (!alerts) {
                    System.out.println("All inventory stock levels are normal.");
                }
                pause(scanner, "");
            } else if (mChoice.equals("4")) {
                clearScreen();
                printHeader("MANAGER PANEL > Z-READING", "BIR-STYLE Z-READING SALES REPORT");
                displayZReading();
                pause(scanner, "");
            } else {
                pause(scanner, "Invalid choice.");
            }
        }
    }

    private static void displayZReading() {
        System.out.println("Store ID: " + STORE_ID + " | Date: " + LocalDate.now());
        System.out.println("--------------------------------------------------");

        double totalGross = 0, totalDiscount = 0, totalNet = 0;
        double totalVatExemptSales = 0, totalVatableSales = 0, totalVatCollected = 0;
        int countCash = 0, countGCash = 0, countGrab = 0, countPanda = 0;
        double amtCash = 0, amtGCash = 0, amtGrab = 0, amtPanda = 0;

        for (Order o : salesHistory) {
            double gross = o.computeGross();
            double net = o.computeNetTotal();
            double disc = o.getDiscount().computeDiscount(gross);

            totalGross += gross;
            totalDiscount += disc;
            totalNet += net;

            if (o.getDiscount() instanceof SeniorCitizenDiscount || o.getDiscount() instanceof PWDDiscount) {
                totalVatExemptSales += net;
            } else {
                double vatable = net / 1.12;
                totalVatableSales += vatable;
                totalVatCollected += (net - vatable);
            }

            String channel = o.getPayment().getPaymentChannel();
            if (channel.equalsIgnoreCase("Cash")) { countCash++; amtCash += net; }
            else if (channel.equalsIgnoreCase("GCash")) { countGCash++; amtGCash += net; }
            else if (channel.equalsIgnoreCase("GrabFood")) { countGrab++; amtGrab += net; }
            else if (channel.equalsIgnoreCase("Foodpanda")) { countPanda++; amtPanda += net; }
        }

        System.out.printf("Total Transactions           : %d%n", salesHistory.size());
        System.out.printf("GROSS SALES                  : PHP %,.2f%n", totalGross);
        System.out.printf("TOTAL STATUTORY DISCOUNTS    :-PHP %,.2f%n", totalDiscount);
        System.out.printf("NET SALES                    : PHP %,.2f%n", totalNet);
        System.out.println("--------------------------------------------------");
        System.out.printf("VATable Sales                : PHP %,.2f%n", totalVatableSales);
        System.out.printf("VAT Collected (12%%)          : PHP %,.2f%n", totalVatCollected);
        System.out.printf("VAT-Exempt Sales             : PHP %,.2f%n", totalVatExemptSales);
        System.out.println("--------------------------------------------------");
        System.out.printf("Cash      (%2d tx) : PHP %,.2f%n", countCash, amtCash);
        System.out.printf("GCash     (%2d tx) : PHP %,.2f%n", countGCash, amtGCash);
        System.out.printf("GrabFood  (%2d tx) : PHP %,.2f%n", countGrab, amtGrab);
        System.out.printf("Foodpanda (%2d tx) : PHP %,.2f%n", countPanda, amtPanda);
        System.out.println("==================================================");
    }
}