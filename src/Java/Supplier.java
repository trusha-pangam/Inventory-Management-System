package Java;

import DBConnect.*;
import java.sql.*;
import java.util.*;

public class Supplier {

    int supplier_id;
    String supplier_username;
    String supplier_password;
    String supplier_contact;
    String supplier_email;
    String username;
    String password;
    PreparedStatement pst;
    int checkId;
    DbConnection db;
    Order o = new Order();
    Item i = new Item();
    Scanner sc = new Scanner(System.in);

    public Supplier() throws Exception {
        db = new DbConnection();
        db.dbConnect();
    }

    public Supplier(int supplier_id, String supplier_username, String supplier_contact, String supplier_email) throws Exception {
        this.supplier_id = supplier_id;
        this.supplier_username = supplier_username;
        this.supplier_contact = supplier_contact;
        this.supplier_email = supplier_email;
        db = new DbConnection();
        db.dbConnect();
    }

    // Creates an account for the supplier
    void createAccount() {
        try {

            System.out.println("Enter supplier username");
            supplier_username = sc.nextLine();
            
            // Password validation loop
            do {
                System.out.println("Enter password (minimum 6 characters)");
                supplier_password = sc.nextLine();
                if (supplier_password.length() < 6) {
                    System.out.println("Password must be at least 6 characters long. Please try again.");
                }
            } while (supplier_password.length() < 6);
            
            // Contact validation loop
            boolean validContact = false;
            do {
                try {
                    System.out.println("Enter contact (10 digits)");
                    supplier_contact = sc.nextLine();
                    if (supplier_contact.length() != 10 || !supplier_contact.matches("\\d{10}")) {
                        throw new InvalidContactException("Invalid Contact number (Must be exactly 10 digits)");
                    }
                    validContact = true;
                } catch (InvalidContactException e) {
                    System.out.println(e.getMessage());
                }
            } while (!validContact);
            
            System.out.println("Enter email");
            supplier_email = sc.nextLine();
            String insert = "Insert into supplier (supplier_username,supplier_password,supplier_contact,supplier_email) values(?,?,?,?)";
            pst = db.con.prepareStatement(insert);
            pst.setString(1, supplier_username);
            pst.setString(2, supplier_password);
            pst.setString(3, supplier_contact);
            pst.setString(4, supplier_email);
            int rs = pst.executeUpdate();
            if (rs > 0) {
                System.out.println("Insert success");
            } else {
                System.out.println("Insert fail");
            }
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    // /Updates the dtails of the supplier
    void updateAccount(String username) {
        try {

            System.out.println("Enter new contact");
            long newContact = sc.nextLong();
            String update = "update supplier set supplier_contact=? where supplier_username=?";
            pst = db.con.prepareStatement(update);
            pst.setLong(1, newContact);
            pst.setString(2, username);
            int rs = pst.executeUpdate();
            if (rs > 0) {
                System.out.println("Update success");
            } else {
                System.out.println("Update fail");
            }
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    // Deletes account using supplier_id
    void deleteAccount(String username) {
        try {

            String delete = "delete from Supplier where supplier_username=?";
            pst = db.con.prepareStatement(delete);
            pst.setString(1, username);
            int rs = pst.executeUpdate();
            if (rs > 0) {
                System.out.println("Delete success");
            } else {
                System.out.println("Delete fail");
            }
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    // Displays the details using supplier id
    void viewAccount(String username) {
        try {

            String select = "select * from supplier where supplier_username=?";
            pst = db.con.prepareStatement(select);
            pst.setString(1, username);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                System.out.println("--------Account Details--------");
                System.out.println("Supplier ID: " + rs.getInt("supplier_id"));
                System.out.println("Supplier name: " + rs.getString("supplier_name"));
                System.out.println("Supplier phone: " + rs.getLong("supplier_contact"));
                System.out.println("Supplier email: " + rs.getString("supplier_email"));
                System.out.println("----------------------------------------------------------");

            }
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    void getOrderDetails() {
        try {
            System.out.println("Enter supplier_id");
            int suppId = sc.nextInt();
            String select = "select * from orders where supplier_id=?";
            pst = db.con.prepareStatement(select);
            pst.setInt(1, suppId);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                System.out.println("----------Orders----------");
                System.out.println("Order ID: " + rs.getInt("order_id"));
                System.out.println("Order name " + rs.getString("order_name"));
                System.out.println("Order quantity: " + rs.getInt("order_quantity"));
                System.out.println("Order amount: " + rs.getDouble("order_amount"));
                System.out.println("Order  date: " + rs.getString("order_date"));
                System.out.println("-----------------------------------------------------------");

            }

        } catch (Exception e) {
            System.out.println(e);
        }

    }

    // Helps suplier login or create an account
    void supplierLogin() {
        int choice;
        try {
            do {
                System.out.println("Do you have an account");
                System.out.println("Enter 1 for Yes");
                System.out.println("Enter 2 for No");
                System.out.println("Enter 3 to Exit");
                choice = sc.nextInt();
                sc.nextLine();
                switch (choice) {
                    case 1:
                        System.out.println("Please enter your supplier username:");
                        username = sc.nextLine();
                        System.out.println("Enter password");
                        password = sc.nextLine();
                        String select = "select supplier_username from supplier where supplier_password=?";
                        pst = db.con.prepareStatement(select);
                        pst.setString(1, password);
                        ResultSet rs = pst.executeQuery();
                        while (rs.next()) {
                            if (username.equalsIgnoreCase(rs.getString("supplier_username"))) {
                                int ch;
                                System.out.println("----- Welcome to Inventory  Management System----- ");
                                do {
                                    System.out.println("""
                                        Enter 1 to view orders
                                        Enter 2 view your items
                                        Enter 3 to add item
                                        Enter 4 to update item 
                                        Enter 5 to remove item
                                        Enter 6 to view account details
                                        Enter 7 to edit account
                                        Enter 8 to delete account
                                        Enter 9 to get  back to main menu

                                        """);
                                    ch = sc.nextInt();
                                    switch (ch) {
                                        case 1:
                                            getOrderDetails();
                                            break;
                                        case 2:
                                            i.displayItemsBySupplier();
                                            break;
                                        case 3:
                                            i.addItem();
                                            break;
                                        case 4:
                                            i.updatePrice(username);

                                            break;
                                        case 5:
                                            i.deleteItem(username);
                                            break;
                                        case 6:
                                            viewAccount(username);
                                            break;
                                        case 7:
                                            updateAccount(username);
                                            break;
                                        case 8:
                                            deleteAccount(username);
                                        case 9:
                                            System.out.println("Redirectig..");
                                            choice = 3;
                                            break;
                                        default:
                                            System.out.println("Invalid choice");
                                            break;
                                    }
                                } while (ch != 9);
                            }
                        }
                        break;
                    case 2:
                        createAccount();
                        System.out.println("Please login to your account");
                        break;
                    case 3:
                        System.out.println("Exiting as supplier");
                        break;
                    default:
                        System.out.println("Invalid choice");
                        break;

                }
            } while (choice != 3);
        } catch (Exception e) {
            System.out.println(e);
            sc.next();
        }
    }
}

class InvalidContactException extends Exception {

    public InvalidContactException(String message) {
        super(message);
    }
}
