import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class Main {
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n=== Bank Management System ===");
            System.out.println("1. Admin Login");
            System.out.println("2. Customer Register");
            System.out.println("3. Customer Login");
            System.out.println("4. Exit");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            sc.nextLine(); // consume newline

            switch (choice) {
                case 1 -> adminLogin();
                case 2 -> customerRegister();
                case 3 -> customerLogin();
                case 4 -> {
                    System.out.println("Exiting...");
                    return;
                }
                default -> System.out.println("Invalid choice!");
            }
        }
    }

    // Admin login and menu
    static void adminLogin() {
        System.out.print("Enter admin username: ");
        String username = sc.nextLine();
        System.out.print("Enter admin password: ");
        String password = sc.nextLine();

        try (Connection conn = DB.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT * FROM admin WHERE username=? AND password=?");
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                System.out.println("Login successful!");
                adminMenu();
            } else {
                System.out.println("Invalid username or password.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void adminMenu() {
        while (true) {
            System.out.println("\n--- Admin Menu ---");
            System.out.println("1. View Customers");
            System.out.println("2. Delete Customer");
            System.out.println("3. View Transactions");
            System.out.println("4. Logout");
            System.out.print("Enter choice: ");
            int ch = sc.nextInt();
            sc.nextLine();

            switch (ch) {
                case 1 -> viewCustomers();
                case 2 -> deleteCustomer();
                case 3 -> viewTransactions();
                case 4 -> {
                    System.out.println("Logging out...");
                    return;
                }
                default -> System.out.println("Invalid choice!");
            }
        }
    }

    static void viewCustomers() {
        try (Connection conn = DB.getConnection()) {
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM customers");
            ResultSet rs = ps.executeQuery();
            System.out.println("\nID | Name | Username | Balance");
            while (rs.next()) {
                System.out.printf("%d | %s | %s | %.2f\n",
                        rs.getInt("cust_id"),
                        rs.getString("name"),
                        rs.getString("username"),
                        rs.getDouble("balance"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void deleteCustomer() {
        System.out.print("Enter customer ID to delete: ");
        int id = sc.nextInt();
        sc.nextLine();
        try (Connection conn = DB.getConnection()) {
            PreparedStatement ps = conn.prepareStatement("DELETE FROM customers WHERE cust_id=?");
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            if (rows > 0) System.out.println("Customer deleted successfully.");
            else System.out.println("Customer not found.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void viewTransactions() {
        try (Connection conn = DB.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT t.txn_id, c.name, t.txn_type, t.amount, t.txn_date " +
                            "FROM transactions t JOIN customers c ON t.cust_id = c.cust_id");
            ResultSet rs = ps.executeQuery();
            System.out.println("\nTxnID | Customer | Type | Amount | Date");
            while (rs.next()) {
                System.out.printf("%d | %s | %s | %.2f | %s\n",
                        rs.getInt("txn_id"),
                        rs.getString("name"),
                        rs.getString("txn_type"),
                        rs.getDouble("amount"),
                        rs.getTimestamp("txn_date").toString());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Customer registration
    static void customerRegister() {
        System.out.print("Enter name: ");
        String name = sc.nextLine();
        System.out.print("Enter username: ");
        String username = sc.nextLine();
        System.out.print("Enter password: ");
        String password = sc.nextLine();

        try (Connection conn = DB.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO customers(name, username, password) VALUES(?,?,?)");
            ps.setString(1, name);
            ps.setString(2, username);
            ps.setString(3, password);
            ps.executeUpdate();
            System.out.println("Registration successful!");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // Customer login and menu
    static void customerLogin() {
        System.out.print("Enter username: ");
        String username = sc.nextLine();
        System.out.print("Enter password: ");
        String password = sc.nextLine();

        try (Connection conn = DB.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT * FROM customers WHERE username=? AND password=?");
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int custId = rs.getInt("cust_id");
                System.out.println("Login successful!");
                customerMenu(custId);
            } else {
                System.out.println("Invalid username or password.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void customerMenu(int custId) {
        while (true) {
            System.out.println("\n--- Customer Menu ---");
            System.out.println("1. Deposit");
            System.out.println("2. Withdraw");
            System.out.println("3. View Balance");
            System.out.println("4. Logout");
            System.out.print("Enter choice: ");
            int ch = sc.nextInt();
            sc.nextLine();

            switch (ch) {
                case 1 -> deposit(custId);
                case 2 -> withdraw(custId);
                case 3 -> viewBalance(custId);
                case 4 -> {
                    System.out.println("Logging out...");
                    return;
                }
                default -> System.out.println("Invalid choice!");
            }
        }
    }

    static void deposit(int custId) {
        System.out.print("Enter amount to deposit: ");
        double amt = sc.nextDouble();
        sc.nextLine();
        try (Connection conn = DB.getConnection()) {
            conn.setAutoCommit(false);

            PreparedStatement ps1 = conn.prepareStatement(
                    "SELECT balance FROM customers WHERE cust_id=?");
            ps1.setInt(1, custId);
            ResultSet rs = ps1.executeQuery();
            double balance = 0;
            if (rs.next()) balance = rs.getDouble("balance");
            double newBalance = balance + amt;

            PreparedStatement ps2 = conn.prepareStatement(
                    "UPDATE customers SET balance=? WHERE cust_id=?");
            ps2.setDouble(1, newBalance);
            ps2.setInt(2, custId);
            ps2.executeUpdate();

            PreparedStatement ps3 = conn.prepareStatement(
                    "INSERT INTO transactions(cust_id, txn_type, amount) VALUES(?,?,?)");
            ps3.setInt(1, custId);
            ps3.setString(2, "Deposit");
            ps3.setDouble(3, amt);
            ps3.executeUpdate();

            conn.commit();
            System.out.println("Deposit successful! New balance: " + newBalance);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void withdraw(int custId) {
        System.out.print("Enter amount to withdraw: ");
        double amt = sc.nextDouble();
        sc.nextLine();
        try (Connection conn = DB.getConnection()) {
            conn.setAutoCommit(false);

            PreparedStatement ps1 = conn.prepareStatement(
                    "SELECT balance FROM customers WHERE cust_id=?");
            ps1.setInt(1, custId);
            ResultSet rs = ps1.executeQuery();
            double balance = 0;
            if (rs.next()) balance = rs.getDouble("balance");

            if (amt > balance) {
                System.out.println("Insufficient balance!");
                return;
            }

            double newBalance = balance - amt;
            PreparedStatement ps2 = conn.prepareStatement(
                    "UPDATE customers SET balance=? WHERE cust_id=?");
            ps2.setDouble(1, newBalance);
            ps2.setInt(2, custId);
            ps2.executeUpdate();

            PreparedStatement ps3 = conn.prepareStatement(
                    "INSERT INTO transactions(cust_id, txn_type, amount) VALUES(?,?,?)");
            ps3.setInt(1, custId);
            ps3.setString(2, "Withdraw");
            ps3.setDouble(3, amt);
            ps3.executeUpdate();

            conn.commit();
            System.out.println("Withdrawal successful! New balance: " + newBalance);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void viewBalance(int custId) {
        try (Connection conn = DB.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT balance FROM customers WHERE cust_id=?");
            ps.setInt(1, custId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                System.out.println("Current balance: " + rs.getDouble("balance"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}