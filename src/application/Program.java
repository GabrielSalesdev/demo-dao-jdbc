package application;

import model.entities.Department;
import model.entities.Seller;

import java.util.Date;

public class Program {
    public static void main(String[] args) {
        Department d =  new Department(1, "Books");
        System.out.println(d);
        Seller s = new Seller(21, "Bob", "bob@gmail.com", new Date(), 3000.0, d);
        System.out.println(s);
    }
}
