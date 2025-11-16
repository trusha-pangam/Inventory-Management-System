package Java;

import java.util.*;

public class Admin {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int ch;
        boolean flag = true;
        while (flag) {
            try {
                do {
                    System.out.println("""
                            Enter 1 to login as customer
                            Enter 2 to login as supplier 
                            Enter 3  to exit
                            """
                    );
                    ch = sc.nextInt();
                    switch (ch) {
                        case 1:
                            // Directs to customer login/signup
                            try {
                                Customer c = new Customer();
                                c.cusotmerLogin();
                            } catch (Exception e) {
                                System.out.println("Database connection error. Please check your database setup.");
                                System.out.println("Error: " + e.getMessage());
                            }
                            break;
                        case 2:
                            // Directs to supplier login/signup
                            try {
                                Supplier s = new Supplier();
                                s.supplierLogin();
                            } catch (Exception e) {
                                System.out.println("Database connection error. Please check your database setup.");
                                System.out.println("Error: " + e.getMessage());
                            }
                            break;
                        case 3:
                            flag = false;
                            System.out.println("Exiting...");
                            break;
                        default:
                            System.out.println("Invalid choice");
                            break;
                    }

                } while (ch != 3);
            } catch (Exception e) {
                System.out.println("Please enter valid input");
                sc.next();
            }
        }

    }

}
