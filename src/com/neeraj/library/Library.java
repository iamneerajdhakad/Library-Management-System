package com.neeraj.library;

import java.util.ArrayList;

public class Library {

    private ArrayList<Book> books;
    private ArrayList<Member> members;
    private ArrayList<Loan> loans;

    public Library(){
        books = new ArrayList<>();
        members = new ArrayList<>();
        loans = new ArrayList<>();
    }

    public void addBook(Book book){
        for (Book existingBook : books) {
            if (existingBook.getBookId() == book.getBookId()) {
                return;
            }
        }
        books.add(book);
    }
}
