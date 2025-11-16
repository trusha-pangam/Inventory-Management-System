package Java;

import DBConnect.DbConnection;
import java.sql.*;
import java.util.Scanner;

public class Order {

    int order_id;
    String order_name;
    int order_quantity;
    double order_amount;
    String order_status;
    double order_amount_paid;
    int customer_id;
    int supplier_id;
    Item i = new Item();
    DbConnection db;
    PreparedStatement pst;
    Scanner sc = new Scanner(System.in);

    public Order() throws Exception {
        db = new DbConnection();
        db.dbConnect();
    }

    int getOrderId(String username) {
        int orderId = 0;
        try {
            String sql = "SELECT order_id FROM orders WHERE customer_id = "
                    + "(SELECT customer_id FROM customer WHERE customer_username = ?)";
            pst = db.con.prepareStatement(sql);
            pst.setString(1, username);
            ResultSet rs = pst.executeQuery();

            // Check if the ResultSet contains a result
            if (rs.next()) {
                orderId = rs.getInt("order_id");
            }
        } catch (Exception e) {
            System.out.println(e);
        }
        return orderId;
    }

    // Helps customer add an item to cart
    public void placeOrder(String username) {
        try {

            System.out.println("Enter item_id to place order");
            int itemId = sc.nextInt();
            System.out.println("Enter quantity");
            order_quantity = sc.nextInt();
            double price = i.getPrice(itemId);
            order_amount = price * order_quantity;
            order_status = "Placed";
            supplier_id = i.getSupplier_id(itemId);
            order_name = i.getItem_name(itemId);
            customer_id = new Customer().getCustomerId(username);
            String ordering = "Insert into orders(order_name,order_quantity,order_amount,order_status,supplier_id,customer_id) values (?,?,?,?,?,?)";
            pst = db.con.prepareStatement(ordering);
            pst.setString(1, order_name);
            pst.setInt(2, order_quantity);
            pst.setDouble(3, order_amount);
            pst.setString(4, order_status);
            pst.setInt(5, supplier_id);
            pst.setInt(6, customer_id);
            int rs = pst.executeUpdate();
            if (rs > 0) {
                System.out.println("Amount to be paid is: " + order_amount);
                boolean b = payment(customer_id, order_amount);
                if (b) {
                    System.out.println("Order placed successfully");
                    generateBill(getOrderId(username), customer_id, price);

                } else {
                    System.out.println("Order not placed");
                }
            } else {
                System.out.println("Unable to place order");
            }
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    // Helps customer cancel order
    void cancelOrder(String username) {
        try {
            customer_id = new Customer().getCustomerId(username);
            System.out.println("Enter order_id to remove from order");
            int orderId = sc.nextInt();
            String removing = "delete from orders where order_id=? and customer_id=?";
            pst = db.con.prepareStatement(removing);
            pst.setInt(1, orderId);
            pst.setInt(2, customer_id);
            int rs = pst.executeUpdate();
            if (rs > 0) {
                System.out.println("Order with Order_id:  " + orderId + " is deleted");
            } else {
                System.out.println("Unable to delete");
            }
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    // Displays order status
    void trackOrderStatus(String username) {
        try {
            customer_id = new Customer().getCustomerId(username);
            String trackSql = "Select order_id,order_name,order_quantity,order_amount,order_status,supplier_id,order_date from orders where customer_id=?";
            pst = db.con.prepareStatement(trackSql);
            pst.setInt(1, customer_id);
            ResultSet rs = pst.executeQuery();

            if (!rs.next()) {
                System.out.println("No orders found");

            } else {
                while (rs.next()) {
                    System.out.println("For customer_username: " + username + " the placed orders are as below:");
                    System.out.println();
                    System.out.println("Order_id: " + rs.getInt(1));
                    System.out.println("Order_name: " + rs.getString(2));
                    System.out.println("Order_quantity: " + rs.getInt(3));
                    System.out.println("Order_amount: " + rs.getDouble(4));
                    System.out.println("Order_status: " + rs.getString(5));
                    System.out.println("Supplier_id: " + rs.getInt(6));
                    System.out.println("order_date: " + rs.getString(7));
                    System.out.println("----------------------------------------------------------");

                }

            }
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    private boolean payment(int custId, double amount) {
        int ch;
        try {
            System.out.println("Enter 1 to confirm payment");
            System.out.println("Enter 2 to cancel");
            ch = sc.nextInt();

            switch (ch) {
                case 1:
                    order_status = "Paid";
                    String updateSql = "update orders set order_status=?, order_amount_paid=? where customer_id=?";
                    pst = db.con.prepareStatement(updateSql);
                    pst.setString(1, order_status);
                    pst.setDouble(2, amount);
                    pst.setInt(3, custId);
                    int rs = pst.executeUpdate();
                    if (rs > 0) {
                        System.out.println("Payment Successful");
                        return true;
                    } else {
                        System.out.println("Payment Unsuccessful");
                        return false;
                    }

                case 2:
                    System.out.println("Order cancelled");

                    return false;
            }
        } catch (Exception e) {
            System.out.println(e);
        }
        return false;

    }

    private void generateBill(int orderId, int customerId, double amount) {
        try {
            System.out.println("Generating Bill");
            Thread.sleep(2000);
            System.out.println("\n----- BILL -----");
            System.out.println("Order ID: " + orderId);
            System.out.println("Customer ID: " + customerId);
            System.out.println("Total Amount Paid: " + amount);
            System.out.println("Status: PAID");
            System.out.println("Thank you for your purchase!\n");
        } catch (Exception e) {
            System.out.println(e);
        }
    }

}
