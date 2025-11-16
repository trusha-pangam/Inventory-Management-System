package Ds;
import DBConnect.DbConnection;
import java.sql.*;
import java.util.Scanner;



public class OrderHistory {
    static Scanner sc=new Scanner(System.in);

    class OrderNode {
        int orderId;
        String orderName;
        int orderQuantity;
        double orderAmount;
        String orderDate;

        OrderNode next; // Pointer to the next node
        OrderNode prev; // Pointer to the previous node
    
        public OrderNode(int orderId, String orderName,int orderQuantity,  double orderAmount,  String orderDate) {
            this.orderId = orderId;
            this.orderName = orderName;
            this.orderQuantity = orderQuantity;
            this.orderAmount = orderAmount;
            this.orderDate = orderDate;
            this.next = null;
            this.prev = null;
            
        }
    
        @Override
        public String toString() {
            return "Order ID: " + orderId +
                   ", Name: " + orderName +
                   ", Date: " + orderDate +
                   ", Amount: $" + orderAmount +
                   ", Quantity: " + orderQuantity;
        }
    }
    public static  void viewOrderHistory(){
        boolean flag1=true;
        boolean flag2=true;

        int ch;
        while (flag1) { 
            try {
    
                //Create an OrderHistory object
                OrderHistory orderHistory = new OrderHistory();
    
                // 
                orderHistory.getDataFromOrder(orderHistory.dc.con);
    
                // Step 4: Display the current order
                System.out.println("Displaying the first order:");
                orderHistory.displayCurrentOrder();
                while(flag2){
                    System.out.println("""
                            If you wish to see previous order enter 1 to view previous order
                            If you wish to see next order enter 2 to view next order
                            To exit enter 0 to exit
                            """);
                     ch=sc.nextInt();
                     switch(ch){
                        case 0: System.out.println("Exiting");
                        flag1=false;
                        flag2=false;
                        break;
                        case 1: orderHistory.moveToPreviousOrder();
                        break;
                        case 2: orderHistory.moveToNextOrder();
                        break;
                        default:
                        System.out.println("Invalid choice");
                        break;
                     }
    
                }
                
            } catch (Exception e) {
                System.out.println(e);
                sc.next();
            }
            
        }

    }
    private OrderNode current;
    DbConnection dc;

    public OrderHistory() {
        this.current = null;
        try {
            dc=new DbConnection();
            dc.dbConnect();
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    // Method to add a new order from the database
    public void addOrderFromDatabase(int orderId, String orderName,int orderQuantity,double orderAmount,String orderDate, int customerId) {
        OrderNode newOrder = new OrderNode(orderId, orderName,orderQuantity, orderAmount, orderDate);

        if (current == null) {
            current = newOrder;
        } else {
            OrderNode temp = current;
            while (temp.next != null) {
                temp = temp.next;
            }
            temp.next = newOrder;
            newOrder.prev = temp;
        }
        try {
            String insert="insert into orderhistory values (?,?,?,?,?,?) ";
            PreparedStatement pst=dc.con.prepareStatement(insert);
            pst.setInt(1,orderId);
            pst.setString(2,orderName);
            pst.setInt(3,orderQuantity);
            pst.setDouble(4,orderAmount);
            pst.setString(5,orderDate);
            pst.setInt(6,customerId);
            int rs=pst.executeUpdate();
            if(rs>0){
                System.out.println("OrderHistory updated");
            }
            else{
                System.out.println("Not updated");
            }

        } catch (Exception e) {
            System.out.println(e);
        }
    }

    // Method to populate the order history from the database
    public void getDataFromOrder(Connection con) {
        try {
            System.out.println("Enter your customer_id to view your orders");
            int custId=sc.nextInt();
            String query = "SELECT order_id, order_name,order_quantity, order_amount, order_date FROM Orders where customer_id=?"; 
            PreparedStatement pst = con.prepareStatement(query);
            pst.setInt(1,custId);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                int orderId = rs.getInt("order_id");
                String orderName = rs.getString("order_name");
                int orderQuantity = rs.getInt("order_quantity");
                double orderAmount = rs.getDouble("order_amount");
                String orderDate = rs.getString("order_date");


                // Add each order to the linked list
                addOrderFromDatabase(orderId, orderName, orderQuantity, orderAmount,  orderDate, custId);
            }

        } catch (Exception e) {
            System.out.println(e);        
        }
    }

    // Method to display the current order
    public void displayCurrentOrder() {
        if (current == null) {
            System.out.println("No current order to display.");
        } else {
            System.out.println("Current Order: " + current);
        }
    }

    // Method to move to the next order in history
    public void moveToNextOrder() {
        if (current != null && current.next != null) {
            current = current.next;
            displayCurrentOrder();
        } else {
            System.out.println("You are at the most recent order.");
        }
    }

    // Method to move to the previous order in history
    public void moveToPreviousOrder() {
        if (current != null && current.prev != null) {
            current = current.prev;
            displayCurrentOrder();
        } else {
            System.out.println("You are at the oldest order.");
        }
    }
}
