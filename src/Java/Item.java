package Java;

import DBConnect.DbConnection;
import java.sql.*;
import java.util.*;

public class Item {

    int item_id;
    String item_name;
    double item_price;
    int supplier_id;
    PreparedStatement pst;
    DbConnection db;
    Scanner sc = new Scanner(System.in);

    public Item() throws Exception {
        db = new DbConnection();
        db.dbConnect();
    }

    public Item(String item_name, double item_price, int supplier_id) throws Exception {
        this.item_name = item_name;
        this.item_price = item_price;
        this.supplier_id = supplier_id;
        db = new DbConnection();
        db.dbConnect();

    }

    // Getter and Setter of the attributes
    public String getItem_name(int item_id) {
        try {
            String sql = "Select item_name from item where item_id=?";
            pst = db.con.prepareStatement(sql);
            pst.setInt(1, item_id);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                item_name = rs.getString(1);
            }
        } catch (Exception e) {
            System.out.println(e);

        }
        return item_name;
    }

    public void setItem_name(String item_name) {
        this.item_name = item_name;
    }

    public double getPrice(int item_id) {
        try {
            String sql = "Select item_price from item where item_id=?";
            pst = db.con.prepareStatement(sql);
            pst.setInt(1, item_id);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                item_price = rs.getDouble(1);
            }
        } catch (Exception e) {
            System.out.println(e);
        }
        return item_price;
    }

    public void setPrice(double item_price) {
        this.item_price = item_price;
    }

    public int getSupplier_id(int item_id) throws Exception {
        try {
            String sql = "Select supplier_id from item where item_id='" + item_id + "'  ";
            pst = db.con.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                supplier_id = rs.getInt(1);

            }
        } catch (Exception e) {
            System.out.println(e);
        }
        return supplier_id;
    }

    public void setSupplier_id(int supplier_id) {
        this.supplier_id = supplier_id;
    }

    // Adds item under the  given supplier
    void addItem() {
        try {
            System.out.println("Enter Item name");
            item_name = sc.nextLine();
            System.out.println("Enter price");
            item_price = sc.nextDouble();
            System.out.println("Enter supplier id");
            supplier_id = sc.nextInt();
            sc.nextLine();
            String sql = "insert into item(item_name,item_price,supplier_id) values(?,?,?)";
            pst = db.con.prepareStatement(sql);

            pst.setString(1, this.item_name);
            pst.setDouble(2, this.item_price);
            pst.setInt(3, this.supplier_id);
            int rs = pst.executeUpdate();
            if (rs > 0) {
                System.out.println("Insert success");
            } else {
                System.out.println("Insert Fail");
            }
        } catch (Exception e) {
            System.out.println(e);
        }

    }

// Deletes item of the given supplier
    void deleteItem(String username) {
        try {
            System.out.println("Enter item_id of the item you want to delete");
            int id_del = sc.nextInt();
            String sql = "delete from item where item_id=? and  supplier_username=?";

            pst = db.con.prepareStatement(sql);
            pst.setInt(1, id_del);
            pst.setString(2, username);
            int rs = pst.executeUpdate();
            if (rs > 0) {
                System.out.println("Delete success");
            } else {
                System.out.println(" id not found");
            }
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    // Update price of the item by given supplier
    void updatePrice(String username) {
        try {
            System.out.println("Enter id of item to change price");
            int set_id = sc.nextInt();
            System.out.println("Enter new price for the item");
            int set_price = sc.nextInt();
            String sql = "update item set item_price=? where item_id=? and supplier_usernmae=?";
            pst = db.con.prepareStatement(sql);
            pst.setDouble(1, set_price);
            pst.setInt(2, set_id);
            pst.setString(3, username);
            int rs = pst.executeUpdate();
            if (rs > 0) {
                System.out.println("Update success");
            } else {
                System.out.println(" id not found");
            }
        } catch (Exception e) {
            System.out.println(e);
        }

    }

    // Displays all the item for custmers to view
    void displayItems() {
        try {
            String sql = "SELECT * FROM item";
            pst = db.con.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                System.out.println("-------Items------");
                System.out.println("Item ID: " + rs.getInt("item_id"));
                System.out.println("Item Name: " + rs.getString("item_name"));
                System.out.println("Item Price: " + rs.getDouble("item_price"));
                System.out.println("Supplied by ID: " + rs.getInt("supplier_id"));
                System.out.println("----------------------------------------------------------");
            }
        } catch (Exception e) {
            System.out.println(e);
        }

    }

    // Displays the items listed under the given supplier
    void displayItemsBySupplier() {
        try {
            System.out.println("Enter supplier id");
            int suppId = sc.nextInt();
            String sql = "{Call getItemBySupplier(?)}";
            CallableStatement cst = db.con.prepareCall(sql);
            cst.setInt(1, suppId);
            ResultSet rs = cst.executeQuery();

            while (rs.next()) {
                System.out.println("-------Items------");
                System.out.println("Item ID: " + rs.getInt("item_id"));
                System.out.println("Item Name: " + rs.getString("item_name"));
                System.out.println("Item Price: " + rs.getDouble("item_price"));
                System.out.println("Supplied by ID: " + rs.getInt("supplier_id"));
                System.out.println("----------------------------------------------------------");
            }

        } catch (Exception e) {
            System.out.println(e);
        }
    }

}
