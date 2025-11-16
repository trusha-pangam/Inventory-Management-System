package Java;

import DBConnect.DbConnection;
import Ds.OrderHistory;
import java.sql.*;
import java.util.*;

public class Customer {

    int customer_id;
    String customer_username;
    String customer_password;
    String customer_phone;
    String customer_email;
    String username;
    String password;
    PreparedStatement pst;
    DbConnection db;

    Item i = new Item(); //
    Order o = new Order(); //
    OrderHistory oh = new OrderHistory();
    Scanner sc = new Scanner(System.in);

    public Customer() throws Exception {
        db = new DbConnection();
        db.dbConnect();
    }

    public Customer(String customer_username, String customer_phone, String customer_email) throws Exception {
        this.customer_username = customer_username;
        this.customer_phone = customer_phone;
        this.customer_email = customer_email;
        db = new DbConnection();
        db.dbConnect();
    }

    int getCustomerId(String username) {
        int cus_id = 0;
        try {
            String sql = "Select customer_id from customer where customer_username=?";
            pst = db.con.prepareStatement(sql);
            pst.setString(1, username);
            ResultSet rs = pst.executeQuery();
            rs.next();
            cus_id = rs.getInt("customer_id");
        } catch (Exception e) {
            System.out.println(e);
        }
        return cus_id;

    }

    //Creates new account for the customer
    void createAccount() {
        int rs = 0;
        try {

            System.out.println("Please enter your username");
            customer_username = sc.nextLine();
            
            // Password validation loop
            do {
                System.out.println("Please enter your password (minimum 6 characters)");
                customer_password = sc.nextLine();
                if (customer_password.length() < 6) {
                    System.out.println("Password must be at least 6 characters long. Please try again.");
                }
            } while (customer_password.length() < 6);

            // Contact validation loop
            boolean validContact = false;
            do {
                try {
                    System.out.println("Please enter your contact number (10 digits)");
                    customer_phone = sc.nextLine();
                    if (customer_phone.length() != 10 || !customer_phone.matches("\\d{10}")) {
                        throw new InvalidContactException("Invalid Contact number (Must be exactly 10 digits)");
                    }
                    validContact = true;
                } catch (InvalidContactException e) {
                    System.out.println(e.getMessage());
                }
            } while (!validContact);
            
            System.out.println("Please enter your email");
            customer_email = sc.nextLine();
            String insert = "Insert into customer(customer_username,customer_password, customer_phone,customer_email) values (?,?,?,?)";
            pst = db.con.prepareStatement(insert);
            pst.setString(1, customer_username);
            pst.setString(2, customer_password);
            pst.setString(3, customer_phone);
            pst.setString(4, customer_email);
            rs = pst.executeUpdate();

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        if (rs > 0) {
            System.out.println("Account created successfully");

        } else {
            System.out.println("Account not created");
        }
    }

    //Displays the account details using  the customer name
    void viewAccount(String username) {

        try {
            String select = "Select customer_id, customer_username,customer_phone, customer_email from customer where customer_username=?";
            pst = db.con.prepareStatement(select);
            pst.setString(1, username);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                System.out.println("--------Account Details--------");
                System.out.println("Customer ID: " + rs.getInt("customer_id"));
                System.out.println("Cusomter name: " + rs.getString("customer_username"));
                System.out.println("Customer phone: " + rs.getString("customer_phone"));
                System.out.println("Customer email: " + rs.getString("customer_email"));
                System.out.println("----------------------------------------------------------");
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

    }

    //Deletes the customer account by name
    void deleteAccount(String username) {
        try {

            String delete = "delete from customer where customer_username=? ";
            pst = db.con.prepareStatement(delete);
            pst.setString(1, username);
            int rs = pst.executeUpdate();
            if (rs > 0) {
                System.out.println("Deleted account with  name: " + username);
            } else {
                System.out.println("Unabe to delete");
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

    }

    //Helps the customer login or create an account
    void cusotmerLogin() {
        int choice;
        try {
            do {
                System.out.println("Do you have an account");
                System.out.println("Enter 1 for Yes");
                System.out.println("Enter 2 for No");
                System.out.println("Enter 3 to get back to main menu");
                choice = sc.nextInt();
                sc.nextLine();
                switch (choice) {
                    case 1:
                        System.out.println("Please enter your customer username:");
                        username = sc.nextLine();
                        System.out.println("Enter your password");
                        password = sc.nextLine();
                        String select = "select customer_username from customer where customer_password=?";
                        pst = db.con.prepareStatement(select);
                        pst.setString(1, password);
                        ResultSet rs = pst.executeQuery();
                        while (rs.next()) {
                            if (username.equalsIgnoreCase(rs.getString("customer_username"))) {
                                int ch;
                                System.out.println("----- Welcome to Inventory  Management System----- ");
                                do {

                                    System.out.println("""
                                    Enter 1 to  view items
                                    Enter 2 to place order
                                    Enter 3 to cancel order
                                    Enter 4 to track order status
                                    Enter 5 to view order History
                                    Enter 6 to view account details
                                    Enter 7 to delete account
                                    Enter 8 to get back to main menu
                                    """);
                                    ch = sc.nextInt();
                                    switch (ch) {
                                        case 1:
                                            i.displayItems();

                                            break;
                                        case 2:
                                            o.placeOrder(username);
                                            break;
                                        case 3:
                                            o.cancelOrder(username);
                                            break;
                                        case 4:
                                            o.trackOrderStatus(username);
                                            break;
                                        case 5:
                                            OrderHistory.viewOrderHistory();
                                            break;
                                        case 6:
                                            viewAccount(username);
                                            break;
                                        case 7:
                                            deleteAccount(username);
                                            break;
                                        case 8:
                                            System.out.println("Redirecting.. ");
                                            choice = 3;
                                            break;
                                        default:
                                            System.out.println("Invalid choice");
                                            break;
                                    }
                                } while (ch != 8);
                            }
                        }
                        break;
                    case 2:
                        createAccount();
                        System.out.println("Please login to your account");
                        break;
                    case 3:
                        System.out.println("Redirecting to main menu");
                        break;
                    default:
                        System.out.println("Invalid choice");
                        break;

                }
            } while (choice != 3);
        } catch (Exception e) {
            System.out.println(e);
        }

    }

}

class InvalidContactException extends Exception {

    public InvalidContactException(String message) {
        super(message);
    }
}
