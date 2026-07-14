package com.neeraj.library;

import com.neeraj.library.model.Book;
import com.neeraj.library.manager.Library;
import com.neeraj.library.model.Member;
import com.neeraj.library.model.MembershipPlan;
import com.neeraj.library.storage.LibraryStorage;

public class LibraryApplication {
    public static void main(String[] args) {

        LibraryStorage storage = new LibraryStorage(
                "data/books.txt",
                "data/members.txt",
                "data/loans.txt"
        );

        Library library = new Library();

        // Load data
        library.importBooks(storage.loadBooks());
        library.importMembers(storage.loadMembers());
        library.importLoans(
                storage.loadLoans(
                        library.getBooks(),
                        library.getMembers()
                )
        );

        System.out.println("=========== INITIAL LIBRARY ===========");
        library.printLibraryStatus();

        System.out.println("\n========== BORROW TEST ==========");

        try {
            library.borrowBook(3, 2);
            System.out.println("Book borrowed successfully.");
        }
        catch (Exception e) {
            System.out.println(e.getMessage());
        }

        library.printLibraryStatus();

        System.out.println("\n========== RETURN TEST ==========");

        try {
            library.returnBook(1);
            System.out.println("Book returned successfully.");
        }
        catch (Exception e) {
            System.out.println(e.getMessage());
        }

        library.printLibraryStatus();

        // Save updated data
        storage.saveBooks(library.getBooks());
        storage.saveMembers(library.getMembers());
        storage.saveLoans(library.getLoans());

        System.out.println("\nLibrary saved successfully.");
    }
}
