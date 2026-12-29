package lms;

import lms.dao.*;
import lms.exception.DataAccessException;
import lms.model.*;

public class DaoDemo {
    public static void main(String[] args) {
        Database.init();
        ItemDAO items = new ItemDAO();
        MemberDAO members = new MemberDAO();
        LoanDAO loans = new LoanDAO();

        items.insert(new Book("B100", "Head First Java", "Kathy Sierra"));
        members.insert(new Student("M100", "Amal Fernando"));

        System.out.println("--- items in the database ---");
        items.findAll().forEach(System.out::println);
        System.out.println("--- members in the database ---");
        members.findAll().forEach(System.out::println);

        loans.recordLoan("B100", "M100");
        System.out.println("--- open loans ---");
        loans.findOpenLoans().forEach(System.out::println);
        loans.recordReturn("B100");
        System.out.println("--- open loans after return: " + loans.findOpenLoans().size());

        System.out.println("--- history (JOIN) ---");
        loans.history().forEach(row -> System.out.println(String.join(" | ", row)));

        System.out.println("--- foreign key check: loan for a member that does not exist ---");
        try {
            Thread.sleep(1100); // new timestamp, so only the foreign key can fail
            loans.recordLoan("B100", "M999");
        } catch (DataAccessException e) {
            System.out.println("Rejected: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}